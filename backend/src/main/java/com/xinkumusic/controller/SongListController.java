package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.SongList;
import com.xinkumusic.service.SongListService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@Api(tags = "歌单模块")
@RestController
@RequestMapping("/songList")
public class SongListController {

    @Autowired
    private SongListService songListService;

    @ApiOperation("获取歌单列表")
    @GetMapping("/list")
    public Result<Page<SongList>> getSongListPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Long userId) {
        Page<SongList> page = songListService.getSongListPage(pageNum, pageSize, keyword, type, userId);
        return Result.success(page);
    }

    @ApiOperation("获取推荐歌单")
    @GetMapping("/recommend")
    public Result<List<SongList>> getRecommendSongLists(@RequestParam(defaultValue = "10") Integer limit) {
        List<SongList> list = songListService.getRecommendSongLists(limit);
        return Result.success(list);
    }

    @ApiOperation("获取用户歌单")
    @GetMapping("/user")
    public Result<List<SongList>> getUserSongLists(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<SongList> list = songListService.getUserSongLists(userId);
        return Result.success(list);
    }

    @ApiOperation("获取歌单详情")
    @GetMapping("/detail/{id}")
    public Result<SongList> getSongListDetail(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SongList songList = songListService.getSongListDetail(id, userId);
        return Result.success(songList);
    }

    @ApiOperation("创建歌单")
    @PostMapping("/create")
    public Result<Boolean> createSongList(@RequestBody SongList songList, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        songList.setUserId(userId);
        boolean result = songListService.createSongList(songList);
        return Result.success("创建成功", result);
    }

    @ApiOperation("更新歌单")
    @PutMapping("/update")
    public Result<Boolean> updateSongList(@RequestBody SongList songList, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.updateSongList(songList);
        return Result.success("更新成功", result);
    }

    @ApiOperation("删除歌单")
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        boolean result = songListService.deleteSongList(id, userId);
        return Result.success("删除成功", result);
    }

    @ApiOperation("添加音乐到歌单")
    @PostMapping("/{songListId}/add/{musicId}")
    public Result<Boolean> addMusicToSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long songListId,
            @PathVariable @NotNull(message = "音乐ID不能为空") Long musicId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.addMusicToSongList(songListId, musicId, userId);
        return Result.success("添加成功", result);
    }

    @ApiOperation("从歌单移除音乐")
    @DeleteMapping("/{songListId}/remove/{musicId}")
    public Result<Boolean> removeMusicFromSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long songListId,
            @PathVariable @NotNull(message = "音乐ID不能为空") Long musicId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.removeMusicFromSongList(songListId, musicId, userId);
        return Result.success("移除成功", result);
    }

    @ApiOperation("收藏歌单")
    @PostMapping("/collect/{id}")
    public Result<Boolean> collectSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.collectSongList(userId, id);
        return Result.success(result ? "收藏成功" : "已收藏", result);
    }

    @ApiOperation("取消收藏歌单")
    @DeleteMapping("/collect/{id}")
    public Result<Boolean> uncollectSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.uncollectSongList(userId, id);
        return Result.success("已取消收藏", result);
    }

    @ApiOperation("检查是否已收藏歌单")
    @GetMapping("/collect/check/{id}")
    public Result<Boolean> checkCollect(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.isCollected(userId, id);
        return Result.success(result);
    }
}
