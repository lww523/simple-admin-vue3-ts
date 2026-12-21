package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.FilePageDTO;
import com.example.admin.dto.FileUpdateDTO;
import com.example.admin.entity.SysFile;
import com.example.admin.vo.SysFileVO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件表 Service 接口
 */
public interface SysFileService extends IService<SysFile> {

    // 上传文件：MultipartFile → 存磁盘 + 写库 → 返回文件信息
    SysFileVO upload(MultipartFile file);

    // 分页列表：fileName 可选模糊
    Page<SysFileVO> page(FilePageDTO dto);

    // 重命名：只改显示名 file_name，磁盘不动
    void update(FileUpdateDTO dto);

    // 删除：先删磁盘文件，再删库记录
    void delete(Long fileId);

    // 下载：查记录 → 读磁盘 → 返回文件流（文件名用上传原名，不走 Result）
    ResponseEntity<byte[]> download(Long fileId);
}
