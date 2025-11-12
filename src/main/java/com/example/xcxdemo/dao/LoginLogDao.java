package com.example.xcxdemo.dao;

import com.example.xcxdemo.pojo.LoginLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LoginLogDao {

    /**
     * 插入登录日志
     * @param loginLog 登录日志信息
     * @return 影响行数
     */
    int insert(LoginLog loginLog);

    /**
     * 根据用户ID查找登录日志
     * @param userId 用户ID
     * @param limit 限制条数
     * @return 登录日志列表
     */
    List<LoginLog> findByUserId(@Param("userId") Long userId, @Param("limit") int limit);

    /**
     * 根据账号查找登录日志
     * @param account 账号
     * @param limit 限制条数
     * @return 登录日志列表
     */
    List<LoginLog> findByAccount(@Param("account") String account, @Param("limit") int limit);
}
