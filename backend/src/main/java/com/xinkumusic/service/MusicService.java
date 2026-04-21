package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.Music;

import java.util.List;

public interface MusicService extends IService<Music> {

    Page<Music> getMusicPage(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status);

    List<Music> searchMusic(String keyword, Integer limit);

    List<Music> getMusicByCategory(Long categoryId, Integer limit);

    List<Music> getHotMusic(Integer limit);

    List<Music> getNewMusic(Integer limit);

    List<Music> getSurgeMusic(Integer limit);

    Music getMusicDetail(Long id, Long userId);

    boolean incrementPlayCount(Long id);

    boolean incrementLikeCount(Long id);

    boolean decrementLikeCount(Long id);

    boolean addMusic(Music music);

    boolean updateMusic(Music music);

    boolean deleteMusic(Long id);

    boolean batchDeleteMusic(List<Long> ids);
}
