package com.xinkumusic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Music;
import com.xinkumusic.entity.SongList;
import com.xinkumusic.entity.SongListMusic;
import com.xinkumusic.entity.User;
import com.xinkumusic.entity.UserCollectSongList;
import com.xinkumusic.mapper.SongListMapper;
import com.xinkumusic.service.MusicService;
import com.xinkumusic.service.SongListService;
import com.xinkumusic.service.SongListMusicService;
import com.xinkumusic.service.UserCollectSongListService;
import com.xinkumusic.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class SongListServiceImpl extends ServiceImpl<SongListMapper, SongList> implements SongListService {

    @Autowired
    private UserService userService;

    @Autowired
    private MusicService musicService;

    @Autowired
    private SongListMusicService songListMusicService;

    @Autowired
    private UserCollectSongListService userCollectSongListService;

    @Override
    public Page<SongList> getSongListPage(Integer pageNum, Integer pageSize, String keyword, Integer type, Long userId) {
        Page<SongList> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SongList> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(SongList::getTitle, keyword)
                   .or().like(SongList::getDescription, keyword);
        }

        if (type != null) {
            wrapper.eq(SongList::getType, type);
        }

        if (userId != null) {
            wrapper.eq(SongList::getUserId, userId);
        }

        wrapper.eq(SongList::getStatus, Constants.STATUS_ENABLED)
               .orderByDesc(SongList::getCreateTime);

        Page<SongList> result = page(page, wrapper);
        result.getRecords().forEach(this::fillCreatorInfo);
        return result;
    }

    @Override
    public List<SongList> getRecommendSongLists(Integer limit) {
        LambdaQueryWrapper<SongList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongList::getType, Constants.SONG_LIST_TYPE_SYSTEM)
               .eq(SongList::getStatus, Constants.STATUS_ENABLED)
               .orderByDesc(SongList::getPlayCount)
               .last("LIMIT " + (limit != null && limit > 0 ? limit : 10));

        List<SongList> list = list(wrapper);
        list.forEach(this::fillCreatorInfo);
        return list;
    }

    @Override
    public List<SongList> getUserSongLists(Long userId) {
        LambdaQueryWrapper<SongList> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SongList::getUserId, userId)
               .eq(SongList::getStatus, Constants.STATUS_ENABLED)
               .orderByDesc(SongList::getCreateTime);

        List<SongList> list = list(wrapper);
        list.forEach(this::fillCreatorInfo);
        return list;
    }

    @Override
    public SongList getSongListDetail(Long id, Long userId) {
        SongList songList = getById(id);
        if (songList == null) {
            throw new BusinessException("歌单不存在");
        }

        fillCreatorInfo(songList);
        fillMusicCount(songList);

        if (userId != null) {
            songList.setIsCollected(isCollected(userId, id));
        }

        return songList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createSongList(SongList songList) {
        if (StrUtil.isBlank(songList.getTitle())) {
            throw new BusinessException("歌单名称不能为空");
        }
        if (songList.getTitle().length() > 100) {
            throw new BusinessException("歌单名称不能超过100字");
        }

        songList.setPlayCount(0L);
        songList.setLikeCount(0L);
        songList.setCollectCount(0L);
        songList.setStatus(Constants.STATUS_ENABLED);
        songList.setType(Constants.SONG_LIST_TYPE_USER);
        songList.setCreateTime(LocalDateTime.now());
        songList.setUpdateTime(LocalDateTime.now());

        return save(songList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSongList(SongList songList) {
        SongList existSongList = getById(songList.getId());
        if (existSongList == null) {
            throw new BusinessException("歌单不存在");
        }

        songList.setUpdateTime(LocalDateTime.now());
        return updateById(songList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSongList(Long id, Long userId) {
        SongList songList = getById(id);
        if (songList == null) {
            throw new BusinessException("歌单不存在");
        }

        if (!songList.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除该歌单");
        }

        songList.setStatus(Constants.STATUS_DISABLED);
        songList.setUpdateTime(LocalDateTime.now());
        return updateById(songList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addMusicToSongList(Long songListId, Long musicId, Long userId) {
        SongList songList = getById(songListId);
        if (songList == null) {
            throw new BusinessException("歌单不存在");
        }

        if (!songList.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作该歌单");
        }

        Music music = musicService.getById(musicId);
        if (music == null) {
            throw new BusinessException("音乐不存在");
        }

        if (songListMusicService.isMusicInSongList(songListId, musicId)) {
            throw new BusinessException("该音乐已在歌单中");
        }

        SongListMusic songListMusic = new SongListMusic();
        songListMusic.setSongListId(songListId);
        songListMusic.setMusicId(musicId);
        songListMusic.setSort(0);
        songListMusic.setCreateTime(LocalDateTime.now());

        return songListMusicService.save(songListMusic);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeMusicFromSongList(Long songListId, Long musicId, Long userId) {
        SongList songList = getById(songListId);
        if (songList == null) {
            throw new BusinessException("歌单不存在");
        }

        if (!songList.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作该歌单");
        }

        return songListMusicService.removeFromSongList(songListId, musicId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean collectSongList(Long userId, Long songListId) {
        if (isCollected(userId, songListId)) {
            return false;
        }

        SongList songList = getById(songListId);
        if (songList == null) {
            throw new BusinessException("歌单不存在");
        }

        UserCollectSongList collect = new UserCollectSongList();
        collect.setUserId(userId);
        collect.setSongListId(songListId);
        collect.setCreateTime(LocalDateTime.now());

        boolean result = userCollectSongListService.save(collect);
        if (result) {
            LambdaUpdateWrapper<SongList> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(SongList::getId, songListId)
                   .setSql("collect_count = collect_count + 1");
            update(wrapper);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean uncollectSongList(Long userId, Long songListId) {
        if (!isCollected(userId, songListId)) {
            return false;
        }

        boolean result = userCollectSongListService.removeByUserIdAndSongListId(userId, songListId);
        if (result) {
            LambdaUpdateWrapper<SongList> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(SongList::getId, songListId)
                   .setSql("collect_count = GREATEST(0, collect_count - 1)");
            update(wrapper);
        }

        return result;
    }

    @Override
    public boolean isCollected(Long userId, Long songListId) {
        return userCollectSongListService.isCollected(userId, songListId);
    }

    private void fillCreatorInfo(SongList songList) {
        if (songList.getUserId() != null) {
            User user = userService.getById(songList.getUserId());
            if (user != null) {
                songList.setCreatorName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                songList.setCreatorAvatar(user.getAvatar());
            }
        }
    }

    private void fillMusicCount(SongList songList) {
        int count = songListMusicService.countBySongListId(songList.getId());
        songList.setMusicCount(count);
    }
}
