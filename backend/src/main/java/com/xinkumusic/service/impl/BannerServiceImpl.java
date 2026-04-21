package com.xinkumusic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Banner;
import com.xinkumusic.mapper.BannerMapper;
import com.xinkumusic.service.BannerService;
import com.xinkumusic.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public List<Banner> getActiveBanners() {
        String cacheKey = Constants.REDIS_KEY_BANNER;
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return (List<Banner>) cached;
        }

        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, 1)
               .orderByAsc(Banner::getSort)
               .orderByDesc(Banner::getCreateTime);

        List<Banner> list = list(wrapper);
        redisUtils.set(cacheKey, list, 3600);
        return list;
    }

    @Override
    public Page<Banner> getBannerPage(Integer pageNum, Integer pageSize) {
        Page<Banner> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Banner::getSort)
               .orderByDesc(Banner::getCreateTime);
        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addBanner(Banner banner) {
        banner.setStatus(1);
        banner.setCreateTime(LocalDateTime.now());
        
        boolean result = save(banner);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_BANNER);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateBanner(Banner banner) {
        boolean result = updateById(banner);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_BANNER);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteBanner(Long id) {
        boolean result = removeById(id);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_BANNER);
        }
        
        return result;
    }
}
