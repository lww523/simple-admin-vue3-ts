package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserPageDTO {
    private Integer pageNum;   // 页码，从 1 开始
    private Integer pageSize;  // 每页条数
    private String userName;   // 搜索关键字 可空
}
