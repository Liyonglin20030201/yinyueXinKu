package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.User;

public interface UserService extends IService<User> {

    User register(String username, String password, String phone);

    User login(String account, String password);

    User loginByPhone(String phone, String code);

    User updateInfo(User user);

    String updateAvatar(Long userId, String avatarUrl);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    Page<User> getUserPage(Integer pageNum, Integer pageSize, String keyword, Integer role, Integer status);

    boolean banUser(Long userId, Integer status);

    User getCurrentUser(Long userId);

    boolean checkUsernameExists(String username);

    boolean checkPhoneExists(String phone);
}
