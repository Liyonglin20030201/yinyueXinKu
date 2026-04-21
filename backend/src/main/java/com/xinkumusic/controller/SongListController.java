package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.SongList;
import com.xinkumusic.service.SongListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/songList")
public class SongListController {

    @Autowired
    private SongListService songListService;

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

    @GetMapping("/recommend")
    public Result<List<SongList>> getRecommendSongLists(@RequestParam(defaultValue = "10") Integer limit) {
        List<SongList> list = songListService.getRecommendSongLists(limit);
        return Result.success(list);
    }

    @GetMapping("/user")
    public Result<List<SongList>> getUserSongLists(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<SongList> list = songListService.getUserSongLists(userId);
        return Result.success(list);
    }

    @GetMapping("/detail/{id}")
    public Result<SongList> getSongListDetail(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        SongList songList = songListService.getSongListDetail(id, userId);
        return Result.success(songList);
    }

    @PostMapping("/create")
    public Result<Boolean> createSongList(@RequestBody SongList songList, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        songList.setUserId(userId);
        boolean result = songListService.createSongList(songList);
        return Result.success("创建成功", result);
    }

    @PutMapping("/update")
    public Result<Boolean> updateSongList(@RequestBody SongList songList, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.updateSongList(songList);
        return Result.success("更新成功", result);
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.deleteSongList(id, userId);
        return Result.success("删除成功", result);
    }

    @PostMapping("/{songListId}/add/{musicId}")
    public Result<Boolean> addMusicToSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long songListId,
            @PathVariable @NotNull(message = "音乐ID不能为空") Long musicId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.addMusicToSongList(songListId, musicId, userId);
        return Result.success("添加成功", result);
    }

    @DeleteMapping("/{songListId}/remove/{musicId}")
    public Result<Boolean> removeMusicFromSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long songListId,
            @PathVariable @NotNull(message = "音乐ID不能为空") Long musicId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.removeMusicFromSongList(songListId, musicId, userId);
        return Result.success("移除成功", result);
    }

    @PostMapping("/collect/{id}")
    public Result<Boolean> collectSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.collectSongList(userId, id);
        return Result.success(result ? "收藏成功" : "已收藏", result);
    }

    @DeleteMapping("/collect/{id}")
    public Result<Boolean> uncollectSongList(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.uncollectSongList(userId, id);
        return Result.success("已取消收藏", result);
    }

    @GetMapping("/collect/check/{id}")
    public Result<Boolean> checkCollect(
            @PathVariable @NotNull(message = "歌单ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = songListService.isCollected(userId, id);
        return Result.success(result);
    }
}
