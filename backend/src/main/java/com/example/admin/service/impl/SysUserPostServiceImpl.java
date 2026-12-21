package com.example.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.entity.SysUserPost;
import com.example.admin.mapper.SysUserPostMapper;
import com.example.admin.service.SysUserPostService;
import org.springframework.stereotype.Service;

/**
 * 用户-岗位关联表 Service 实现
 */
@Service
public class SysUserPostServiceImpl extends ServiceImpl<SysUserPostMapper, SysUserPost> implements SysUserPostService {
}
