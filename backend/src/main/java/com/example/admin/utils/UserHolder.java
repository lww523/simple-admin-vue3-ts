package com.example.admin.utils;


// 当前登录用户持有者

public class UserHolder {
    //每个请求通过拦截器都会拿到对应的userId 不通过拦截器的请求不会用
    //每个线程各存一份 userId，线程之间互相看不见
    //类名是static 所以方法也要static
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    // 当前登录用户名（审计字段 create_by/update_by 用）
    private static final ThreadLocal<String> USER_NAME = new ThreadLocal<>();

    // 存：拦截器解析 token 成功后调用
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    // get：业务代码里拿当前登录用户
    public static Long getUserId() {
        return USER_ID.get();
    }

    // 存用户名
    public static void setUserName(String userName) {
        USER_NAME.set(userName);
    }

    // get 用户名
    public static String getUserName() {
        return USER_NAME.get();
    }

    // delete：请求结束调用，防止线程复用读到上一个用户
    public static void remove() {
        USER_ID.remove();
        USER_NAME.remove();
    }
}
