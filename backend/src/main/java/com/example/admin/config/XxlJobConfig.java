package com.example.admin.config;

import com.xxl.job.core.executor.impl.XxlJobSpringExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class XxlJobConfig {

    private static Logger logger = LoggerFactory.getLogger(XxlJobConfig.class);

    /** 调度中心地址（yml 里的 xxl.job.admin.addresses） */
    @Value("${xxl.job.admin.addresses}")
    private String adminAddresses;

    /** 通信密钥（yml 里的 xxl.job.accessToken） */
    @Value("${xxl.job.accessToken}")
    private String accessToken;

    // 执行器名字（yml 里的 xxl.job.executor.appname）
    @Value("${xxl.job.executor.appname}")
    private String appname;

    /** 执行器自定义地址（空 = 自动探测） */
    @Value("${xxl.job.executor.address}")
    private String address;

    /** 执行器 IP（空 = 自动获取） */
    @Value("${xxl.job.executor.ip}")
    private String ip;

    /** 执行器通信端口（yml 里的 xxl.job.executor.port） */
    @Value("${xxl.job.executor.port}")
    private int port;

    /** 任务执行日志路径 */
    @Value("${xxl.job.executor.logpath}")
    private String logPath;

    /** 日志保留天数 */
    @Value("${xxl.job.executor.logretentiondays}")
    private int logRetentionDays;

    @Bean
    public XxlJobSpringExecutor xxlJobExecutor() {
        logger.info(">>>>>>>>>>> xxl-job config init.");

        XxlJobSpringExecutor xxlJobSpringExecutor = new XxlJobSpringExecutor();
        xxlJobSpringExecutor.setAdminAddresses(adminAddresses);
        xxlJobSpringExecutor.setAppname(appname);
        xxlJobSpringExecutor.setAddress(address);
        xxlJobSpringExecutor.setIp(ip);
        xxlJobSpringExecutor.setPort(port);
        xxlJobSpringExecutor.setAccessToken(accessToken);
        xxlJobSpringExecutor.setLogPath(logPath);
        xxlJobSpringExecutor.setLogRetentionDays(logRetentionDays);

        return xxlJobSpringExecutor;
    }
}
