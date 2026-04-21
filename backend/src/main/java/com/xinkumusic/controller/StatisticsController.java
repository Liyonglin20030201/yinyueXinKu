package com.xinkumusic.controller;

import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats(HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Map<String, Object> stats = statisticsService.getDashboardStats();
        return Result.success(stats);
    }

    @GetMapping("/play-trend")
    public Result<Map<String, Object>> getPlayTrend(
            @RequestParam(defaultValue = "7") Integer days,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Map<String, Object> trend = statisticsService.getPlayTrend(days);
        return Result.success(trend);
    }

    @GetMapping("/user-trend")
    public Result<Map<String, Object>> getUserTrend(
            @RequestParam(defaultValue = "7") Integer days,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Map<String, Object> trend = statisticsService.getUserTrend(days);
        return Result.success(trend);
    }

    @GetMapping("/category")
    public Result<Map<String, Object>> getCategoryStats(HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Map<String, Object> stats = statisticsService.getCategoryStats();
        return Result.success(stats);
    }
}
