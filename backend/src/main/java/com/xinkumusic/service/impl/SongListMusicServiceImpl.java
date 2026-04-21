package com.xinkumusic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.entity.SongListMusic;
import com.xinkumusic.mapper.SongListMusicMapper;
import com.xinkumusic.service.SongListMusicService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SongListMusicServiceImpl extends ServiceImpl<SongListMusicMapper, SongListMusic> implements SongListMusicService {

    @Override
    public boolean isMusicInSongList(Long songListId, Long musicId) {
        LambdaQueryWrapper<SongListMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongListMusic::getSongListId, songListId)
               .eq(SongListMusic::getMusicId, musicId);
        return count(wrapper) > 0;
    }

    @Override
    public boolean removeFromSongList(Long songListId, Long musicId) {
        LambdaQueryWrapper<SongListMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongListMusic::getSongListId, songListId)
               .eq(SongListMusic::getMusicId, musicId);
        return remove(wrapper);
    }

    @Override
    public int countBySongListId(Long songListId) {
        LambdaQueryWrapper<SongListMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongListMusic::getSongListId, songListId);
        return (int) count(wrapper);
    }

    @Override
    public List<Long> getMusicIdsBySongListId(Long songListId) {
        LambdaQueryWrapper<SongListMusic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongListMusic::getSongListId, songListId)
               .orderByAsc(SongListMusic::getSort)
               .orderByAsc(SongListMusic::getId);
        List<SongListMusic> list = list(wrapper);
        return list.stream().map(SongListMusic::getMusicId).collect(Collectors.toList());
    }
}
