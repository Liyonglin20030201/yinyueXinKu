package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.Music;
import com.xinkumusic.service.MusicService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@Api(tags = "音乐模块")
@RestController
@RequestMapping("/music")
public class MusicController {

    @Autowired
    private MusicService musicService;

    @ApiOperation("获取音乐列表")
    @GetMapping("/list")
    public Result<Page<Music>> getMusicList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        Page<Music> page = musicService.getMusicPage(pageNum, pageSize, keyword, categoryId, status);
        return Result.success(page);
    }

    @ApiOperation("搜索音乐")
    @GetMapping("/search")
    public Result<List<Music>> searchMusic(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.searchMusic(keyword, limit);
        return Result.success(list);
    }

    @ApiOperation("获取音乐详情")
    @GetMapping("/detail/{id}")
    public Result<Music> getMusicDetail(
            @PathVariable @NotNull(message = "音乐ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Music music = musicService.getMusicDetail(id, userId);
        return Result.success(music);
    }

    @ApiOperation("根据分类获取音乐")
    @GetMapping("/category/{categoryId}")
    public Result<List<Music>> getMusicByCategory(
            @PathVariable @NotNull(message = "分类ID不能为空") Long categoryId,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getMusicByCategory(categoryId, limit);
        return Result.success(list);
    }

    @ApiOperation("获取热门音乐榜")
    @GetMapping("/rank/hot")
    public Result<List<Music>> getHotMusic(@RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getHotMusic(limit);
        return Result.success(list);
    }

    @ApiOperation("获取新歌榜")
    @GetMapping("/rank/new")
    public Result<List<Music>> getNewMusic(@RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getNewMusic(limit);
        return Result.success(list);
    }

    @ApiOperation("获取飙升榜")
    @GetMapping("/rank/surge")
    public Result<List<Music>> getSurgeMusic(@RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getSurgeMusic(limit);
        return Result.success(list);
    }

    @ApiOperation("增加播放量")
    @PostMapping("/play/{id}")
    public Result<Boolean> incrementPlayCount(
            @PathVariable @NotNull(message = "音乐ID不能为空") Long id) {
        boolean result = musicService.incrementPlayCount(id);
        return Result.success(result);
    }

    @ApiOperation("管理员添加音乐")
    @PostMapping("/add")
    public Result<Boolean> addMusic(@RequestBody Music music, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = musicService.addMusic(music);
        return Result.success("添加成功", result);
    }

    @ApiOperation("管理员更新音乐")
    @PutMapping("/update")
    public Result<Boolean> updateMusic(@RequestBody Music music, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = musicService.updateMusic(music);
        return Result.success("更新成功", result);
    }

    @ApiOperation("管理员删除音乐")
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteMusic(
            @PathVariable @NotNull(message = "音乐ID不能为空") Long id,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = musicService.deleteMusic(id);
        return Result.success("删除成功", result);
    }

    @ApiOperation("管理员批量删除音乐")
    @DeleteMapping("/delete/batch")
    public Result<Boolean> batchDeleteMusic(
            @RequestBody List<Long> ids,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = musicService.batchDeleteMusic(ids);
        return Result.success("批量删除成功", result);
    }
}
