package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.User;

/**
 * 用户服务接口
 * 提供用户注册、登录、信息管理等核心功能
 *
 * @author xinkumusic
 * @version 1.0.0
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * 注册成功后自动生成 JWT Token
     *
     * @param username 用户名，不能为空，唯一
     * @param password 密码，不能为空
     * @param phone    手机号，可为null，唯一（如果提供）
     * @return 注册成功的用户对象，包含 Token，密码已清空
     * @throws BusinessException    如果用户名已存在、手机号已被注册
     * @throws IllegalArgumentException 如果 username 或 password 为空
     */
    User register(String username, String password, String phone);

    /**
     * 用户登录（用户名/手机号 + 密码）
     *
     * @param account  账号，支持用户名或手机号
     * @param password 密码
     * @return 登录成功的用户对象，包含 Token，密码已清空
     * @throws BusinessException    如果账号不存在、密码错误、账号已被禁用
     * @throws IllegalArgumentException 如果 account 或 password 为空
     */
    User login(String account, String password);

    /**
     * 用户登录（手机号 + 验证码）
     * 注意：此方法暂未实现验证码验证逻辑
     *
     * @param phone 手机号
     * @param code  验证码（暂未验证）
     * @return 登录成功的用户对象，包含 Token，密码已清空
     * @throws BusinessException    如果手机号未注册、账号已被禁用
     * @throws IllegalArgumentException 如果 phone 为空
     */
    User loginByPhone(String phone, String code);

    /**
     * 更新用户基本信息
     * 支持更新昵称、邮箱、手机号
     *
     * @param user 包含更新信息的用户对象，必须包含 userId
     * @return 更新后的用户对象，密码已清空
     * @throws BusinessException    如果用户不存在、手机号已被使用
     * @throws IllegalArgumentException 如果 user 或 userId 为空
     */
    User updateInfo(User user);

    /**
     * 更新用户头像
     *
     * @param userId    用户ID
     * @param avatarUrl 头像URL
     * @return 更新后的头像URL
     * @throws BusinessException    如果用户不存在
     * @throws IllegalArgumentException 如果 userId 或 avatarUrl 为空
     */
    String updateAvatar(Long userId, String avatarUrl);

    /**
     * 修改用户密码
     * 需要验证原密码
     *
     * @param userId      用户ID
     * @param oldPassword 原密码
     * @param newPassword 新密码
     * @return true-修改成功
     * @throws BusinessException    如果用户不存在、原密码错误
     * @throws IllegalArgumentException 如果任一参数为空
     */
    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 分页查询用户列表（后台管理使用）
     * 支持关键词搜索、角色筛选、状态筛选
     *
     * @param pageNum  页码，从1开始
     * @param pageSize 每页数量
     * @param keyword  搜索关键词（匹配用户名、昵称、手机号），可为null
     * @param role     角色筛选：0-普通用户，1-管理员，可为null
     * @param status   状态筛选：0-禁用，1-启用，可为null
     * @return 分页用户列表，所有用户的密码已清空
     * @throws IllegalArgumentException 如果 pageNum 或 pageSize 为空
     */
    Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status);

    /**
     * 禁用/启用用户
     *
     * @param userId 用户ID
     * @param status 目标状态：0-禁用，1-启用
     * @return true-操作成功
     * @throws BusinessException    如果用户不存在
     * @throws IllegalArgumentException 如果 userId 或 status 为空
     */
    boolean banUser(Long userId, Integer status);

    /**
     * 获取当前登录用户信息
     *
     * @param userId 用户ID
     * @return 用户对象，密码已清空；如果用户不存在返回null
     */
    User getCurrentUser(Long userId);

    /**
     * 检查用户名是否已存在
     *
     * @param username 用户名
     * @return true-已存在，false-不存在
     * @throws IllegalArgumentException 如果 username 为空
     */
    boolean checkUsernameExists(String username);

    /**
     * 检查手机号是否已被注册
     *
     * @param phone 手机号
     * @return true-已注册，false-未注册
     * @throws IllegalArgumentException 如果 phone 为空
     */
    boolean checkPhoneExists(String phone);
}
