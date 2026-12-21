package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.RoleDTO;
import com.example.admin.dto.RolePageDTO;
import com.example.admin.entity.SysDept;
import com.example.admin.entity.SysRole;
import com.example.admin.entity.SysRoleMenu;
import com.example.admin.entity.SysUserRole;
import com.example.admin.mapper.SysDeptMapper;
import com.example.admin.mapper.SysRoleMapper;
import com.example.admin.mapper.SysRoleMenuMapper;
import com.example.admin.mapper.SysUserRoleMapper;
import com.example.admin.service.SysRoleService;
import com.example.admin.vo.RoleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

// 角色表 Service 实现
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Autowired
    private SysDeptMapper sysDeptMapper;

    @Override
    public List<RoleVO> listAll() {
        return this.list().stream().map(r -> {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(r, vo);
            fillDeptName(vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    //分页查询 还有页面里的角色名查询 返回的roleVo是没有menuId属性的
    public Page<RoleVO> page(RolePageDTO dto) {
        Page<SysRole> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        // 角色名有关键字才拼 like
        if (StringUtils.hasText(dto.getRoleName())) {
            wrapper.like(SysRole::getRoleName, dto.getRoleName());
        }
        // page wrapper两个作为筛选条件查询到角色表的数据
        Page<SysRole> result = this.page(page, wrapper);

        // 将查询的数据 做实体 → VO
        Page<RoleVO> voPage = new Page<>();
        voPage.setCurrent(result.getCurrent());
        voPage.setSize(result.getSize());
        voPage.setTotal(result.getTotal());
        //从result的records里取出主页数据
        //stream流map方法来改变数据类型 sysRole->RoleVO
        List<RoleVO> list = result.getRecords().stream().map(r-> {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(r, vo);
            fillDeptName(vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(list);
        return voPage;
    }

    // 按角色的 deptId 查部门名 填进 VO 封装方法
    private void fillDeptName(RoleVO vo) {
        if (vo.getDeptId() != null) {
            SysDept dept = sysDeptMapper.selectById(vo.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }
    }

    @Override
    //用于编辑弹窗页面的数据回显
    public RoleVO getRoleById(Long roleId) {
        SysRole role = this.getById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }

        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        fillDeptName(vo);

        // 查该角色勾选的菜单（编辑时前端树勾选回显）
        // 查改用户id在role_menu表里的菜单id有哪些
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
                            wrapper.eq(SysRoleMenu::getRoleId, roleId);
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(wrapper);
        vo.setMenuIds(roleMenus.stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList()));
        return vo;
    }

    @Override
    public void add(RoleDTO dto) {
        // 查重：角色名不能重复
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleName, dto.getRoleName());
        SysRole exist = this.getOne(wrapper);
        if (exist != null) {
            throw new BusinessException("角色已存在");
        }

        //DTO转成role表映射类
        SysRole role = new SysRole();
        BeanUtils.copyProperties(dto, role);
        // 先保存才有roleId
        this.save(role);
        // 对应的勾选的menuId要保存一下
        bindRoleMenus(role.getRoleId(), dto.getMenuIds());
    }

    @Override
    // 角色管理 编辑弹窗改好后确认提交数据库方法
    public void update(RoleDTO dto) {
        // 收到前端改好的数据 用dto接收的
        SysRole role = new SysRole();
        //dto 转数据库映射类 再入数据库
        BeanUtils.copyProperties(dto, role);
        this.updateById(role);

        // role_menu关联表更新 先删旧的，再插新的
        if (dto.getMenuIds() != null) {
            LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
            // 按"当前编辑的角色"删它自己的旧菜单关系（之前误写成 in(roleId, menuIds) 会误删其他角色）
            wrapper.eq(SysRoleMenu::getRoleId, dto.getRoleId());
            //在关联表里 把有关联的数据都删掉
            sysRoleMenuMapper.delete(wrapper);
            // 插入新的关系
            for (Long menuId : dto.getMenuIds()) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(dto.getRoleId());
                rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }
        }
    }

    @Override
    public void delete(Long roleId) {
        // 删除角色 同时 对应角色id 在role_menu里的菜单id也要删除
        LambdaQueryWrapper<SysRoleMenu> wrapper = new LambdaQueryWrapper<>();
                            wrapper.eq(SysRoleMenu::getRoleId, roleId);
        sysRoleMenuMapper.delete(wrapper);
        // 角色没了 那么 user_role表里的绑定也要删除
        LambdaQueryWrapper<SysUserRole> urWrapper = new LambdaQueryWrapper<>();
                            urWrapper.eq(SysUserRole::getRoleId, roleId);
        sysUserRoleMapper.delete(urWrapper);
        // 删角色本身
        this.removeById(roleId);
    }

    // 新增角色时绑定菜单列表（新增和修改共用）
    private void bindRoleMenus(Long roleId, List<Long> menuIds) {
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                //转成role_menu表映射类
               SysRoleMenu rm = new SysRoleMenu();
               rm.setRoleId(roleId);
               rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }
        }
    }
}
