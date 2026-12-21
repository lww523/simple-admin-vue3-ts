package com.example.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.DeptDTO;
import com.example.admin.entity.SysDept;
import com.example.admin.vo.DeptVO;

import java.util.List;

/**
 * 部门表 Service 接口
 */
public interface SysDeptService extends IService<SysDept> {

    /** 部门列表（平级，前端下拉框用） */
    List<DeptVO> listAll();

    /** 部门树（树形，部门管理页/上级部门选择用，任意层级） */
    List<DeptVO> tree();

    /** 新增 */
    void add(DeptDTO dto);

    /** 修改 */
    void update(DeptDTO dto);

    /** 删除 */
    void delete(Long deptId);
}
