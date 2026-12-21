package com.example.admin.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.example.admin.utils.UserHolder;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// 通用字段自动填充：
//  插入时自动填 createBy(创建人) / createTime(创建时间)
//  更新时自动填 updateBy(更新人) / updateTime(更新时间)
//  操作人取当前登录用户（UserHolder.getUserName()）
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        String operator = UserHolder.getUserName();
        if (operator != null) {
            this.strictInsertFill(metaObject, "createBy", String.class, operator);
        }
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        String operator = UserHolder.getUserName();
        if (operator != null) {
            this.strictUpdateFill(metaObject, "updateBy", String.class, operator);
        }
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
