package com.example.xcxdemo.pojo.DlQeq;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SmsCodeResponse {
    private Integer countdown = 60;
    private Boolean success;
    private String message;
}
