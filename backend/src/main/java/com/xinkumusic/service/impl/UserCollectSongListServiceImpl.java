package com.xinkumusic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.entity.UserCollectSongList;
import com.xinkumusic.mapper.UserCollectSongListMapper;
import com.xinkumusic.service.UserCollectSongListService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserCollectSongListServiceImpl extends ServiceImpl<UserCollectSongListMapper, UserCollectSongList> implements UserCollectSongListService {

    @Override
    public boolean isCollected(Long userId, Long songListId) {
        LambdaQueryWrapper<UserCollectSongList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectSongList::getUserId, userId)
               .eq(UserCollectSongList::getSongListId, songListId);
        return count(wrapper) > 0;
    }

    @Override
    public boolean removeByUserIdAndSongListId(Long userId, Long songListId) {
        LambdaQueryWrapper<UserCollectSongList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectSongList::getUserId, userId)
               .eq(UserCollectSongList::getSongListId, songListId);
        return remove(wrapper);
    }
}
