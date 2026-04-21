package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.SongListMusic;

import java.util.List;

public interface SongListMusicService extends IService<SongListMusic> {

    boolean isMusicInSongList(Long songListId, Long musicId);

    boolean removeFromSongList(Long songListId, Long musicId);

    int countBySongListId(Long songListId);

    List<Long> getMusicIdsBySongListId(Long songListId);
}
