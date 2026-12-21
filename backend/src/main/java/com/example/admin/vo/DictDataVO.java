package com.example.admin.vo;

import lombok.Data;

// 字典数据 返回（页面右侧列表 / 前端下拉框用）
@Data
public class DictDataVO {

    private Long dictDataId;

    private String dictType;

    private String dictLabel;

    private String dictValue;

    private Integer sort;
}
