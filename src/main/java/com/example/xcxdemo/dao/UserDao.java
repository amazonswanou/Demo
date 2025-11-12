package com.example.xcxdemo.dao;

import com.example.xcxdemo.pojo.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserDao {

    /**
     * 根据账号查找用户（支持用户名或邮箱）
     * @param account 用户名或邮箱
     * @return 用户信息
     */
    User findByAccount(@Param("account") String account);

    /**
     * 根据手机号查找用户
     * @param phone 手机号
     * @return 用户信息
     */
    User findByPhone(@Param("phone") String phone);

    /**
     * 根据用户ID查找用户
     * @param id 用户ID
     * @return 用户信息
     */
    User findById(@Param("id") Long id);

    /**
     * 插入新用户
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(User user);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int update(User user);

    /**
     * 根据手机号更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int updateByPhone(User user);
}
