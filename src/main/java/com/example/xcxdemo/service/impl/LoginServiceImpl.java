package com.example.xcxdemo.service.impl;

import com.example.xcxdemo.service.LoginService;
import com.example.xcxdemo.pojo.DlQeq.PasswordLoginRequest;
import com.example.xcxdemo.pojo.DlQeq.SmsLoginRequest;
import com.example.xcxdemo.pojo.DlQeq.SendSmsCodeRequest;
import com.example.xcxdemo.pojo.DlQeq.LoginResponse;
import com.example.xcxdemo.pojo.DlQeq.SmsCodeResponse;
import com.example.xcxdemo.pojo.DlQeq.UserInfo;
import com.example.xcxdemo.pojo.User;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String SMS_CODE_PREFIX = "SMS_CODE:";
    private static final String SMS_LIMIT_PREFIX = "SMS_LIMIT:";
    private static final int CODE_EXPIRE_TIME = 300; // 5分钟
    private static final int CODE_COUNTDOWN = 60; // 60秒倒计时

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginResponse passwordLogin(PasswordLoginRequest request) {
        // 实现账号密码登录逻辑
        try {
            // 这里应该调用 UserService 来验证用户
            // User user = userService.findByAccount(request.getAccount());
            // if (user == null) {
            //     throw new RuntimeException("用户不存在");
            // }
            // if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            //     throw new RuntimeException("密码错误");
            // }

            // 模拟用户信息
            User user = new User();
            user.setId(1L);
            user.setUsername("testuser");
            user.setEmail("test@example.com");
            user.setPhone("13800138000");

            // 构建用户信息
            UserInfo userInfo = UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .avatar(user.getAvatar())
                    .build();

            // 生成并返回登录响应
            return LoginResponse.builder()
                    .accessToken("generated_access_token")
                    .refreshToken("generated_refresh_token")
                    .userInfo(userInfo)
                    .expiresIn(3600L)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }

    @Override
    public LoginResponse smsLogin(SmsLoginRequest request) {
        // 实现短信验证码登录逻辑
        try {
            // 验证短信验证码
            if (!validateSmsCode(request.getPhone(), request.getCode())) {
                throw new RuntimeException("验证码错误或已过期");
            }

            // 这里应该调用 UserService 来获取或创建用户
            // User user = userService.findByPhone(request.getPhone());
            // if (user == null) {
            //     user = userService.createUserByPhone(request.getPhone());
            // }

            // 模拟用户信息
            User user = new User();
            user.setId(1L);
            user.setUsername("smsuser");
            user.setEmail(null);
            user.setPhone(request.getPhone());

            // 构建用户信息
            UserInfo userInfo = UserInfo.builder()
                    .id(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .avatar(user.getAvatar())
                    .build();

            // 清除已使用的验证码
            redisTemplate.delete(SMS_CODE_PREFIX + request.getPhone());

            // 生成并返回登录响应
            return LoginResponse.builder()
                    .accessToken("generated_access_token")
                    .refreshToken("generated_refresh_token")
                    .userInfo(userInfo)
                    .expiresIn(3600L)
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("短信登录失败: " + e.getMessage());
        }
    }

    @Override
    public SmsCodeResponse sendSmsCode(SendSmsCodeRequest request) {
        String phone = request.getPhone();

        // 检查发送频率限制
        String limitKey = SMS_LIMIT_PREFIX + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(limitKey))) {
            Long expire = redisTemplate.getExpire(limitKey, TimeUnit.SECONDS);
            return SmsCodeResponse.builder()
                    .countdown(expire.intValue())
                    .success(false)
                    .message("操作过于频繁，请" + expire + "秒后再试")
                    .build();
        }

        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));

        // TODO: 实际发送短信验证码
        // smsService.sendSmsCode(phone, code);
        System.out.println("发送短信验证码: " + phone + " -> " + code); // 仅作演示

        // 存储验证码到Redis，设置5分钟过期
        String codeKey = SMS_CODE_PREFIX + phone;
        redisTemplate.opsForValue().set(codeKey, code, CODE_EXPIRE_TIME, TimeUnit.SECONDS);

        // 设置发送频率限制（60秒内不能重复发送）
        redisTemplate.opsForValue().set(limitKey, "1", CODE_COUNTDOWN, TimeUnit.SECONDS);

        return SmsCodeResponse.builder()
                .countdown(CODE_COUNTDOWN)
                .success(true)
                .message("验证码发送成功")
                .build();
    }

    @Override
    public boolean validateSmsCode(String phone, String code) {
        String key = SMS_CODE_PREFIX + phone;
        String storedCode = (String) redisTemplate.opsForValue().get(key);
        return storedCode != null && storedCode.equals(code);
    }
}
