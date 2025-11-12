package com.example.xcxdemo.dao;

import com.example.xcxdemo.pojo.SmsCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SmsCodeDao {

    /**
     * 插入短信验证码
     * @param smsCode 短信验证码信息
     * @return 影响行数
     */
    int insert(SmsCode smsCode);

    /**
     * 根据手机号查找最新的有效验证码
     * @param phone 手机号
     * @return 短信验证码信息
     */
    SmsCode findLatestByPhone(@Param("phone") String phone);

    /**
     * 根据手机号和验证码查找
     * @param phone 手机号
     * @param code 验证码
     * @return 短信验证码信息
     */
    SmsCode findByPhoneAndCode(@Param("phone") String phone, @Param("code") String code);

    /**
     * 标记验证码为已使用
     * @param id 验证码ID
     * @return 影响行数
     */
    int markAsUsed(@Param("id") Long id);

    /**
     * 删除过期的验证码
     * @return 影响行数
     */
    int deleteExpired();
}
