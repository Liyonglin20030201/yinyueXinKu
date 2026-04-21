package com.xinkumusic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.User;
import com.xinkumusic.mapper.UserMapper;
import com.xinkumusic.service.UserService;
import com.xinkumusic.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现类
 * 提供用户注册、登录、信息管理等核心功能的具体实现
 *
 * @author xinkumusic
 * @version 1.0.0
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(String username, String password, String phone) {
        if (StrUtil.isBlank(username) || StrUtil.isBlank(password)) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }

        if (checkUsernameExists(username)) {
            log.warn("注册失败，用户名已存在：{}", username);
            throw new BusinessException("用户名已存在");
        }
        
        if (StrUtil.isNotBlank(phone) && checkPhoneExists(phone)) {
            log.warn("注册失败，手机号已被注册：{}", phone);
            throw new BusinessException("手机号已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(username);
        user.setPhone(phone);
        user.setRole(Constants.ROLE_USER);
        user.setStatus(Constants.STATUS_ENABLED);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        save(user);
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setToken(token);
        user.setPassword(null);

        log.info("用户注册成功：username={}, userId={}", username, user.getId());
        return user;
    }

    @Override
    public User login(String account, String password) {
        if (StrUtil.isBlank(account) || StrUtil.isBlank(password)) {
            throw new IllegalArgumentException("账号和密码不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, account).or().eq(User::getPhone, account);
        User user = getOne(wrapper);

        if (user == null) {
            log.warn("登录失败，账号不存在：{}", account);
            throw new BusinessException(401, "用户名或密码错误");
        }

        if (user.getStatus() == Constants.STATUS_DISABLED) {
            log.warn("登录失败，账号已被禁用：{}", account);
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("登录失败，密码错误：{}", account);
            throw new BusinessException(401, "用户名或密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setToken(token);
        user.setPassword(null);

        log.info("用户登录成功：userId={}, username={}", user.getId(), user.getUsername());
        return user;
    }

    @Override
    public User loginByPhone(String phone, String code) {
        if (StrUtil.isBlank(phone)) {
            throw new IllegalArgumentException("手机号不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        User user = getOne(wrapper);

        if (user == null) {
            log.warn("手机号登录失败，手机号未注册：{}", phone);
            throw new BusinessException(401, "手机号未注册");
        }

        if (user.getStatus() == Constants.STATUS_DISABLED) {
            log.warn("手机号登录失败，账号已被禁用：{}", phone);
            throw new BusinessException(403, "账号已被禁用，请联系管理员");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        user.setToken(token);
        user.setPassword(null);

        log.info("用户手机号登录成功：userId={}, phone={}", user.getId(), phone);
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateInfo(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        User existUser = getById(user.getId());
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }

        if (StrUtil.isNotBlank(user.getNickname())) {
            existUser.setNickname(user.getNickname());
        }
        if (StrUtil.isNotBlank(user.getEmail())) {
            existUser.setEmail(user.getEmail());
        }
        if (StrUtil.isNotBlank(user.getPhone())) {
            if (!user.getPhone().equals(existUser.getPhone()) && checkPhoneExists(user.getPhone())) {
                throw new BusinessException("手机号已被使用");
            }
            existUser.setPhone(user.getPhone());
        }

        existUser.setUpdateTime(LocalDateTime.now());
        updateById(existUser);
        
        existUser.setPassword(null);
        log.info("用户信息更新成功：userId={}", user.getId());
        
        return existUser;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateAvatar(Long userId, String avatarUrl) {
        if (userId == null || StrUtil.isBlank(avatarUrl)) {
            throw new IllegalArgumentException("用户ID和头像URL不能为空");
        }

        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setAvatar(avatarUrl);
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);

        log.info("用户头像更新成功：userId={}", userId);
        return avatarUrl;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null || StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            throw new IllegalArgumentException("参数不能为空");
        }

        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            log.warn("密码修改失败，原密码错误：userId={}", userId);
            throw new BusinessException("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(user);
        log.info("用户密码修改成功：userId={}, 结果={}", userId, result);
        
        return result;
    }

    @Override
    public Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status) {
        if (pageNum == null || pageSize == null) {
            throw new IllegalArgumentException("页码和每页数量不能为空");
        }

        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(User::getUsername, keyword)
                   .or().like(User::getNickname, keyword)
                   .or().like(User::getPhone, keyword);
        }

        if (role != null) {
            wrapper.eq(User::getRole, role);
        }

        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = page(page, wrapper);
        
        result.getRecords().forEach(u -> u.setPassword(null));
        log.info("分页查询用户列表：pageNum={}, pageSize={}, keyword={}, 总数={}", 
                pageNum, pageSize, keyword, result.getTotal());
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean banUser(Long userId, Integer status) {
        if (userId == null || status == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(user);
        log.info("用户状态更新：userId={}, status={}, 结果={}", userId, status, result);
        
        return result;
    }

    @Override
    public User getCurrentUser(Long userId) {
        if (userId == null) {
            return null;
        }
        User user = getById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public boolean checkUsernameExists(String username) {
        if (StrUtil.isBlank(username)) {
            throw new IllegalArgumentException("用户名不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return count(wrapper) > 0;
    }

    @Override
    public boolean checkPhoneExists(String phone) {
        if (StrUtil.isBlank(phone)) {
            throw new IllegalArgumentException("手机号不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getPhone, phone);
        return count(wrapper) > 0;
    }
}
