package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.DictTypeDTO;
import com.example.admin.dto.DictTypePageDTO;
import com.example.admin.entity.SysDictData;
import com.example.admin.entity.SysDictType;
import com.example.admin.mapper.SysDictDataMapper;
import com.example.admin.mapper.SysDictTypeMapper;
import com.example.admin.service.SysDictTypeService;
import com.example.admin.vo.DictTypeVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

// 字典类型表 Service 实现
@Service
public class SysDictTypeServiceImpl extends ServiceImpl<SysDictTypeMapper, SysDictType> implements SysDictTypeService {

    // 删除类型前要检查该类型下有没有数据，所以注入数据表的 Mapper
    @Autowired
    private SysDictDataMapper sysDictDataMapper;
    @Autowired
    private SysDictTypeMapper sysDictTypeMapper;

    @Override
    public Page<DictTypeVO> page(DictTypePageDTO dto) {
           Integer pn =  dto.getPageNum();
           Integer ps =  dto.getPageSize();
           Page<SysDictType> page = new Page<>();
           page.setCurrent(pn);
           page.setSize(ps);
           LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<>();
           if(dto.getDictName() != null && !StringUtils.isEmpty(dto.getDictName())) {
               wrapper.like(SysDictType::getDictName, dto.getDictName());
           }
           if(dto.getDictType() != null && !StringUtils.isEmpty(dto.getDictType())) {
               wrapper.like(SysDictType::getDictType, dto.getDictType());
           }
           if(dto.getStatus() != null) {
               wrapper.eq(SysDictType::getStatus, dto.getStatus());
           }
           // 拿到数据库映射类的数组
        List<SysDictType> sysDictTypeList = sysDictTypeMapper.selectList(page,wrapper);
           // 这个是DictTypeVO类型的数组
           List<DictTypeVO> dictTypeVOList = new ArrayList<>();
           // 映射类转VO类
           for (SysDictType sysDictType : sysDictTypeList) {
               DictTypeVO dictTypeVO = new DictTypeVO();
               BeanUtils.copyProperties(sysDictType, dictTypeVO);
               dictTypeVOList.add(dictTypeVO);
           }
           Page<DictTypeVO> dictTypeVOPage = new Page<>();
           dictTypeVOPage.setCurrent(page.getCurrent());
           dictTypeVOPage.setSize(page.getSize());
           dictTypeVOPage.setRecords(dictTypeVOList);
           dictTypeVOPage.setPages(page.getPages());
           dictTypeVOPage.setTotal(page.getTotal());
        return dictTypeVOPage;
    }

    @Override
    public void add(DictTypeDTO dto){
           SysDictType sysDictType = new SysDictType();
           BeanUtils.copyProperties(dto, sysDictType);
           String dtType =  sysDictType.getDictType();
           LambdaQueryWrapper<SysDictType> queryWrapper = new LambdaQueryWrapper<>();
           queryWrapper.eq(SysDictType::getDictType, dtType);
           Long count = sysDictTypeMapper.selectCount(queryWrapper);
           if(count > 0){
               throw new BusinessException("字典编码已存在");
           }else{
               sysDictTypeMapper.insert(sysDictType);
           }
    }

    @Override
    public void update(DictTypeDTO dto){
        //dto->表的映射类
        SysDictType sysDictType = new SysDictType();
        BeanUtils.copyProperties(dto, sysDictType);
        sysDictTypeMapper.updateById(sysDictType);
    }

    @Override
    public void delete(Long dictId){
        SysDictType dt= sysDictTypeMapper.selectById(dictId);
        if(dt == null){
          throw new BusinessException("不存在");
        }
        String dtType = dt.getDictType();
        LambdaQueryWrapper<SysDictType> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictType::getDictType, dtType);
        //查一下该类型下有多少数据
        LambdaQueryWrapper<SysDictData> wrapper1 = new LambdaQueryWrapper<>();
        wrapper1.eq(SysDictData::getDictType, dtType);
        Long count =  sysDictDataMapper.selectCount(wrapper1);
        if(count > 0){
            throw new BusinessException("请先删除该类型下的数据");
        }else{
            sysDictTypeMapper.delete(wrapper);
        }

    }

}
