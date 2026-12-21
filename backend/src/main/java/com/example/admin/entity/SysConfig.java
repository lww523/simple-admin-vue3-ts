package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 系统参数表
@Data
@TableName("sys_config")
@AllArgsConstructor
@NoArgsConstructor
public class SysConfig {

    // 参数ID
    @TableId(type = IdType.AUTO)
    private Long configId;

    // 参数名称（给人看的，如 上传大小上限）
    private String configName;

    // 参数键（给代码用的，如 upload_limit，Redis 的 key 用它）
    private String configKey;

    // 参数值（如 10）
    private String configValue;

    // 备注
    private String remark;

    // 创建时间（后端 set）
    private LocalDateTime createTime;
}
