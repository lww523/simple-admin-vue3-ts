package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.DictDataDTO;
import com.example.admin.dto.DictDataPageDTO;
import com.example.admin.entity.SysDictData;
import com.example.admin.entity.SysDictType;
import com.example.admin.mapper.SysDictDataMapper;
import com.example.admin.mapper.SysDictTypeMapper;
import com.example.admin.service.SysDictDataService;
import com.example.admin.vo.DictDataVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// 字典数据表 Service 实现
@Service
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictData> implements SysDictDataService {

    @Autowired
    private SysDictDataMapper sysDictDataMapper;

    @Autowired
    private SysDictTypeMapper sysDictTypeMapper;

    // Redis 操作模板（和参数管理一样，存字符串 key-value）
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    // 依靠主表的dictType进子表拿所有的具体字典
    public List<DictDataVO> listByType(String dictType){
        //先判断选用的字典是不是启用状态
            LambdaQueryWrapper<SysDictType> a = new LambdaQueryWrapper<>();
            a.eq(SysDictType::getDictType, dictType);
            SysDictType sdt =  sysDictTypeMapper.selectOne(a);
            if (sdt == null) {
               throw new BusinessException("字典类型不存在");
            }
            Integer b =  sdt.getStatus();
            if(b == 1){
               throw new BusinessException("选用的字典状态为不启用");
            }
            //先查redis
            Map<Object, Object> map  = stringRedisTemplate.opsForHash().entries("dict:" + dictType);
        if (map != null && !map.isEmpty()) {
            // List<DictDataVO>（field=存储值，value=显示值）
            List<DictDataVO> list = new ArrayList<>();
            //map.entrySet()=>返回一个 Set 集合，里面装着 3 个 Entry 对象 Entry就是一个键值对
            for (Map.Entry<Object, Object> e : map.entrySet()) {
                DictDataVO vo = new DictDataVO();
                vo.setDictValue(String.valueOf(e.getKey()));
                vo.setDictLabel(String.valueOf(e.getValue()));
                list.add(vo);
            }
            return list;
        }

            // 字典状态是启动状态再往下细察具体的字典值
            LambdaQueryWrapper<SysDictData> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SysDictData::getDictType, dictType);
            queryWrapper.orderByAsc(SysDictData::getSort);
            // 是dictType的具体字典有哪些
            List<SysDictData> sysDictDataList = baseMapper.selectList(queryWrapper);
            List<DictDataVO> dictDataVOList = new ArrayList<>();
            for (SysDictData sysDictData : sysDictDataList) {
                DictDataVO dictDataVO = new DictDataVO();
                BeanUtils.copyProperties(sysDictData, dictDataVO);
                dictDataVOList.add(dictDataVO);
            }
        // 回填缓存：把查库结果写进 Redis Hash（下次直接走缓存，不用再查库）
        for (DictDataVO vo : dictDataVOList) {
            stringRedisTemplate.opsForHash().put("dict:" + dictType, vo.getDictValue(), vo.getDictLabel());
        }
        return dictDataVOList;
    }
    @Override
    public void add(DictDataDTO dto){
        //先看看有没有重复的字典选项（同一类型 + 同一显示值才算重复）
        LambdaQueryWrapper<SysDictData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictData::getDictType, dto.getDictType())   // 同一个类型
                .eq(SysDictData::getDictLabel, dto.getDictLabel()); // 同一个显示值
        Long count= sysDictDataMapper.selectCount(wrapper);
        if(count>0){
            throw new BusinessException("该类型下已存在此显示值");
        }
        SysDictData sysDictData = new SysDictData();
        BeanUtils.copyProperties(dto, sysDictData);
        sysDictDataMapper.insert(sysDictData);
        // hash的形式 如果第一次插入详细字典数据 那就新建一个key 如果是多次插入直接插入
        stringRedisTemplate.opsForHash().put("dict:" + dto.getDictType(), dto.getDictValue(), dto.getDictLabel());
    }
    @Override
    public void update(DictDataDTO dto){
        //先查数据库里有没有要修改的这条数据
        SysDictData old = sysDictDataMapper.selectById(dto.getDictDataId());
        if (old == null) {
            throw new BusinessException("字典数据不存在");
        }
        SysDictData sysDictData = new SysDictData();
        // 把修改页面 填写的数据放到一个新的SysDictData类对象里
        BeanUtils.copyProperties(dto, sysDictData);
        //根据 sysDictData类对象里被 @TableId 标记的主键字段去update
        sysDictDataMapper.updateById(sysDictData);
        // 如果改了label直接put就行 改了value就要先删再加
        if (!old.getDictValue().equals(dto.getDictValue())) {
            stringRedisTemplate.opsForHash().delete("dict:" + old.getDictType(), old.getDictValue());
        }
        stringRedisTemplate.opsForHash().put("dict:" + dto.getDictType(), dto.getDictValue(), dto.getDictLabel());
    }
    @Override
    public void delete(Long dictDataId){
        // 先查记录：拿 dictType+dictValue 拼 Redis key
        SysDictData sysDictData = sysDictDataMapper.selectById(dictDataId);
        if (sysDictData == null) {
            throw new BusinessException("字典数据不存在");
        }
        LambdaQueryWrapper<SysDictData> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysDictData::getDictDataId, dictDataId);
        sysDictDataMapper.delete(queryWrapper);
        // 同步删 Redis：从这个类型的 Hash 里删掉这一项
        stringRedisTemplate.opsForHash().delete("dict:" + sysDictData.getDictType(), sysDictData.getDictValue());
    }
    @Override
    public Page<DictDataVO> pageByType(DictDataPageDTO dto){
           Integer ps = dto.getPageSize();
           Integer pn = dto.getPageNum();
         Page<SysDictData> page = new Page<>(pn,ps);
         LambdaQueryWrapper<SysDictData> queryWrapper = new LambdaQueryWrapper<>();
         // dictType 为空 = 查全部字典数据；有值才按类型过滤
         if (StringUtils.hasText(dto.getDictType())) {
            queryWrapper.eq(SysDictData::getDictType, dto.getDictType());
         }
         queryWrapper.orderByAsc(SysDictData::getSort);
         if (StringUtils.hasText(dto.getDictLabel())) {
            queryWrapper.like(SysDictData::getDictLabel, dto.getDictLabel());
         }
         List<SysDictData> ddList =  sysDictDataMapper.selectList(page,queryWrapper);
         List<DictDataVO> dictDataVOList = new ArrayList<>();
         for (SysDictData sysDictData : ddList) {
             DictDataVO dictDataVO = new DictDataVO();
             BeanUtils.copyProperties(sysDictData, dictDataVO);
             dictDataVOList.add(dictDataVO);
         }
         Page<DictDataVO> dictDataVOPage = new Page<>();
         dictDataVOPage.setRecords(dictDataVOList);
         dictDataVOPage.setTotal(page.getTotal());
         dictDataVOPage.setCurrent(page.getCurrent());
         dictDataVOPage.setSize(page.getSize());
        dictDataVOPage.setPages(page.getPages());
        return dictDataVOPage;
    }

}
