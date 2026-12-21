package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.DeptDTO;
import com.example.admin.entity.SysDept;
import com.example.admin.mapper.SysDeptMapper;
import com.example.admin.service.SysDeptService;
import com.example.admin.vo.DeptVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//部门表 Service 实现（树形：parentId 0=顶级，任意层级）
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<DeptVO> listAll() {
        // 查出全部部门，转成 VO 返回（平级，下拉框用）
        return this.list().stream().map(d -> {
            DeptVO vo = new DeptVO();
            BeanUtils.copyProperties(d, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DeptVO> tree() {
        // 查全部部门 → 组装成树（和菜单树同一套思路）
        Map<Long, DeptVO> map = new HashMap<>();
        for (SysDept d : this.list()) {
            DeptVO vo = new DeptVO();
            BeanUtils.copyProperties(d, vo);
            map.put(vo.getDeptId(), vo);
        }
        List<DeptVO> roots = new ArrayList<>();
        for (DeptVO vo : map.values()) {
            if (vo.getParentId() == null || vo.getParentId() == 0L) {
                roots.add(vo);
            } else {
                DeptVO parent = map.get(vo.getParentId());
                if (parent != null) {
                    parent.getChildren().add(vo);
                }
            }
        }
        return roots;
    }

    @Override
    public void add(DeptDTO dto) {
        // 部门名不能重复
        SysDept exist = this.getOne(new LambdaQueryWrapper<SysDept>().eq(SysDept::getDeptName, dto.getDeptName()));
        if (exist != null) {
            throw new BusinessException("部门已存在");
        }

        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        // 不传上级就默认顶级
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        this.save(dept);
    }

    @Override
    public void update(DeptDTO dto) {
        // 修改时不能把自己挂到自己下面（防止成环）
        if (dto.getParentId() != null && dto.getParentId().equals(dto.getDeptId())) {
            throw new BusinessException("上级部门不能是自己");
        }
        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        this.updateById(dept);
    }

    @Override
    public void delete(Long deptId) {
        // 有子部门不能删：先查 parent_id = deptId 的行
        Long count = this.count(new LambdaQueryWrapper<SysDept>().eq(SysDept::getParentId, deptId));
        if (count > 0) {
            throw new BusinessException("该部门下有子部门，请先删除子部门");
        }
        this.removeById(deptId);
    }
}
