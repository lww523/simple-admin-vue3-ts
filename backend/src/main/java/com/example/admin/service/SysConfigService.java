package com.example.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.admin.dto.ConfigDTO;
import com.example.admin.dto.ConfigPageDTO;
import com.example.admin.entity.SysConfig;
import com.example.admin.vo.SysConfigVO;

/**
 * 参数表 Service 接口
 */
public interface SysConfigService extends IService<SysConfig> {

    // 新增参数：入库 + 自动写 Redis
    void add(ConfigDTO dto);

    // 分页列表：configName/configKey 可选模糊
    Page<SysConfigVO> page(ConfigPageDTO dto);

    // 修改参数：入库 + 自动写 Redis
    void update(ConfigDTO dto);

    // 删除参数：删库 + 删 Redis 里的 key
    void delete(Long configId);

    // 手动同步：把所有参数重新写一遍 Redis
    void syncRedis();
}
