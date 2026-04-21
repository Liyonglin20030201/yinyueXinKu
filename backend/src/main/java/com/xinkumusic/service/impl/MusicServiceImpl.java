package com.xinkumusic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Category;
import com.xinkumusic.entity.Music;
import com.xinkumusic.entity.UserCollectMusic;
import com.xinkumusic.mapper.MusicMapper;
import com.xinkumusic.service.CategoryService;
import com.xinkumusic.service.MusicService;
import com.xinkumusic.service.UserCollectMusicService;
import com.xinkumusic.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserCollectMusicService userCollectMusicService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Page<Music> getMusicPage(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status) {
        Page<Music> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Music::getTitle, keyword)
                   .or().like(Music::getArtist, keyword)
                   .or().like(Music::getAlbum, keyword);
        }

        if (categoryId != null) {
            wrapper.eq(Music::getCategoryId, categoryId);
        }

        if (status != null) {
            wrapper.eq(Music::getStatus, status);
        }

        wrapper.orderByDesc(Music::getCreateTime);
        Page<Music> result = page(page, wrapper);
        
        result.getRecords().forEach(this::fillCategoryName);
        return result;
    }

    @Override
    public List<Music> searchMusic(String keyword, Integer limit) {
        if (StrUtil.isBlank(keyword)) {
            return getHotMusic(limit);
        }

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Music::getTitle, keyword)
               .or().like(Music::getArtist, keyword)
               .or().like(Music::getAlbum, keyword)
               .eq(Music::getStatus, 1)
               .orderByDesc(Music::getPlayCount);

        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        List<Music> list = list(wrapper);
        list.forEach(this::fillCategoryName);
        return list;
    }

    @Override
    public List<Music> getMusicByCategory(Long categoryId, Integer limit) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getCategoryId, categoryId)
               .eq(Music::getStatus, 1)
               .orderByDesc(Music::getPlayCount);

        if (limit != null && limit > 0) {
            wrapper.last("LIMIT " + limit);
        }

        List<Music> list = list(wrapper);
        list.forEach(this::fillCategoryName);
        return list;
    }

    @Override
    public List<Music> getHotMusic(Integer limit) {
        String cacheKey = Constants.REDIS_KEY_HOT_MUSIC;
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return (List<Music>) cached;
        }

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1)
               .orderByDesc(Music::getPlayCount)
               .last("LIMIT " + (limit != null && limit > 0 ? limit : 20));

        List<Music> list = list(wrapper);
        list.forEach(this::fillCategoryName);
        
        redisUtils.set(cacheKey, list, 3600);
        return list;
    }

    @Override
    public List<Music> getNewMusic(Integer limit) {
        String cacheKey = Constants.REDIS_KEY_NEW_MUSIC;
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return (List<Music>) cached;
        }

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1)
               .orderByDesc(Music::getCreateTime)
               .last("LIMIT " + (limit != null && limit > 0 ? limit : 20));

        List<Music> list = list(wrapper);
        list.forEach(this::fillCategoryName);
        
        redisUtils.set(cacheKey, list, 3600);
        return list;
    }

    @Override
    public List<Music> getSurgeMusic(Integer limit) {
        String cacheKey = Constants.REDIS_KEY_SURGE_MUSIC;
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return (List<Music>) cached;
        }

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Music::getStatus, 1)
               .orderByDesc(Music::getPlayCount)
               .orderByDesc(Music::getCreateTime)
               .last("LIMIT " + (limit != null && limit > 0 ? limit : 20));

        List<Music> list = list(wrapper);
        list.forEach(this::fillCategoryName);
        
        redisUtils.set(cacheKey, list, 1800);
        return list;
    }

    @Override
    public Music getMusicDetail(Long id, Long userId) {
        Music music = getById(id);
        if (music == null) {
            throw new BusinessException("音乐不存在");
        }

        fillCategoryName(music);

        if (userId != null) {
            boolean isCollected = userCollectMusicService.isCollected(userId, id);
            music.setIsCollected(isCollected);
        }

        return music;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean incrementPlayCount(Long id) {
        LambdaUpdateWrapper<Music> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Music::getId, id)
               .setSql("play_count = play_count + 1");
        
        boolean result = update(wrapper);
        
        redisUtils.del(Constants.REDIS_KEY_HOT_MUSIC);
        redisUtils.del(Constants.REDIS_KEY_SURGE_MUSIC);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean incrementLikeCount(Long id) {
        LambdaUpdateWrapper<Music> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Music::getId, id)
               .setSql("like_count = like_count + 1");
        return update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decrementLikeCount(Long id) {
        LambdaUpdateWrapper<Music> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Music::getId, id)
               .setSql("like_count = GREATEST(0, like_count - 1)");
        return update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addMusic(Music music) {
        music.setPlayCount(0L);
        music.setLikeCount(0L);
        music.setStatus(1);
        music.setCreateTime(LocalDateTime.now());
        music.setUpdateTime(LocalDateTime.now());
        
        boolean result = save(music);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_NEW_MUSIC);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMusic(Music music) {
        Music existMusic = getById(music.getId());
        if (existMusic == null) {
            throw new BusinessException("音乐不存在");
        }

        music.setUpdateTime(LocalDateTime.now());
        boolean result = updateById(music);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_HOT_MUSIC);
            redisUtils.del(Constants.REDIS_KEY_NEW_MUSIC);
            redisUtils.del(Constants.REDIS_KEY_SURGE_MUSIC);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMusic(Long id) {
        boolean result = removeById(id);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_HOT_MUSIC);
            redisUtils.del(Constants.REDIS_KEY_NEW_MUSIC);
            redisUtils.del(Constants.REDIS_KEY_SURGE_MUSIC);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteMusic(List<Long> ids) {
        boolean result = removeByIds(ids);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_HOT_MUSIC);
            redisUtils.del(Constants.REDIS_KEY_NEW_MUSIC);
            redisUtils.del(Constants.REDIS_KEY_SURGE_MUSIC);
        }
        
        return result;
    }

    private void fillCategoryName(Music music) {
        if (music.getCategoryId() != null) {
            Category category = categoryService.getById(music.getCategoryId());
            if (category != null) {
                music.setCategoryName(category.getName());
            }
        }
    }
}
