package com.example.admin.dto;

import lombok.Data;

// 文件 分页查询参数
@Data
public class FilePageDTO {

    // 页码（默认1）
    private Integer pageNum = 1;

    // 每页条数（默认10）
    private Integer pageSize = 10;

    // 文件名（可选，模糊搜索）
    private String fileName;
}
