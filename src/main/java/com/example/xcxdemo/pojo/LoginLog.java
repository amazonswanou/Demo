package com.example.xcxdemo.pojo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LoginLog {
    private Long id;
    private Long userId;
    private String loginType;
    private String account;
    private String ipAddress;
    private String userAgent;
    private Integer status;
    private String message;
    private LocalDateTime createTime;
}
