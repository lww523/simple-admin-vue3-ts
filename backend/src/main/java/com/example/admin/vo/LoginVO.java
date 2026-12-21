package com.example.admin.vo;

import lombok.Data;

import java.util.List;

//登录成功返回给前端的数据
@Data
public class LoginVO {

    // token（后续请求放请求头 token 里）
    private String token;

    // 用户ID
    private Long userId;

    // 账号
    private String userName;

    // 角色ID列表
    private List<Long> roleIds;
}
