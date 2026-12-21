package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.DictDataDTO;
import com.example.admin.dto.DictDataPageDTO;
import com.example.admin.entity.SysDictData;
import com.example.admin.vo.DictDataVO;

import java.util.List;

/**
 * 字典数据表 Service 接口
 */
public interface SysDictDataService extends IService<SysDictData> {
    List<DictDataVO> listByType(String dictType);

    void add(DictDataDTO dto);

    void update(DictDataDTO dto);

    void delete(Long dictDataId);

    Page<DictDataVO> pageByType(DictDataPageDTO dto);
}
