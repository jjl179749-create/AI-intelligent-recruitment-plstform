package org.example.recsystem.module.user.mapper;

import org.apache.ibatis.annotations.*;
import org.example.recsystem.module.user.entity.User;

import java.time.LocalDateTime;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {
    
    /**
     * 插入用户
     *
     * @param user 用户对象
     * @return 影响行数
     */
    int insert(User user);
    
    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户对象
     */
    @Select("SELECT * FROM user WHERE id = #{id} AND deleted = 0")
    User selectById(@Param("id") Long id);
    
    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象
     */
    @Select("SELECT * FROM user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);
    
    /**
     * 更新用户信息
     *
     * @param user 用户对象
     * @return 影响行数
     */
    int updateById(User user);
    
    /**
     * 更新登录失败次数
     *
     * @param userId 用户ID
     * @param count 失败次数
     * @return 影响行数
     */
    @Update("UPDATE user SET login_fail_count = #{count}, " +
            "locked_until = CASE WHEN #{count} >= 5 THEN DATE_ADD(NOW(), INTERVAL 30 MINUTE) ELSE locked_until END " +
            "WHERE id = #{userId}")
    int updateLoginFailCount(@Param("userId") Long userId, @Param("count") Integer count);
    
    /**
     * 更新最后登录信息
     *
     * @param userId 用户ID
     * @param loginTime 登录时间
     * @param loginIp 登录IP
     * @return 影响行数
     */
    @Update("UPDATE user SET last_login_time = #{loginTime}, last_login_ip = #{loginIp}, " +
            "login_fail_count = 0, locked_until = NULL WHERE id = #{userId}")
    int updateLastLoginInfo(@Param("userId") Long userId, 
                           @Param("loginTime") LocalDateTime loginTime,
                           @Param("loginIp") String loginIp);
    
    /**
     * 更新用户密码
     *
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 影响行数
     */
    @Update("UPDATE user SET password = #{newPassword}, updated_at = NOW() WHERE id = #{userId}")
    int updatePassword(@Param("userId") Long userId, @Param("newPassword") String newPassword);
    
    /**
     * 更新用户基本信息
     *
     * @param userId 用户ID
     * @param nickname 昵称
     * @param avatar 头像
     * @param email 邮箱
     * @param phone 手机号
     * @return 影响行数
     */
    @Update("UPDATE user SET " +
            "nickname = COALESCE(#{nickname}, nickname), " +
            "avatar = COALESCE(#{avatar}, avatar), " +
            "email = COALESCE(#{email}, email), " +
            "phone = COALESCE(#{phone}, phone), " +
            "updated_at = NOW() " +
            "WHERE id = #{userId}")
    int updateUserInfo(@Param("userId") Long userId,
                      @Param("nickname") String nickname,
                      @Param("avatar") String avatar,
                      @Param("email") String email,
                      @Param("phone") String phone);
}
