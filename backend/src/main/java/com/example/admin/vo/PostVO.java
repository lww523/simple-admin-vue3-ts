package com.example.admin.vo;

import lombok.Data;

// 岗位 返回给前端的数据
@Data
public class PostVO {

    private Long postId;

    private String postName;

    // 所属部门ID
    private Long deptId;
}
