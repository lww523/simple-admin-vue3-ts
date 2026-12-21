package com.example.admin.job;

import com.xxl.job.core.handler.annotation.XxlJob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DemoJobHandler {

    private static Logger logger = LoggerFactory.getLogger(DemoJobHandler.class);

    //在xml文件选中 使用的执行器 然后在这里写任务 @XxlJob("demoJobHandler")对应JobHandler
    // demoJobHandler（）就是对应的执行流程
    @XxlJob("demoJobHandler")
    public void demoJobHandler() throws Exception {
        // ===== 定时任务要执行的业务逻辑写这里 =====
        System.out.println("XXL-JOB 执行了 demoJobHandler，当前时间：" + new java.util.Date());
        logger.info("XXL-JOB demoJobHandler executed.");
    }
    @XxlJob("demoJobHandler2")
    public void demoJobHandler2() throws Exception {
        System.out.println(" 执行了 demoJobHandler2" + new java.util.Date());
    }
}
