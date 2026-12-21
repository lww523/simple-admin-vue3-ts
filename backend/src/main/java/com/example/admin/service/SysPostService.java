package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.PostDTO;
import com.example.admin.dto.PostPageDTO;
import com.example.admin.entity.SysPost;
import com.example.admin.vo.PostVO;

import java.util.List;

/**
 * 岗位表 Service 接口
 */
public interface SysPostService extends IService<SysPost> {

    /** 岗位列表（下拉框用，可按部门筛选，deptId 为空返回全部） */
    List<PostVO> listAll(Long deptId);

    /** 分页查询 */
    Page<PostVO> page(PostPageDTO dto);

    /** 新增 */
    void add(PostDTO dto);

    /** 修改 */
    void update(PostDTO dto);

    /** 删除 */
    void delete(Long postId);
}
