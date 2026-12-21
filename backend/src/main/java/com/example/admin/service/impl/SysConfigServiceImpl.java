package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.ConfigDTO;
import com.example.admin.dto.ConfigPageDTO;
import com.example.admin.entity.SysConfig;
import com.example.admin.mapper.SysConfigMapper;
import com.example.admin.service.SysConfigService;
import com.example.admin.vo.SysConfigVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 参数表 Service 实现
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    // Redis 操作模板（存字符串 key-value 用这个最简单）
    // 用法：redisTemplate.opsForValue().set("config:" + key, value)
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void add(ConfigDTO dto) {
        // 校验 key 是否重复 → 入库 → 自动写 Redis（config:key = value）
        String configKey = dto.getConfigKey();
        String configValue = dto.getConfigValue();
        //dto->数据库映射类
        SysConfig sysConfig = new SysConfig();
        BeanUtils.copyProperties(dto, sysConfig);
        sysConfig.setCreateTime(LocalDateTime.now());
        LambdaQueryWrapper<SysConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysConfig::getConfigKey, configKey);
        Long count = sysConfigMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("增加过了");
        }
        sysConfigMapper.insert(sysConfig);
        stringRedisTemplate.opsForValue().set("config:" + configKey, configValue);
    }

    @Override
    public Page<SysConfigVO> page(ConfigPageDTO dto) {
        // 拆参 → wrapper like configName/configKey → 转 VO Page
        Integer pn = dto.getPageNum();
        Integer ps = dto.getPageSize();
        Page<SysConfig> page = new Page<>(pn, ps);
        LambdaQueryWrapper<SysConfig> queryWrapper = new LambdaQueryWrapper<>();
        if (dto.getConfigName() != null && !"".equals(dto.getConfigName())) {
            queryWrapper.like(SysConfig::getConfigName, dto.getConfigName());
        }
        if (dto.getConfigKey() != null && !"".equals(dto.getConfigKey())) {
            queryWrapper.like(SysConfig::getConfigKey, dto.getConfigKey());
        }
        List<SysConfig> sysConfigs = sysConfigMapper.selectList(page, queryWrapper);
        List<SysConfigVO> sysConfigVOS = new ArrayList<>();
        for (SysConfig sysConfig : sysConfigs) {
            SysConfigVO sysConfigVO = new SysConfigVO();
            BeanUtils.copyProperties(sysConfig, sysConfigVO);
            sysConfigVOS.add(sysConfigVO);
        }
        Page<SysConfigVO> sysConfigVOPage = new Page<>();
        sysConfigVOPage.setRecords(sysConfigVOS);
        sysConfigVOPage.setTotal(page.getTotal());
        sysConfigVOPage.setCurrent(dto.getPageNum());
        sysConfigVOPage.setSize(dto.getPageSize());
        sysConfigVOPage.setPages(page.getPages());
        return sysConfigVOPage;
    }

    @Override
    public void update(ConfigDTO dto) {
        //  先查记录（不存在就不往下走）
        SysConfig sysConfig = sysConfigMapper.selectById(dto.getConfigId());
        if (sysConfig == null) {
            throw new BusinessException("参数不存在");
        }
        //  dto -> 数据库映射类，改值
        String configKey = dto.getConfigKey();
        String configValue = dto.getConfigValue();
        SysConfig updateConfig = new SysConfig();
        BeanUtils.copyProperties(dto, updateConfig);
        sysConfigMapper.updateById(updateConfig);
        //  自动写 Redis：SET key value 覆盖旧值（不用先删后加）
        stringRedisTemplate.opsForValue().set("config:" + configKey, configValue);

    }

    @Override
    public void delete(Long configId) {
        // 拿 configKey 去删 Redis，查完再删库
        SysConfig sysConfig = sysConfigMapper.selectById(configId);
        if (sysConfig == null) {
            throw new BusinessException("参数不存在");
        }
        // 删库
        sysConfigMapper.deleteById(configId);
        // 用查出来的 configKey 删 Redis
        stringRedisTemplate.delete("config:" + sysConfig.getConfigKey());
    }

    @Override
    // 手动 把所有参数写到redis里
    public void syncRedis() {
        // 查出全部参数 → 循环逐个 set 进 Redis（手动按钮全量同步）
        //查所有参数
        List<SysConfig> all = sysConfigMapper.selectList(null);
        //循环写redis
        for (SysConfig sysConfig : all) {
            stringRedisTemplate.opsForValue().set("config:" + sysConfig.getConfigKey(), sysConfig.getConfigValue());
        }
    }
}
