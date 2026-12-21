package com.example.admin.dto;

import lombok.Data;

// 文件 重命名参数
@Data
public class FileUpdateDTO {

    // 文件ID
    private Long fileId;

    // 新名字（显示名）
    private String fileName;
}
