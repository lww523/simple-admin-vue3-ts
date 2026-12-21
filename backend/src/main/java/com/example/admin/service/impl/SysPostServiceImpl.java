package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.PostDTO;
import com.example.admin.dto.PostPageDTO;
import com.example.admin.entity.SysPost;
import com.example.admin.mapper.SysPostMapper;
import com.example.admin.service.SysPostService;
import com.example.admin.vo.PostVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

// 岗位表 Service 实现

@Service
public class SysPostServiceImpl extends ServiceImpl<SysPostMapper, SysPost> implements SysPostService {

    @Override
    public List<PostVO> listAll(Long deptId) {
        LambdaQueryWrapper<SysPost> wrapper = new LambdaQueryWrapper<>();
        // 传了部门就只查该部门的岗位
        if (deptId != null) {
            wrapper.eq(SysPost::getDeptId, deptId);
        }
        return this.list(wrapper).stream().map(p -> {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(p, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public Page<PostVO> page(PostPageDTO dto) {
        Page<SysPost> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        LambdaQueryWrapper<SysPost> wrapper = new LambdaQueryWrapper<>();
        // 岗位名有关键字才拼 like
        if (StringUtils.hasText(dto.getPostName())) {
            // 因为加了@TableLogic 所以自动拼接 .eq(SysPost::getDelFlag,0)
            wrapper.like(SysPost::getPostName, dto.getPostName());
        }
        // 传了部门才按部门筛
        if (dto.getDeptId() != null) {
            wrapper.eq(SysPost::getDeptId, dto.getDeptId());
        }
        Page<SysPost> result = this.page(page, wrapper);

        // 实体 → VO
        Page<PostVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(p -> {
            PostVO vo = new PostVO();
            BeanUtils.copyProperties(p, vo);
            return vo;
        }).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public void add(PostDTO dto) {
        // 查重：同一个部门下岗位名不能重复
        LambdaQueryWrapper<SysPost> wrapper = new LambdaQueryWrapper<SysPost>().eq(SysPost::getPostName, dto.getPostName());
        if (dto.getDeptId() != null) {
            wrapper.eq(SysPost::getDeptId, dto.getDeptId());
        }
        SysPost exist = this.getOne(wrapper);
        if (exist != null) {
            throw new BusinessException("该部门下岗位已存在");
        }

        SysPost post = new SysPost();
        BeanUtils.copyProperties(dto, post);
        this.save(post);
    }

    @Override
    public void update(PostDTO dto) {
        SysPost post = new SysPost();
        BeanUtils.copyProperties(dto, post);
        this.updateById(post);
    }

    @Override
    public void delete(Long postId) {
        // 没有关联表，直接删
        this.removeById(postId);
    }
}
