package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 字典类型表（一个类型对应多条字典数据）
@Data
@TableName("sys_dict_type")
@AllArgsConstructor
@NoArgsConstructor
public class SysDictType {

    // 字典类型ID
    @TableId(type = IdType.AUTO)
    private Long dictId;

    // 类型显示名，如：用户状态
    private String dictName;

    // 类型编码，如：user_status
    private String dictType;

    // 字典状态
    private Integer status;
}
