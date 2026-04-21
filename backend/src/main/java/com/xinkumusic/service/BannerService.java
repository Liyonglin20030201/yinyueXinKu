package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.Banner;

import java.util.List;

public interface BannerService extends IService<Banner> {

    List<Banner> getActiveBanners();

    Page<Banner> getBannerPage(Integer pageNum, Integer pageSize);

    boolean addBanner(Banner banner);

    boolean updateBanner(Banner banner);

    boolean deleteBanner(Long id);
}
