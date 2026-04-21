package com.xinkumusic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Category;
import com.xinkumusic.mapper.CategoryMapper;
import com.xinkumusic.service.CategoryService;
import com.xinkumusic.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public List<Category> getAllCategories() {
        String cacheKey = Constants.REDIS_KEY_CATEGORY;
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return (List<Category>) cached;
        }

        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)
               .orderByAsc(Category::getSort)
               .orderByAsc(Category::getId);

        List<Category> list = list(wrapper);
        redisUtils.set(cacheKey, list, 3600);
        return list;
    }

    @Override
    public Page<Category> getCategoryPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Category> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Category::getName, keyword);
        }

        wrapper.orderByAsc(Category::getSort)
               .orderByDesc(Category::getCreateTime);

        return page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addCategory(Category category) {
        category.setStatus(1);
        category.setCreateTime(LocalDateTime.now());
        
        boolean result = save(category);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_CATEGORY);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(Category category) {
        boolean result = updateById(category);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_CATEGORY);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategory(Long id) {
        boolean result = removeById(id);
        
        if (result) {
            redisUtils.del(Constants.REDIS_KEY_CATEGORY);
        }
        
        return result;
    }
}
