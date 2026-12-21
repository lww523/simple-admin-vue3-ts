package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.DictTypeDTO;
import com.example.admin.dto.DictTypePageDTO;
import com.example.admin.entity.SysDictType;
import com.example.admin.vo.DictTypeVO;

/**
 * 字典类型表 Service 接口
 */
public interface SysDictTypeService extends IService<SysDictType> {
    Page<DictTypeVO> page(DictTypePageDTO dto);

    void add(DictTypeDTO dto);

    void update(DictTypeDTO dto);

    void delete(Long dictId);
}
