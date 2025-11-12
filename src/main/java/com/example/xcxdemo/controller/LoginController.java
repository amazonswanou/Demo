package com.example.xcxdemo.controller;

import com.example.xcxdemo.service.LoginService;
import com.example.xcxdemo.pojo.DlQeq.PasswordLoginRequest;
import com.example.xcxdemo.pojo.DlQeq.SmsLoginRequest;
import com.example.xcxdemo.pojo.DlQeq.SendSmsCodeRequest;
import com.example.xcxdemo.pojo.DlQeq.LoginResponse;
import com.example.xcxdemo.pojo.DlQeq.SmsCodeResponse;
import com.example.xcxdemo.pojo.DlQeq.ErrorResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    @Autowired
    private LoginService loginService;

    /**
     * 账号密码登录接口
     * @param request 登录请求参数
     * @return 登录响应结果
     */
    @PostMapping("/login/password")
    public ResponseEntity<LoginResponse> passwordLogin(
            @Valid @RequestBody PasswordLoginRequest request) {
        try {
            LoginResponse response = loginService.passwordLogin(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }

    /**
     * 短信验证码登录接口
     * @param request 短信登录请求参数
     * @return 登录响应结果
     */
    @PostMapping("/login/sms")
    public ResponseEntity<LoginResponse> smsLogin(
            @Valid @RequestBody SmsLoginRequest request) {
        try {
            LoginResponse response = loginService.smsLogin(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("短信登录失败: " + e.getMessage());
        }
    }

    /**
     * 发送短信验证码接口
     * @param request 发送验证码请求参数
     * @return 验证码发送结果
     */
    @PostMapping("/sms/code")
    public ResponseEntity<SmsCodeResponse> sendSmsCode(
            @Valid @RequestBody SendSmsCodeRequest request) {
        try {
            SmsCodeResponse response = loginService.sendSmsCode(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("发送验证码失败: " + e.getMessage());
        }
    }

    /**
     * 全局异常处理
     * @param e 异常对象
     * @return 错误响应
     */
    @org.springframework.web.bind.annotation.ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .code("LOGIN_ERROR")
                .message(e.getMessage())
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.badRequest().body(errorResponse);

    }
}
