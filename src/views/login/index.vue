<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <div class="login-title">
        <div class="login-logo">简</div>
        <div class="login-name">简易后台管理框架</div>
        <div class="login-sub">高效 · 安全 · 一体化后台</div>
      </div>
      <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter；prefix-icon 图标属性本次不装图标库，直接删除 -->
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
        <el-form-item prop="userName">
          <el-input v-model="form.userName" placeholder="账号" clearable></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" show-password></el-input>
        </el-form-item>
        <el-form-item prop="code">
          <div class="code-row">
            <el-input v-model="form.code" placeholder="请输入验证码" maxlength="6" clearable></el-input>
            <!-- 验证码展示块：点击获取/刷新；获取后直接显示 6 位数字，右上角倒计时，过期提示重获 -->
            <div
              class="captcha-box"
              :class="{ 'is-counting': countdown > 0, 'is-expired': captchaExpired }"
              @click="handleGetCaptcha"
            >
              <span v-if="captchaCode" class="captcha-num">{{ captchaCode }}</span>
              <span v-else-if="captchaExpired" class="captcha-expired">已过期<br>点击重获</span>
              <span v-else class="captcha-tip">获取验证码</span>
              <span v-if="countdown > 0" class="captcha-count">{{ countdown }}s</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
// Vue3 组合式写法：<script setup lang="ts"> 没有 this、没有 data/methods 选项
import { ref, reactive, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, getCaptcha } from '@/api/login'
import { useUserStore } from '@/stores/user'
import type { FormInstance, FormRules } from 'element-plus'

// 组件名必须保留（defineOptions）
defineOptions({ name: 'Login' })

//控制控制路由跳转
const router = useRouter()

// ===== 原 data → ref()/reactive() =====
const loading = ref(false)
// 验证码按钮的 loading（防连点）
const codeLoading = ref(false)
// 获取验证码按钮的倒计时：点一次后 30 秒内不能再点（和后端验证码 30s 过期保持一致）
const countdown = ref(0)
// 倒计时定时器句柄：0 秒时清除
let countdownTimer: ReturnType<typeof setInterval> | null = null
// 后端返回的验证码标识 uuid：登录时随表单一起提交，后端拿它去 Redis 比对
const captchaUuid = ref('')
// 后端返回的 6 位验证码明文：登录页展示块直接显示
const captchaCode = ref('')
// 是否已过期：倒计时到 0 置 true，展示块显示"已过期·点击重获"
const captchaExpired = ref(false)
const form = reactive({
  userName: '',
  password: '',
  code: ''
})
const rules: FormRules = {
  userName: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}
// 模板 ref="formRef" 拿表单组件实例，用 .value 访问
// FormInstance | null：挂载前是 null，validate 调用处用 ! 断言（模板 ref 挂载后一定有值）
const formRef = ref<FormInstance | null>(null)

// 获取验证码：调后端 -> 后端生成 6 位数字存 Redis -> 前端拿 uuid + code，code 直接显示在页面上
async function handleGetCaptcha() {
  // 倒计时没结束不能点（展示块点击也挡一层）
  if (countdown.value > 0) return
  codeLoading.value = true
  try {
    const res = await getCaptcha()
    captchaUuid.value = res.data.uuid
    captchaCode.value = res.data.code
    captchaExpired.value = false
    ElMessage.success('输入验证码 只有30s有效期')
    // 获取成功才开始 30 秒倒计时
    countdown.value = 30
    // 第一次跑 setInterval(() => { ... }, 1000) 会给一个Id给countdownTimer
    // 到countdown为0时 因为还有countdownTimer所以可以执行清理countdownTimer然后清空 这个时候是null 
    //setInterval()启动并返回id时 countdownTimer就是定时器了 如果countdown不是0 那countdownTimer就是定时器有id 如果是0 他就不是并且返回null
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        // 到 0 时必须用 clearInterval(countdownTimer) 把它停掉 不然会负数
        // 这里的clearInterval只是停止定时器 但是countdownTimer还不是null所以要手动赋值null
        if (countdownTimer) clearInterval(countdownTimer)
        countdownTimer = null
        // 30 秒到 -> 验证码过期 提示并清空 让用户重新获取
        captchaExpired.value = true
        captchaCode.value = ''
        form.code = ''
        ElMessage.warning('验证码已过期 重新点击按钮拿验证码')
      }
    }, 1000)
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出；失败不启动倒计时，可马上重试
  } finally {
    codeLoading.value = false
  }
}

// 页面离开时把倒计时清掉，防止定时器泄漏
onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})

// ===== 原 methods → 顶层函数 =====
async function handleLogin() {
  // Vue3：validate() 返回 promise，校验不过会 reject → 用 try/catch 接住直接返回
  // ! 非空断言：模板 ref 挂载后一定有值，告诉 TS 这里不会是 null
  try {
    await formRef.value!.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    // 接口调用写在页面里（验证码：uuid + 页面显示的 6 位数字）
    const res = await login({ userName: form.userName, password: form.password, uuid: captchaUuid.value, code: form.code })
    // 拿到数据后交给 store 更新（store 只存数据，不调接口）
    const store = useUserStore()
    store.setLoginInfo(res.data.token, {
      userId: res.data.userId,
      userName: res.data.userName,
      roleIds: res.data.roleIds
    })
    await router.push('/')
  } catch (e) {
    // 登录失败：拦截器已经弹过错误提示（如"密码错误"），这里只做表单收尾
    // 账号保留、密码清空（密码输错的概率最大，方便直接重输）
    form.password = ''
    // 验证码是一次性的：这次登录已经把 Redis 里的验证码删了，失败必须重新获取
    form.code = ''
    handleGetCaptcha()
    // 清掉表单的校验提示状态（重新亮出"请输入密码"的红字，提示用户补输）
    formRef.value?.clearValidate()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  position: relative;
  overflow: hidden;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0f2027 0%, #203a43 50%, #2c5364 100%);
}
/* 背景装饰光斑：两张模糊圆，让深色背景不单调 */
.login-wrap::before,
.login-wrap::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}
.login-wrap::before {
  width: 420px;
  height: 420px;
  background: #409eff;
  top: -120px;
  left: -100px;
}
.login-wrap::after {
  width: 340px;
  height: 340px;
  background: #5b8cff;
  bottom: -100px;
  right: -80px;
}
.login-card {
  width: 380px;
  padding: 14px 24px 22px;
  border: none;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.35);
}
.login-title {
  text-align: center;
  margin: 10px 0 26px;
}
.login-logo {
  width: 52px;
  height: 52px;
  margin: 0 auto 12px;
  line-height: 52px;
  text-align: center;
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff, #5b8cff);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.35);
}
.login-name {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
}
.login-sub {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
  letter-spacing: 2px;
}
.login-btn {
  width: 100%;
  border: none;
  border-radius: 8px;
  background: linear-gradient(135deg, #409eff, #5b8cff);
}
.login-btn:hover {
  opacity: 0.9;
}
/* 验证码行：输入框 + 验证码展示块 并排 */
.code-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
.code-row .el-input {
  flex: 1;
}
/* 验证码展示块：平时"获取验证码"，获取后显示 6 位数字，右上角倒计时角标 */
.captcha-box {
  flex-shrink: 0;
  width: 96px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  background: linear-gradient(135deg, #ecf3ff, #f5f8ff);
  cursor: pointer;
  user-select: none;
  position: relative;
  font-weight: 600;
}
.captcha-box.is-counting {
  opacity: 0.75;
}
.captcha-box.is-expired {
  border-color: #f56c6c;
  background: #fef0f0;
}
.captcha-num {
  font-size: 18px;
  letter-spacing: 4px;
  color: #409eff;
  font-family: 'Courier New', monospace;
}
.captcha-count {
  position: absolute;
  top: -8px;
  right: -6px;
  font-size: 11px;
  color: #fff;
  background: #ff9f43;
  border-radius: 8px;
  padding: 0 5px;
  line-height: 16px;
}
.captcha-expired {
  font-size: 12px;
  color: #f56c6c;
  text-align: center;
  line-height: 1.2;
}
.captcha-tip {
  font-size: 12px;
  color: #409eff;
}
</style>
