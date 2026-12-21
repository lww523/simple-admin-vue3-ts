import request from './request'
import type { Result, PageQuery, PageResult, UserVO, UserForm, MenuNode } from '@/types'

// 用户分页：GET /user/page，参数 { pageNum, pageSize, userName? }
//Promise是返回值 后端返回值是 Result<Page<userVO>>
// 分页查询和筛选 如果userName传了就是筛选 没传就是分页查询 所以params需要PageQuery还有userName都在
//&左右边都要是对象 但是userName是一个属性所以{}包起来当作对象
//get只有两个参数 这里的意思 在PageQuery的基础上再加一个属性 userName
export function getUserPage(params: PageQuery & { userName?: string }): Promise<Result<PageResult<UserVO>>> {
  return request.get<PageResult<UserVO>>('/user/page', { params })
}

// 用户详情：GET /user/{id}（编辑回显用）
// 用户详情（编辑回显）：GET /user/{userId}，后端返回的 Result<userVO>
export function getUserById(id: number): Promise<Result<UserVO>> {
  //        响应业务数据的类型 就是data里面的数据是什么类型
  return request.get<UserVO>(`/user/${id}`)
}

// 当前登录用户个人信息：GET /user/profile（个人页面用，返回自己的账号+角色+岗位）
export function getUserProfile(): Promise<Result<UserVO>> {
  return request.get<UserVO>('/user/profile')
}

// 个人资料保存（只能改自己的账号/密码）：PUT /user/profile
// 用 Partial<UserForm>：个人页面只传 { userId, userName, password? }，不传角色岗位
export function updateProfile(data: Partial<UserForm>): Promise<Result<null>> {
  return request.put<null>('/user/profile', data)
}

// 管理员重置指定用户密码为 123456：PUT /user/resetPwd/{userId}
export function resetUserPwd(id: number): Promise<Result<null>> {
  return request.put<null>(`/user/resetPwd/${id}`)
}

// 当前用户菜单树：GET /user/menus（侧边栏/动态路由用） 后端返回Result<List<MenuVO>>
//后端返回 Result<List<MenuVO>> MenuVO 生成树模式 但是菜单表最后变成很多个生成树 前端接收的也是List<MenuVO> 
//MenuNode[]指代后端的List<MenuVO>
export function getUserMenus(): Promise<Result<MenuNode[]>> {
  //        响应业务数据的类型 就是data里面的数据是什么类型
  return request.get<MenuNode[]>('/user/menus')
}

// 新增用户：POST /user/add 
// 像这种增删改 后端Result里的data都是空的 所以这里写null就行
export function addUser(data: UserForm): Promise<Result<null>> {
  return request.post<null>('/user/add', data)
}

// 修改用户：PUT /user/update
export function updateUser(data: UserForm): Promise<Result<null>> {
  return request.put<null>('/user/update', data)
}

// 删除用户：DELETE /user/delete/{id}
export function deleteUser(id: number): Promise<Result<null>> {
  return request.delete<null>(`/user/delete/${id}`)
}
