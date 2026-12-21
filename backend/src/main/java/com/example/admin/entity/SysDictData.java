package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 字典数据表
@Data
@TableName("sys_dict_data")
@AllArgsConstructor
@NoArgsConstructor
public class SysDictData {

    // 字典数据ID
    @TableId(type = IdType.AUTO)
    private Long dictDataId;

    // 归属类型编码
    private String dictType;

    // 显示值，如：启用
    private String dictLabel;

    // 存储值，如：1
    private String dictValue;

    // 排序（小的在前）
    private Integer sort;
}
