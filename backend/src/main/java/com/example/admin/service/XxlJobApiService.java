package com.example.admin.service;


import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.List;


@Service
public class XxlJobApiService {
    // 地址
    private static final String ADMIN_URL = "http://127.0.0.1:8082/xxl-job-admin";

    // 登录 拿cookie
    public String loginAndGetCookie() {
        //第一步 拿发请求的工具
        RestTemplate restTemplate = new RestTemplate();
        //拼参数 设置请求头
        HttpHeaders headers = new HttpHeaders();
        //设置请求头里加上ContentType 设置 Content-Type 为 application/x-www-form-urlencoded
        //告诉服务器："我的请求体是表单编码格式" 数据以 key=value&key2=value2 的形式编码在请求体中
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        //拼装请求体
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("userName", "admin");
        params.add("password", "123456");
        // params放数据的 headers决定请求体的格式 告诉服务器 params里的数据是什么格式
        //params按照headers格式组装好数据
        ///这个不是发请求 是组装 把请求体和对应的格式组装成request对象
        // 让接收方知道 请求体的数据怎么读 请求头加请求体 合成一个请求
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        ///发送请求和接收响应的 response是接收  restTemplate.postForEntity是发送请求
        //第一个参数是url访问登录地址  request是打包好的请求 String.class是response是String格式
        ResponseEntity<String> response = restTemplate.postForEntity(ADMIN_URL + "/login", request, String.class);
        //从响应头里拿cookie
        List<String> setCookies = response.getHeaders().get("Set-Cookie");
        if (setCookies != null) {
            for (String cookie : setCookies) {
                if (cookie.startsWith("XXL_JOB_LOGIN_IDENTITY=")) {
                    //按分号拆成数组取第一个元素
                    return cookie.split(";")[0];   // 只要 "XXL_JOB_LOGIN_IDENTITY=xxx"，去掉后面的属性
                }
            }
        }
        return null;
    }

    // 启动任务（带 cookie 调 admin）
    public String startJob(int jobId, String cookie) {
        // 拿发请求的工具
        RestTemplate restTemplate = new RestTemplate();
        // 请求头：表单格式 + 带 cookie（门禁卡）
        HttpHeaders headers = new HttpHeaders();
        //在网页上 需要的参数是Form data 底层对应的 `Content-Type` 就是 `application/x-www-form-urlencoded`
        //所以要设置 headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set(HttpHeaders.COOKIE, cookie);
        // 拼参数：id（源码确认的参数名，不是 jobId）
        //`LinkedMultiValueMap` + `MediaType.APPLICATION_FORM_URLENCODED` 组合，
        // RestTemplate 会自动把 map 里面的键值，拼接成 `id=4` 放到 HTTP 请求的 Body 中。
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("id", String.valueOf(jobId));
        // 打包 + 发请求：POST /jobinfo/start
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(ADMIN_URL + "/jobinfo/start", request, String.class);
        // 返回响应内容
        return response.getBody();
    }

    // 停止任务（和启动一模一样，只是路径不同）
    public String stopJob(int jobId, String cookie) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set(HttpHeaders.COOKIE, cookie);
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("id", String.valueOf(jobId));
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        //url 拼接口地址
        ResponseEntity<String> response = restTemplate.postForEntity(ADMIN_URL + "/jobinfo/stop", request, String.class);
        return response.getBody();
    }

    // 执行一次（手动触发，POST /jobinfo/trigger）
    public String triggerJob(int jobId, String cookie) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set(HttpHeaders.COOKIE, cookie);
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("id", String.valueOf(jobId));
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(ADMIN_URL + "/jobinfo/trigger", request, String.class);
        return response.getBody();
    }
}
