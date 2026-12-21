package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 岗位 分页查询参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostPageDTO {

    // 页码，从 1 开始
    private Integer pageNum;

    // 每页条数
    private Integer pageSize;

    // 岗位名称关键字，可空
    private String postName;

    // 所属部门ID，可空（传了只查该部门的岗位）
    private Long deptId;
}
