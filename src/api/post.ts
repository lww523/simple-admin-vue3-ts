import request from './request'
import type { Result, PageQuery, PageResult, PostVO, PostForm } from '@/types'

// 岗位列表：GET /post/list，可选参数 deptId（选了部门就只返回该部门岗位）
export function getPostList(deptId?: number): Promise<Result<PostVO[]>> {
  return request.get<PostVO[]>('/post/list', { params: deptId ? { deptId } : {} })
}

// 岗位分页：GET /post/page，参数 { pageNum, pageSize, postName?, deptId? }
// deptId 用 number | null：下拉"全部部门"清空时值是 null
export function getPostPage(params: PageQuery & { postName?: string; deptId?: number | null }): Promise<Result<PageResult<PostVO>>> {
  return request.get<PageResult<PostVO>>('/post/page', { params })
}

// 新增岗位：POST /post/add，参数 { postName, deptId }（主键 postId 新增时为空 → 用 PostForm）
export function addPost(data: PostForm): Promise<Result<null>> {
  return request.post<null>('/post/add', data)
}

// 修改岗位：PUT /post/update（PostForm）
export function updatePost(data: PostForm): Promise<Result<null>> {
  return request.put<null>('/post/update', data)
}

// 删除岗位：DELETE /post/delete/{id}
export function deletePost(id: number): Promise<Result<null>> {
  return request.delete<null>(`/post/delete/${id}`)
}
