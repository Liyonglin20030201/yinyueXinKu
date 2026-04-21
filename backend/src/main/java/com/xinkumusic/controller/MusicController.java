package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.Music;
import com.xinkumusic.service.MusicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/music")
public class MusicController {

    @Autowired
    private MusicService musicService;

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

    @GetMapping("/search")
    public Result<List<Music>> searchMusic(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.searchMusic(keyword, limit);
        return Result.success(list);
    }

    @GetMapping("/detail/{id}")
    public Result<Music> getMusicDetail(
            @PathVariable @NotNull(message = "音乐ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Music music = musicService.getMusicDetail(id, userId);
        return Result.success(music);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<Music>> getMusicByCategory(
            @PathVariable @NotNull(message = "分类ID不能为空") Long categoryId,
            @RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getMusicByCategory(categoryId, limit);
        return Result.success(list);
    }

    @GetMapping("/rank/hot")
    public Result<List<Music>> getHotMusic(@RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getHotMusic(limit);
        return Result.success(list);
    }

    @GetMapping("/rank/new")
    public Result<List<Music>> getNewMusic(@RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getNewMusic(limit);
        return Result.success(list);
    }

    @GetMapping("/rank/surge")
    public Result<List<Music>> getSurgeMusic(@RequestParam(defaultValue = "20") Integer limit) {
        List<Music> list = musicService.getSurgeMusic(limit);
        return Result.success(list);
    }

    @PostMapping("/play/{id}")
    public Result<Boolean> incrementPlayCount(
            @PathVariable @NotNull(message = "音乐ID不能为空") Long id) {
        boolean result = musicService.incrementPlayCount(id);
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<Boolean> addMusic(@RequestBody Music music, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = musicService.addMusic(music);
        return Result.success("添加成功", result);
    }

    @PutMapping("/update")
    public Result<Boolean> updateMusic(@RequestBody Music music, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        boolean result = musicService.updateMusic(music);
        return Result.success("更新成功", result);
    }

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
