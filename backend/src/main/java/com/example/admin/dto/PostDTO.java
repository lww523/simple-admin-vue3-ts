package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 岗位 新增/修改 请求参数
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostDTO {

    // 岗位ID（修改时必传）
    private Long postId;

    // 岗位名称
    private String postName;

    // 所属部门ID
    private Long deptId;
}
