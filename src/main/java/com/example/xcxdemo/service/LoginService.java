package com.example.xcxdemo.service;

import com.example.xcxdemo.pojo.DlQeq.PasswordLoginRequest;
import com.example.xcxdemo.pojo.DlQeq.SmsLoginRequest;
import com.example.xcxdemo.pojo.DlQeq.SendSmsCodeRequest;
import com.example.xcxdemo.pojo.DlQeq.LoginResponse;
import com.example.xcxdemo.pojo.DlQeq.SmsCodeResponse;

public interface LoginService {

    /**
     * 账号密码登录
     * @param request 登录请求参数
     * @return 登录响应结果
     */
    LoginResponse passwordLogin(PasswordLoginRequest request);

    /**
     * 短信验证码登录
     * @param request 短信登录请求参数
     * @return 登录响应结果
     */
    LoginResponse smsLogin(SmsLoginRequest request);

    /**
     * 发送短信验证码
     * @param request 发送验证码请求参数
     * @return 验证码发送结果
     */
    SmsCodeResponse sendSmsCode(SendSmsCodeRequest request);

    /**
     * 验证短信验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 验证结果
     */
    boolean validateSmsCode(String phone, String code);
}
