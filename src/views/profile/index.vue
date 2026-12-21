<template>
  <div class="page-wrap">
    <el-card class="profile-card">
      <h3 class="profile-title">个人信息</h3>
      <el-form ref="profileForm" :model="form" :rules="formRules" label-width="90px" class="profile-form">
        <!-- 账号：任何人（含超管）都不能在个人页改，由管理员在用户管理中维护 -->
        <el-form-item label="账号" prop="userName">
          <el-input v-model="form.userName" disabled placeholder="账号不可修改"></el-input>
          <div class="field-tip">账号由管理员在用户管理中维护</div>
        </el-form-item>
        <!-- 密码：改密码必须三框都填（原密码 → 后端校验 → 新密码两次一致）；都不填则不改密码 -->
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="form.oldPassword" type="password" show-password
            placeholder="不修改密码可不填" autocomplete="old-password"></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="form.newPassword" type="password" show-password
            placeholder="请输入新密码" autocomplete="new-password"></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="form.confirmPassword" type="password" show-password
            placeholder="请再次输入新密码" autocomplete="new-password"></el-input>
        </el-form-item>
        <!-- 角色：只读（管理员在用户管理里分配） -->
        <el-form-item label="角色">
          <el-tag v-for="name in roleNames" :key="name" style="margin-right: 4px">{{ name }}</el-tag>
          <span v-if="!roleNames.length" class="text-muted">-</span>
        </el-form-item>
        <!-- 岗位：只读 -->
        <el-form-item label="岗位">
          <el-tag v-for="name in form.postNames" :key="name" type="warning" style="margin-right: 4px">{{ name }}</el-tag>
          <span v-if="!form.postNames || !form.postNames.length" class="text-muted">-</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserProfile, updateProfile } from '@/api/user'
import { getRoleList } from '@/api/role'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({ name: 'Profile' })

const saving = ref(false)
const profileForm = ref<FormInstance | null>(null)
// 角色 id → 名字映射（接口只给 roleIds，页面拉角色列表自己映射成名字显示）
const roleNameMap = ref<Record<number, string>>({})
// 当前用户角色名（只读展示）
const roleNames = ref<string[]>([])

const form = reactive<{
  userId: number | null
  userName: string
  oldPassword: string
  newPassword: string
  confirmPassword: string
  postNames: string[]
}>({
  userId: null,
  userName: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
  postNames: []
})

const formRules: FormRules = {
  userName: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  // 三个密码框联动校验：只要打算改密码（任一框有值），原密码必填
  oldPassword: [{
    validator: (_rule, value: string, callback) => {
      if ((form.newPassword || form.confirmPassword) && !value) {
        callback(new Error('请输入原密码'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }],
  newPassword: [{
    validator: (_rule, value: string, callback) => {
      if ((form.oldPassword || form.confirmPassword) && !value) {
        callback(new Error('请输入新密码'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }],
  // 确认密码：必填 + 和第一次新密码一致
  confirmPassword: [{
    validator: (_rule, value: string, callback) => {
      if ((form.oldPassword || form.newPassword) && !value) {
        callback(new Error('请再次输入新密码'))
      } else if (form.newPassword && value !== form.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    },
    trigger: 'blur'
  }]
}

onMounted(async () => {
  // 先拉角色列表（建映射），再拉个人信息（才能把 roleIds 映射成角色名）
  await loadRoles()
  await loadProfile()
})

async function loadRoles() {
  try {
    const res = await getRoleList()
    res.data.forEach(r => {
      roleNameMap.value[r.roleId] = r.roleName
    })
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

// 拉当前登录用户的资料（后端 /user/profile 用 token 里的 userId 查自己）
async function loadProfile() {
  try {
    const res = await getUserProfile()
    form.userId = res.data.userId
    form.userName = res.data.userName
    // 密码区每次进来清空（密文不回显）
    form.oldPassword = ''
    form.newPassword = ''
    form.confirmPassword = ''
    form.postNames = res.data.postNames || []
    // roleIds → 角色名（查不到映射的兜底显示 id）
    roleNames.value = (res.data.roleIds || []).map(id => roleNameMap.value[id] || String(id))
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

// 保存：账号 + （可选）改密码。改密码必须三框都填：原密码(校验) + 新密码两次一致
async function handleSave() {
  try {
    await profileForm.value!.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload: { userId: number | null; userName: string; password?: string; newPassword?: string } = {
      userId: form.userId,
      userName: form.userName
    }
    // 三框都填 = 要改密码：password 传原密码（后端校验），newPassword 传新密码
    if (form.oldPassword && form.newPassword) {
      payload.password = form.oldPassword
      payload.newPassword = form.newPassword
    }
    await updateProfile(payload)
    ElMessage.success('保存成功')
    // 重新拉一次：清空密码框、显示最新账号
    await loadProfile()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.page-wrap {
  width: 100%;
  min-width: 0;
  overflow-x: hidden;
}
.profile-card {
  max-width: 560px;
}
.profile-title {
  margin: 0 0 16px;
  font-size: 16px;
}
.profile-form {
  max-width: 420px;
}
.text-muted {
  color: #c0c4cc;
}
.field-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.4;
  margin-top: 4px;
}
</style>
