package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.SongList;

import java.util.List;

public interface SongListService extends IService<SongList> {

    Page<SongList> getSongListPage(Integer pageNum, Integer pageSize, String keyword, Integer type, Long userId);

    List<SongList> getRecommendSongLists(Integer limit);

    List<SongList> getUserSongLists(Long userId);

    SongList getSongListDetail(Long id, Long userId);

    boolean createSongList(SongList songList);

    boolean updateSongList(SongList songList);

    boolean deleteSongList(Long id, Long userId);

    boolean addMusicToSongList(Long songListId, Long musicId, Long userId);

    boolean removeMusicFromSongList(Long songListId, Long musicId, Long userId);

    boolean collectSongList(Long userId, Long songListId);

    boolean uncollectSongList(Long userId, Long songListId);

    boolean isCollected(Long userId, Long songListId);
}
