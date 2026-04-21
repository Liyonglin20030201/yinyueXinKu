package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.UserCollectSongList;

public interface UserCollectSongListService extends IService<UserCollectSongList> {

    boolean isCollected(Long userId, Long songListId);

    boolean removeByUserIdAndSongListId(Long userId, Long songListId);
}
