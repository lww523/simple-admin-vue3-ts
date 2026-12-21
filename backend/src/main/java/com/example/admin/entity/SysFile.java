package com.example.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 文件管理表
@Data
@TableName("sys_file")
@AllArgsConstructor
@NoArgsConstructor
public class SysFile {

    // 文件ID
    @TableId(type = IdType.AUTO)
    private Long fileId;

    // 显示名（用户看到的原名，重命名只改它）
    private String fileName;

    // 存储名（磁盘真实文件名，UUID，永远不变）
    private String filePath;

    // 文件大小（字节）
    private Long fileSize;

    // 文件类型（扩展名，如 xlsx/png/pdf）
    private String fileType;

    // 上传时间（后端上传时 set）
    private LocalDateTime createTime;
}
