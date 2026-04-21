package com.xinkumusic.service;

import java.util.Map;

public interface StatisticsService {

    Map<String, Object> getDashboardStats();

    Map<String, Object> getPlayTrend(Integer days);

    Map<String, Object> getUserTrend(Integer days);

    Map<String, Object> getCategoryStats();
}
