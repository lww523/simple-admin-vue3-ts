package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.admin.common.BusinessException;
import com.example.admin.dto.FilePageDTO;
import com.example.admin.dto.FileUpdateDTO;
import com.example.admin.entity.SysFile;
import com.example.admin.mapper.SysFileMapper;
import com.example.admin.service.SysFileService;
import com.example.admin.vo.SysFileVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// 文件表 Service 实现
@Slf4j
@Service
public class SysFileServiceImpl extends ServiceImpl<SysFileMapper, SysFile> implements SysFileService {

    @Autowired
    private SysFileMapper sysFileMapper;

    // 文件上传目录：从配置文件读取（本地 D:/uploads，服务器 /opt/uploads）
    // 配置项 app.upload-dir，没配置时默认 D:/uploads/（保证本地直接跑不报错）
    @Value("${app.upload-dir:D:/uploads/}")
    private String uploadDir;

    @Override
    //MultipartFile 包含文件流 file.getBytes()获取
    //原始文件名：file.getOriginalFilename()
    //文件大小： file.getSize（）
    //表单字段名：file.getName()
    //内容类型：file.getContentType()
    public SysFileVO upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件为空");
        }
        String name = file.getOriginalFilename();
        // 扩展名（不带点，如 xlsx）——存数据库 file_type 字段用
        String suffix = name.substring(name.lastIndexOf(".") + 1);
        // 去掉扩展名的主体（如：测试）——同名加 (1) 时拼名字用
        // name.lastIndexOf(".") name里最后一个.的位置
        String base = name.substring(0, name.lastIndexOf("."));
        String ext = "." + suffix;   // .xlsx
        //看有没有上传目录 没有就建一个（目录由配置 app.upload-dir 决定）
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 计算最终磁盘名：已存在同名 → 自动加 (1)、(2)...
        // 测试.xlsx 传两次 → 第一次存 测试.xlsx，第二次存 测试(1).xlsx（不覆盖旧的）
        String storeName = name;
        File target = new File(uploadDir, storeName);
        int i = 1;
        while (target.exists()) {
            storeName = base + "(" + i + ")" + ext;
            target = new File(uploadDir, storeName);
            i++;
        }
        // 写入磁盘
        try {
            file.transferTo(target);
        } catch (java.io.IOException e) {
            e.printStackTrace();
            throw new BusinessException("写入磁盘失败");
        }
        // 这次上传的文件写入数据库记录
        SysFile sysFile = new SysFile();
        sysFile.setFileName(name);
        //在磁盘的文件名（现在是原名，和 fileName 一样）
        sysFile.setFilePath(storeName);
        //大小
        sysFile.setFileSize(file.getSize());
        //文件名后缀
        sysFile.setFileType(suffix);
        sysFile.setCreateTime(LocalDateTime.now());
        sysFileMapper.insert(sysFile);
        SysFileVO vo = new SysFileVO();
        BeanUtils.copyProperties(sysFile, vo);
        // 给前端拼接的 这样就可以在网页上预览文件了
        vo.setUrl("/uploads/" + storeName);
        return vo;
    }

    @Override
    public Page<SysFileVO> page(FilePageDTO dto) {
    Integer ps =  dto.getPageSize();
    Integer pn =  dto.getPageNum();
    Page<SysFile> page = new Page<>(pn,ps);
    LambdaQueryWrapper<SysFile> queryWrapper = new LambdaQueryWrapper<>();
    if(dto.getFileName()!=null && !"".equals(dto.getFileName())){
        queryWrapper.like(SysFile::getFileName,dto.getFileName());
    }
    List<SysFile> list = sysFileMapper.selectList(page,queryWrapper);
    List<SysFileVO> fvList = new ArrayList<>();
    for (SysFile sysFile : list) {
        SysFileVO fv = new SysFileVO();
        BeanUtils.copyProperties(sysFile,fv);
        //记得要给vo加上这个
        fv.setUrl("/uploads/" + sysFile.getFilePath());
        fvList.add(fv);
    }
    Page<SysFileVO> pageVO = new Page<>();
    pageVO.setRecords(fvList);
    pageVO.setTotal(page.getTotal());
    pageVO.setSize(page.getSize());
    pageVO.setPages(page.getPages());
    pageVO.setCurrent(page.getCurrent());

    return pageVO;
    }

    @Override
    public void update(FileUpdateDTO dto) {
        // 查记录 → 改 file_name → updateById
    Long id =  dto.getFileId();
    SysFile sysFile = sysFileMapper.selectById(id);
    if(sysFile == null){
        throw new BusinessException("文件不存在");
    }
    SysFile updateSysFile = new SysFile();
    BeanUtils.copyProperties(dto,updateSysFile);
    sysFileMapper.updateById(updateSysFile);
    }

    @Override
    public void delete(Long fileId) {
        //查记录 → 删磁盘 new File("D:/uploads/"+filePath).delete() → removeById
        SysFile sysFile = sysFileMapper.selectById(fileId);
        if(sysFile == null){
            throw new BusinessException("选中删除的文件不存在");
        }
        //先删磁盘
        //创建一个"路径字符串的包装对象
        File diskFile = new File(uploadDir, sysFile.getFilePath());
        //去磁盘上查找该路径
        if (diskFile.exists()) {
            diskFile.delete();        // 把真实文件删掉
        }
        //删库
        sysFileMapper.deleteById(fileId);
    }

    @Override
    // 下载：查记录 → 读磁盘 → 文件流返回（文件名 = 上传原名，不走 Result）
    public ResponseEntity<byte[]> download(Long fileId) {
        // 查记录（拿磁盘存储名 + 上传原名）
        SysFile sysFile = sysFileMapper.selectById(fileId);
        if (sysFile == null) {
            throw new BusinessException("文件不存在");
        }
        // new File 一个路径的包装对象
        File diskFile = new File(uploadDir, sysFile.getFilePath());
        byte[] bytes;
        try {
            // 进这个路径文件里读内容
            bytes = Files.readAllBytes(diskFile.toPath());
        } catch (IOException e) {
            // 文件在磁盘上丢了/被占用/损坏：IOException 接住转成业务异常，提示友好且能查日志
            log.error("下载文件读取失败: fileId={}, path={}", fileId, sysFile.getFilePath(), e);
            throw new BusinessException("文件读取失败，文件可能已丢失或损坏");
        }
        // 准备响应头
        HttpHeaders headers = new HttpHeaders();
        // 响应头告诉浏览器"附件下载 + 文件名=上传原名" attachment 表示附件下载 ，下载后默认文件名叫sysFile.getFileName()
        headers.setContentDispositionFormData("attachment", sysFile.getFileName());
        // 告诉浏览器：内容是"二进制流"
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        //把 把文件字节、响应头、状态码一起返回给前端
        return new ResponseEntity<>(bytes, headers, HttpStatus.OK);
    }
}
