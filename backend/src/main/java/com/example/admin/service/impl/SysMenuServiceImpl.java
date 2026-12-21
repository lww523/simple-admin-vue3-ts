package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.MenuDTO;
import com.example.admin.entity.SysMenu;
import com.example.admin.entity.SysRoleMenu;
import com.example.admin.mapper.SysMenuMapper;
import com.example.admin.mapper.SysRoleMenuMapper;
import com.example.admin.service.SysMenuService;
import com.example.admin.vo.MenuVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 菜单权限表 Service 实现
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;
    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Override
    //菜单数据库表的生成树形式
    public List<MenuVO> tree() {
        //  查出全部菜单
        List<SysMenu> all = this.list();

        //  key是menuId value是对应的这一条数据  { 1→{menuId:1, title:"系统管理", parentId:0 }
        //  数据库映射类没有children属性 转成vo有children属性
        Map<Long, MenuVO> map = new HashMap<>();
        for (SysMenu menu : all) {
            MenuVO vo = new MenuVO();
            BeanUtils.copyProperties(menu, vo);
            map.put(vo.getMenuId(), vo);
        }

        //  遍历一遍，挂父子关系（同部门树套路）
        List<MenuVO> roots = new ArrayList<>();
        // 我设置插入父菜单时parentId都为0 是0的加在roots里 不是0的加在对应的parent的children里

        //循环 map 里所有的 MenuVO
        for (MenuVO vo : map.values()) {
            if (vo.getParentId() != null && vo.getParentId() == 0L) {
                roots.add(vo);
            } else {
                // vo 是 map.values() 里的一条节点；取出它的 parentId 属性
                // map.get(parentId) 拿到"这个 id 对应的那条数据" = 父节点
                //当前循环数据的父节点的数据=>parent
                MenuVO parent = map.get(vo.getParentId());
                if (parent != null) {
                    //然后把自己加进去
                    parent.getChildren().add(vo);
                }
            }
        }
        return roots;
    }

    @Override
    public void add(MenuDTO dto) {
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(dto, menu);
        this.save(menu);
    }

    @Override
    public void update(MenuDTO dto) {
        SysMenu menu = new SysMenu();
        BeanUtils.copyProperties(dto, menu);
        this.updateById(menu);
    }

    @Override
    public void delete(Long menuId) {
        //  有子菜单不能删
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
              wrapper.eq(SysMenu::getParentId, menuId);
        Long childCount = this.count(wrapper);
        if (childCount > 0) {
            throw new BusinessException("请先删除子菜单");
        }

        //  role_menu有关联要删一下里面的菜单
        LambdaQueryWrapper<SysRoleMenu> wrapper1 = new LambdaQueryWrapper<>();
              wrapper1.eq(SysRoleMenu::getMenuId, menuId);
        sysRoleMenuMapper.delete(wrapper1);

        //  删菜单本身
        this.removeById(menuId);
    }

    @Override
    public List<String> getPermsByUserId(Long userId) {
        // baseMapper 就是这个类的 SysMenuMapper，直接调自定义 SQL
        return this.baseMapper.selectPermsByUserId(userId);
    }


}
