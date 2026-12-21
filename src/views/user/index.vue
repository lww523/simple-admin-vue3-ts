<template>
  <div>
    <!-- 搜索区 -->
    <el-card class="search-card">
      <el-form inline>
        <el-form-item label="用户名">
          <!-- Vue3：.native 修饰符已移除，原生事件直接写 @keyup.enter -->
          <el-input v-model="query.userName" placeholder="请输入用户名" clearable style="width: 200px"
            @keyup.enter="handleSearch"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card>
      <div class="toolbar">
        <!-- 
        $hasPermi 全局方法用法不变（main.js 已挂到 globalProperties） 
        type=primary是按钮的5中类型里的一种
         -->
        <el-button :disabled="!$hasPermi(['system:user:add'])" type="primary" @click="handleAdd">新增用户</el-button>
      </div>
      <el-table :data="list" v-loading="loading" border stripe>
        <el-table-column prop="userId" label="ID" width="70"></el-table-column>
        <el-table-column prop="userName" label="用户名"></el-table-column>
        <el-table-column label="部门" min-width="120">
          <!--
           Vue3：slot-scope 改为 #default="{ row }" 
           插槽写法
           vue2 <template slot-scope="{ row }">

            为什么用v-if 还要包一层？
            v-if 不能和 v-for 写在同一个元素上
           -->
          <template #default="{ row }">
            <template v-if="row.deptNames?.length">
              <el-tag v-for="(dn, i) in row.deptNames" :key="i" size="small" type="info" style="margin-right: 4px">{{ dn}}</el-tag>
            </template>
            <!-- 这个用template会没有样式 -->
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="岗位" min-width="140">
          <template #default="{ row }">
            <el-tag v-for="(pn, i) in row.postNames" :key="i" size="small" style="margin-right: 4px" type="warning">{{pn }}</el-tag>
            <span v-if="!row.postNames || !row.postNames.length">-</span>
          </template>
        </el-table-column>
        <el-table-column label="角色">
          <template #default="{ row }">
            <el-tag v-for="rid in row.roleIds" :key="rid" size="small" style="margin-right: 4px">{{ roleNameMap[rid] || rid }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="140"></el-table-column>
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <!-- Vue3：element-plus 没有 type="text"，文字按钮改 link 属性 -->
            <el-button :disabled="!$hasPermi(['system:user:edit'])" link size="small"
              @click="handleEdit(row)">编辑</el-button>
            <!-- 重置密码：把该用户密码重置为 123456（超管 ['*'] 拥有 system:user:reset 权限） -->
            <el-button :disabled="!$hasPermi(['system:user:reset'])" link size="small"
              @click="handleResetPwd(row)">重置密码</el-button>
            <el-button :disabled="!$hasPermi(['system:user:delete'])" link size="small" class="danger-text"
              @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <!-- 
      Vue3：.sync 修饰符废除，改 v-model:current-page / v-model:page-size 
       @current-change 切换页码触发 @size-change 切换每页条数的触发
       -->
      <el-pagination class="pagination" background layout="total, prev, pager, next, sizes" :total="total"
        v-model:current-page="query.pageNum" v-model:page-size="query.pageSize" :page-sizes="[10, 20, 50]"
        @current-change="fetchList" @size-change="handleSearch"></el-pagination>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <!-- Vue3：:visible.sync 改 v-model -->
    <!-- 
    dialogTitle是计算属性  isEdit改变他就变
      -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="520px" @closed="resetForm">
      <!-- 
        ref是组件别名  const userForm = ref（）拿表单组件实例 userForm.value就可以访问
        userForm.value.validate()	提交前校验整个表单
        userForm.value.validateField('userName')	只校验某个字段
        userForm.value.resetFields()	重置表单为初始值，并清除校验提示
        userForm.value.clearValidate()	只清除校验提示，不改变数据
      -->
      <el-form ref="userForm" :model="form" :rules="formRules" label-width="80px">
        <el-form-item label="用户名" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入用户名" autocomplete="off"></el-input>
        </el-form-item>
        <!-- 
        密码：只有新增时填（新用户设初始密码）；编辑时隐藏——管理员不能改别人密码，只能重置成 123456
        改自己密码去「个人页面」
        -->
        <el-form-item label="密码" :prop="isEdit ? '' : 'password'" v-if="!isEdit">
          <el-input v-model="form.password" type="password" show-password autocomplete="new-password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <!-- 部门：树选择（和角色解耦：用户直接挂部门，任意层级）；filterable 输入文字过滤树 -->
        <el-form-item label="部门" prop="deptId">
          <el-tree-select
            v-model="form.deptId"
            :data="deptTreeData"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="deptId"
            check-strictly
            filterable
            clearable
            default-expand-all
            placeholder="请输入部门名搜索 / 选择部门"
            style="width: 100%"
          />
        </el-form-item>
        <!-- 角色：只管权限，和部门无关 -->
        <el-form-item label="角色" prop="roleIds">
          <el-select v-model="form.roleIds" multiple placeholder="请选择角色" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.roleId" :label="r.roleName" :value="r.roleId"></el-option>
          </el-select>
        </el-form-item>
        <!-- 岗位：全局列表（不按部门联动） -->
        <el-form-item label="岗位" prop="postIds">
          <el-select v-model="form.postIds" multiple placeholder="请选择岗位" clearable style="width: 100%">
            <el-option v-for="p in postOptions" :key="p.postId" :label="p.postName" :value="p.postId"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <!-- Vue3：具名插槽 slot="footer" 改 #footer -->
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <!-- 这里的loading是el-button自带的属性 控制按钮能不能点 当是false时就是loading状态不触发就是能点 -->
        <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
// Vue3 组合式写法：<script setup lang="ts"> 没有 this、没有 data/methods/computed 选项
// 数据 → ref()/reactive()，函数 → 顶层函数，生命周期 → onXxx
import { ref, reactive, computed, onActivated, onMounted } from 'vue'
// <script setup lang="ts"> 里没有 this.$message，直接 import element-plus 的方法用
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserPage, getUserById, addUser, updateUser, deleteUser, resetUserPwd } from '@/api/user'
import { getPostList } from '@/api/post'
import { getRoleList } from '@/api/role'
import { getDeptTree } from '@/api/dept'
import type { FormInstance, FormRules } from 'element-plus'
import type { UserVO, RoleVO, PostVO, DeptVO, UserForm } from '@/types'

// 组件名必须保留（keep-alive exclude 靠名字匹配；开发工具里也好认）
defineOptions({ name: 'UserManage' })

//  原 data → ref()/reactive() 
const loading = ref(false)
const list = ref<UserVO[]>([])
const total = ref(0)
const query = reactive({
  pageNum: 1,
  pageSize: 10,
  userName: ''
})
// 下拉数据源
const roleOptions = ref<RoleVO[]>([])
const postOptions = ref<PostVO[]>([])   // 岗位：全局列表（不再按部门联动）
const deptTreeData = ref<DeptVO[]>([])  // 部门树（/dept/tree，任意层级）
const roleNameMap = ref<Record<number, string>>({})
// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
// 弹窗表单：UserForm 类型（userId 新增时是 null，所以设为可选）
const form = reactive<UserForm>({
  userId: null,
  userName: '',
  deptId: null,
  password: '',
  roleIds: [],
  postIds: []
})
//通过在form上绑 ：rules="formRules" 通过prop来判断
const formRules: FormRules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  // 部门必选（列表页要显示部门）
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  // 密码新增时必填（编辑时 prop 为 ''，不触发校验）
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  roleIds: [{ required: true, type: 'array', min: 1, message: '请选择角色', trigger: 'change' }]
}
// 模板 ref="userForm" 拿表单组件实例，用 .value 访问
// FormInstance | null：挂载前是 null，validate 调用处用 ! 断言
const userForm = ref<FormInstance | null>(null)

//  原 computed → computed(() => ...) =====
const dialogTitle = computed(() => (isEdit.value ? '编辑用户' : '新增用户'))

// 首次进入也拉数据：onMounted 兜底（keep-alive 异常/不缓存时 onActivated 不触发，页面会空白）
onMounted(() => {
  fetchList()
  loadOptions()
})
// 原 activated → onActivated：keep-alive 缓存页每次切回来都会执行（行为不变）
onActivated(() => {
  fetchList()
  loadOptions()
})

// ===== 原 methods → 顶层函数 =====
// 查询用户分页
async function fetchList() {
  loading.value = true
  try {
    const res = await getUserPage(query)
    list.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    loading.value = false
  }
}

// 加载下拉数据（角色列表/全部岗位/部门树）
// 创建了角色id和角色名对应的map 
async function loadOptions() {
  try {
    const roleRes = await getRoleList()
    roleOptions.value = roleRes.data
    roleNameMap.value = {}
    //roleRes 每一条数据都有 roleId roleName
    roleRes.data.forEach(r => {
      roleNameMap.value[r.roleId] = r.roleName
    })
    // 岗位：全局列表（和部门解耦，不按部门联动）
    const postRes = await getPostList()
    postOptions.value = postRes.data
    // 部门树（/dept/tree）：弹窗里选部门用
    const deptRes = await getDeptTree()
    deptTreeData.value = deptRes.data
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

function handleSearch() {
  query.pageNum = 1
  fetchList()
}

function handleReset() {
  query.userName = ''
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  dialogVisible.value = true
}

// 编辑：回显当前行数据（row 是表格当前行 UserVO）
async function handleEdit(row: UserVO) {
  isEdit.value = true
  dialogVisible.value = true
  try {
    const res = await getUserById(row.userId)
    const d = res.data
    form.userId = d.userId
    form.userName = d.userName
    form.deptId = d.deptId || null
    form.password = ''
    // 角色、岗位直接回显（岗位是全局列表，不需要联动）
    form.roleIds = d.roleIds || []
    form.postIds = d.postIds || []
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  }
}

async function handleSubmit() {
  // Vue3：validate() 返回 promise，校验不过会 reject → 用 try/catch 接住直接返回
  // ! 非空断言：模板 ref 挂载后一定有值
  try {
    await userForm.value!.validate()
  } catch (e) {
    return
  }
  //按钮进入loading状态不能再点
  saving.value = true
  try {
    // 提交体用 UserForm 类型：password 是可选字段，所以能动态赋值
    const payload: UserForm = {
      userId: form.userId,
      userName: form.userName,
      deptId: form.deptId ?? null,
      roleIds: form.roleIds,
      postIds: form.postIds
    }
    if (form.password) payload.password = form.password
    if (!form.password && isEdit.value) payload.password = undefined

    if (isEdit.value) {
      await updateUser(payload)
    } else {
      await addUser(payload)
    }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchList()
  } catch (e) {
    // 失败提示已由 axios 拦截器弹出
  } finally {
    saving.value = false
  }
}

// 重置密码：管理员把该用户密码重置为 123456（替代"修改密码"）
async function handleResetPwd(row: UserVO) {
  try {
    await ElMessageBox.confirm(`确定将用户「${row.userName}」的密码重置为 123456 吗？`, '提示', { type: 'warning' })
    await resetUserPwd(row.userId)
    ElMessage.success('已重置为 123456')
  } catch (e) {
    // 用户取消，或重置失败（失败提示已由 axios 拦截器弹出）
  }
}

// 删除
async function handleDelete(row: UserVO) {
  try {
    // 这个就是 vue2的this.$confirm（）
    await ElMessageBox.confirm(`确定删除用户「${row.userName}」吗？`, '提示', { type: 'warning' })
    await deleteUser(row.userId)
    ElMessage.success('删除成功')
    fetchList()
  } catch (e) {
    // 用户取消，或删除失败（失败提示已由 axios 拦截器弹出）
  }
}

function resetForm() {
  // Vue3：reactive 对象不能整体替换，用 Object.assign 覆盖回初始值
  // 注意：不清空 postOptions（岗位是全局列表，loadOptions 拉一次常驻；清空后下次打开弹窗会没数据）
  Object.assign(form, { userId: null, userName: '', deptId: null, password: '', roleIds: [], postIds: [] })
  //清除表单所有字段的校验提示（红框、错误文字），但不改变表单数据
  // ! 非空断言：模板 ref 挂载后一定有值
  if (userForm.value) userForm.value.clearValidate()
}
</script>

<style scoped>
.search-card {
  margin-bottom: 12px;
}

.toolbar {
  margin-bottom: 12px;
}

.pagination {
  margin-top: 14px;
  text-align: right;
}

.danger-text {
  color: #f56c6c;
}
</style>
