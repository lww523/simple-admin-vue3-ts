import request, { download } from './request'
import type { Result, PageQuery, PageResult, FileVO, FileForm } from '@/types'
import type { AxiosResponse } from 'axios'

// 上传文件：POST /file/upload（multipart，字段 file）
// 注意：必须传 FormData（file 是 File 对象），不能包 {}
export function uploadFile(file: File): Promise<Result<FileVO>> {
  // 普通请求只能传文本，文件是二进制，要用 FormData 包裹
  // formData.append('file', file)：'file' 是 key，file 是 value，后端用 @RequestParam MultipartFile file 接收
  const formData = new FormData()
  formData.append('file', file)
  // timeout 60s：全局默认 10s，大文件上传容易超时；只对这个请求加长，其他接口不受影响
  return request.post<FileVO>('/file/upload', formData, { timeout: 60000 })
}

// 分页列表：GET /file/list，参数 { pageNum, pageSize, fileName? }
export function getFilePage(params: PageQuery & { fileName?: string }): Promise<Result<PageResult<FileVO>>> {
  return request.get<PageResult<FileVO>>('/file/list', { params })
}

// 重命名：PUT /file/update，参数 { fileId, fileName }（fileId 在打开弹窗时填 → 用 FileForm）
export function updateFile(data: FileForm): Promise<Result<null>> {
  return request.put<null>('/file/update', data)
}

// 删除：DELETE /file/delete/{fileId}
export function deleteFile(fileId: number): Promise<Result<null>> {
  return request.delete<null>(`/file/delete/${fileId}`)
}

// 下载：GET /file/download/{fileId}，blob 文件流
// 下载名在响应头 Content-Disposition 里（后端用"上传原名"设置的）
// 返回原始 AxiosResponse：页面要 res.data（Blob）+ 响应头
export function downloadFile(fileId: number): Promise<AxiosResponse> {
  return download(`/file/download/${fileId}`)
}
