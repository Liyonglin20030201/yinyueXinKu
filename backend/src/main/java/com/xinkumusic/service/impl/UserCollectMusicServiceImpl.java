package com.xinkumusic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.entity.Music;
import com.xinkumusic.entity.UserCollectMusic;
import com.xinkumusic.mapper.UserCollectMusicMapper;
import com.xinkumusic.service.MusicService;
import com.xinkumusic.service.UserCollectMusicService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class UserCollectMusicServiceImpl extends ServiceImpl<UserCollectMusicMapper, UserCollectMusic> implements UserCollectMusicService {

    @Autowired
    private MusicService musicService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean collectMusic(Long userId, Long musicId) {
        if (isCollected(userId, musicId)) {
            return false;
        }

        Music music = musicService.getById(musicId);
        if (music == null) {
            return false;
        }

        UserCollectMusic collect = new UserCollectMusic();
        collect.setUserId(userId);
        collect.setMusicId(musicId);
        collect.setCreateTime(LocalDateTime.now());

        boolean result = save(collect);
        if (result) {
            musicService.incrementLikeCount(musicId);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean uncollectMusic(Long userId, Long musicId) {
        if (!isCollected(userId, musicId)) {
            return false;
        }

        LambdaQueryWrapper<UserCollectMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectMusic::getUserId, userId)
               .eq(UserCollectMusic::getMusicId, musicId);
        boolean result = remove(wrapper);

        if (result) {
            musicService.decrementLikeCount(musicId);
        }

        return result;
    }

    @Override
    public boolean isCollected(Long userId, Long musicId) {
        LambdaQueryWrapper<UserCollectMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectMusic::getUserId, userId)
               .eq(UserCollectMusic::getMusicId, musicId);
        return count(wrapper) > 0;
    }

    @Override
    public Page<Music> getCollectedMusicPage(Long userId, Integer pageNum, Integer pageSize) {
        Page<UserCollectMusic> collectPage = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserCollectMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectMusic::getUserId, userId)
               .orderByDesc(UserCollectMusic::getCreateTime);

        Page<UserCollectMusic> result = page(collectPage, wrapper);
        
        Page<Music> musicPage = new Page<>();
        musicPage.setCurrent(result.getCurrent());
        musicPage.setSize(result.getSize());
        musicPage.setTotal(result.getTotal());
        musicPage.setPages(result.getPages());

        List<Long> musicIds = result.getRecords().stream()
                .map(UserCollectMusic::getMusicId)
                .collect(Collectors.toList());

        if (!musicIds.isEmpty()) {
            List<Music> musicList = musicService.listByIds(musicIds);
            musicPage.setRecords(musicList);
        }

        return musicPage;
    }

    @Override
    public List<Music> getCollectedMusicList(Long userId, Integer limit) {
        LambdaQueryWrapper<UserCollectMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCollectMusic::getUserId, userId)
               .orderByDesc(UserCollectMusic::getCreateTime);
        
        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        List<UserCollectMusic> collectList = list(wrapper);
        List<Long> musicIds = collectList.stream()
                .map(UserCollectMusic::getMusicId)
                .collect(Collectors.toList());

        if (musicIds.isEmpty()) {
            return List.of();
        }

        return musicService.listByIds(musicIds);
    }
}
