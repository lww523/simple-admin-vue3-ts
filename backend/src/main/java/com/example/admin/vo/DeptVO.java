package com.example.admin.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

// 部门（平级返回给下拉框用；树形返回给部门管理页用）
@Data
public class DeptVO {

    private Long deptId;

    private String deptName;

    // 父部门ID（0=顶级）
    private Long parentId;

    // 子部门（树形接口填充）
    private List<DeptVO> children = new ArrayList<>();
}
