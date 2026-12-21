package com.example.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.admin.dto.JobPageDTO;
import com.example.admin.entity.JobInfo;
import com.example.admin.mapper.JobInfoMapper;
import com.example.admin.service.JobInfoService;
import com.example.admin.service.XxlJobApiService;
import com.example.admin.vo.JobInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobInfoServiceImpl implements JobInfoService {

    @Resource
    private JobInfoMapper jobInfoMapper;

    @Resource
    private XxlJobApiService xxlJobApiService;

    @Override
    public Page<JobInfoVO> page(JobPageDTO dto) {

        Page<JobInfo> page = new Page<>();
        page.setCurrent(dto.getPageNum());
        page.setSize(dto.getPageSize());

        LambdaQueryWrapper<JobInfo> wrapper = new LambdaQueryWrapper<>();
        if (dto.getJobDesc() != null && !dto.getJobDesc().isEmpty()) {
            wrapper.like(JobInfo::getJobDesc, dto.getJobDesc());
        }
        wrapper.orderByDesc(JobInfo::getId);

        Page<JobInfo> entityPage = jobInfoMapper.selectPage(page, wrapper);

        //  实体转 VO
        List<JobInfoVO> voList = new ArrayList<>();
        for (JobInfo jobInfo : entityPage.getRecords()) {
            JobInfoVO vo = new JobInfoVO();
            BeanUtils.copyProperties(jobInfo, vo);
            voList.add(vo);
        }

        //  组装 VO 分页
        Page<JobInfoVO> voPage = new Page<>();
        voPage.setCurrent(entityPage.getCurrent());
        voPage.setSize(entityPage.getSize());
        voPage.setTotal(entityPage.getTotal());
        voPage.setPages(entityPage.getPages());
        voPage.setRecords(voList);
        return voPage;
    }

    // 启动：先登录拿 cookie，再带 cookie 调 admin
    @Override
    public String start(Integer id) {
        String cookie = xxlJobApiService.loginAndGetCookie();
        if (cookie == null) {
            return "连接失败：登录未拿到cookie";
        }
        String result = xxlJobApiService.startJob(id, cookie);
        // xxl-job 返回 ReturnT 的 JSON，code=200 表示成功
        if (result != null && result.contains("\"code\":200")) {
            return "启动成功";
        }
        return "启动失败：" + result;
    }

    @Override
    public String stop(Integer id) {
        String cookie = xxlJobApiService.loginAndGetCookie();
        if (cookie == null) {
            return "连接失败：登录未拿到凭证";
        }
        String result = xxlJobApiService.stopJob(id, cookie);
        if (result != null && result.contains("\"code\":200")) {
            return "停止成功";
        }
        return "停止失败：" + result;
    }

    @Override
    public String trigger(Integer id) {
        String cookie = xxlJobApiService.loginAndGetCookie();
        if (cookie == null) {
            return "连接失败：登录未拿到凭证";
        }
        String result = xxlJobApiService.triggerJob(id, cookie);
        if (result != null && result.contains("\"code\":200")) {
            return "执行成功";
        }
        return "执行失败：" + result;
    }
}
