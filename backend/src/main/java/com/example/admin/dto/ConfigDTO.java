package com.example.admin.dto;

import lombok.Data;

// 参数 新增/修改 参数
@Data
public class ConfigDTO {

    // 参数ID（修改时必传，新增不传）
    private Long configId;

    // 参数名称（如 上传大小上限）
    private String configName;

    // 参数键（如 upload_limit）
    private String configKey;

    // 参数值（如 10）
    private String configValue;

    // 备注
    private String remark;
}
