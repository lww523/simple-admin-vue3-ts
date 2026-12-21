package com.example.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

// 文件 返回VO
@Data
public class SysFileVO {

    // 文件ID
    private Long fileId;

    // 显示名
    private String fileName;

    // 文件大小（字节）
    private Long fileSize;

    // 文件类型（扩展名）
    private String fileType;

    // 上传时间
    private LocalDateTime createTime;

    // 访问地址（/uploads/存储名，前端直接拼在 8080 后面就能预览/下载）
    private String url;
}
