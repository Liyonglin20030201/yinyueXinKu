package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.Banner;
import com.xinkumusic.service.BannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@Api(tags = "轮播图模块")
@RestController
@RequestMapping("/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @ApiOperation("获取首页轮播图")
    @GetMapping("/list")
    public Result<List<Banner>> getActiveBanners() {
        List<Banner> list = bannerService.getActiveBanners();
        return Result.success(list);
    }

    @ApiOperation("管理员获取轮播图分页列表")
    @GetMapping("/page")
    public Result<Page<Banner>> getBannerPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Page<Banner> page = bannerService.getBannerPage(pageNum, pageSize);
        return Result.success(page);
    }

    @ApiOperation("管理员添加轮播图")
    @PostMapping("/add")
    public Result<Boolean> addBanner(@RequestBody Banner banner, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = bannerService.addBanner(banner);
        return Result.success("添加成功", result);
    }

    @ApiOperation("管理员更新轮播图")
    @PutMapping("/update")
    public Result<Boolean> updateBanner(@RequestBody Banner banner, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = bannerService.updateBanner(banner);
        return Result.success("更新成功", result);
    }

    @ApiOperation("管理员删除轮播图")
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteBanner(
            @PathVariable @NotNull(message = "轮播图ID不能为空") Long id,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = bannerService.deleteBanner(id);
        return Result.success("删除成功", result);
    }
}
