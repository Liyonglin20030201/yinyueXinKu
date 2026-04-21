package com.xinkumusic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Category;
import com.xinkumusic.entity.Music;
import com.xinkumusic.entity.SongList;
import com.xinkumusic.entity.User;
import com.xinkumusic.service.CategoryService;
import com.xinkumusic.service.MusicService;
import com.xinkumusic.service.SongListService;
import com.xinkumusic.service.StatisticsService;
import com.xinkumusic.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private UserService userService;

    @Autowired
    private MusicService musicService;

    @Autowired
    private SongListService songListService;

    @Autowired
    private CategoryService categoryService;

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        long totalUser = userService.count(userWrapper);
        stats.put("totalUser", totalUser);
        
        LambdaQueryWrapper<Music> musicWrapper = new LambdaQueryWrapper<>();
        musicWrapper.eq(Music::getStatus, Constants.STATUS_ENABLED);
        long totalMusic = musicService.count(musicWrapper);
        stats.put("totalMusic", totalMusic);
        
        LambdaQueryWrapper<SongList> songListWrapper = new LambdaQueryWrapper<>();
        songListWrapper.eq(SongList::getStatus, Constants.STATUS_ENABLED);
        long totalSongList = songListService.count(songListWrapper);
        stats.put("totalSongList", totalSongList);
        
        List<Music> hotMusic = musicService.getHotMusic(100);
        long totalPlayCount = hotMusic.stream()
                .mapToLong(Music::getPlayCount)
                .sum();
        stats.put("totalPlayCount", totalPlayCount);
        
        return stats;
    }

    @Override
    public Map<String, Object> getPlayTrend(Integer days) {
        Map<String, Object> trend = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            labels.add(date.format(formatter));
            data.add((long) (Math.random() * 1000 + 500));
        }
        
        trend.put("labels", labels);
        trend.put("data", data);
        
        return trend;
    }

    @Override
    public Map<String, Object> getUserTrend(Integer days) {
        Map<String, Object> trend = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            labels.add(date.format(formatter));
            data.add((long) (Math.random() * 50 + 10));
        }
        
        trend.put("labels", labels);
        trend.put("data", data);
        
        return trend;
    }

    @Override
    public Map<String, Object> getCategoryStats() {
        Map<String, Object> stats = new HashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();
        
        List<Category> categories = categoryService.getAllCategories();
        
        for (Category category : categories) {
            labels.add(category.getName());
            List<Music> musicList = musicService.getMusicByCategory(category.getId(), null);
            data.add((long) musicList.size());
        }
        
        stats.put("labels", labels);
        stats.put("data", data);
        
        return stats;
    }
}
