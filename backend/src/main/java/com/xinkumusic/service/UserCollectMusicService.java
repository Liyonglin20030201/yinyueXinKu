package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.Music;
import com.xinkumusic.entity.UserCollectMusic;

import java.util.List;

public interface UserCollectMusicService extends IService<UserCollectMusic> {

    boolean collectMusic(Long userId, Long musicId);

    boolean uncollectMusic(Long userId, Long musicId);

    boolean isCollected(Long userId, Long musicId);

    Page<Music> getCollectedMusicPage(Long userId, Integer pageNum, Integer pageSize);

    List<Music> getCollectedMusicList(Long userId, Integer limit);
}
