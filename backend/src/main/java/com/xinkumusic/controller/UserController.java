package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.User;
import com.xinkumusic.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Api(tags = "用户模块")
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<User> register(
            @RequestParam @NotBlank(message = "用户名不能为空") String username,
            @RequestParam @NotBlank(message = "密码不能为空") String password,
            @RequestParam(required = false) String phone) {
        User user = userService.register(username, password, phone);
        return Result.success("注册成功", user);
    }

    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<User> login(
            @RequestParam @NotBlank(message = "账号不能为空") String account,
            @RequestParam @NotBlank(message = "密码不能为空") String password) {
        User user = userService.login(account, password);
        return Result.success("登录成功", user);
    }

    @ApiOperation("手机号登录")
    @PostMapping("/login/phone")
    public Result<User> loginByPhone(
            @RequestParam @NotBlank(message = "手机号不能为空") String phone,
            @RequestParam(required = false) String code) {
        User user = userService.loginByPhone(phone, code);
        return Result.success("登录成功", user);
    }

    @ApiOperation("获取当前用户信息")
    @GetMapping("/info")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getCurrentUser(userId);
        return Result.success(user);
    }

    @ApiOperation("更新用户信息")
    @PutMapping("/info")
    public Result<User> updateInfo(@RequestBody User user, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        user.setId(userId);
        User updatedUser = userService.updateInfo(user);
        return Result.success("更新成功", updatedUser);
    }

    @ApiOperation("修改密码")
    @PutMapping("/password")
    public Result<Boolean> updatePassword(
            @RequestParam @NotBlank(message = "原密码不能为空") String oldPassword,
            @RequestParam @NotBlank(message = "新密码不能为空") String newPassword,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = userService.updatePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功", result);
    }

    @ApiOperation("检查用户名是否存在")
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam @NotBlank(message = "用户名不能为空") String username) {
        boolean exists = userService.checkUsernameExists(username);
        return Result.success(exists);
    }

    @ApiOperation("检查手机号是否存在")
    @GetMapping("/check-phone")
    public Result<Boolean> checkPhone(@RequestParam @NotBlank(message = "手机号不能为空") String phone) {
        boolean exists = userService.checkPhoneExists(phone);
        return Result.success(exists);
    }

    @ApiOperation("管理员获取用户列表")
    @GetMapping("/list")
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer role,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Page<User> page = userService.getUserPage(pageNum, pageSize, keyword, role, status);
        return Result.success(page);
    }

    @ApiOperation("管理员禁用/启用用户")
    @PutMapping("/ban/{userId}")
    public Result<Boolean> banUser(
            @PathVariable @NotNull(message = "用户ID不能为空") Long userId,
            @RequestParam @NotNull(message = "状态不能为空") Integer status,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = userService.banUser(userId, status);
        return Result.success(status == 1 ? "用户已启用" : "用户已禁用", result);
    }
}
