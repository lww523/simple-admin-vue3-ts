package com.example.admin.dto;

import lombok.Data;

// 任务分页查询条件
@Data
public class JobPageDTO {

    // 页码
    private Integer pageNum = 1;

    // 每页条数
    private Integer pageSize = 10;

    // 任务描述（模糊查询用，可不传）
    private String jobDesc;
}
