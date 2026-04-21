package com.xinkumusic.config;

import com.xinkumusic.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> excludePaths = new ArrayList<>();
        
        excludePaths.add("/user/register");
        excludePaths.add("/user/login");
        excludePaths.add("/user/refresh-token");
        
        excludePaths.add("/music/list");
        excludePaths.add("/music/detail/**");
        excludePaths.add("/music/search");
        excludePaths.add("/music/category/**");
        excludePaths.add("/music/rank/**");
        
        excludePaths.add("/songList/list");
        excludePaths.add("/songList/detail/**");
        excludePaths.add("/songList/recommend");
        
        excludePaths.add("/category/list");
        
        excludePaths.add("/comment/list/**");
        
        excludePaths.add("/banner/list");
        
        excludePaths.add("/file/download/**");
        excludePaths.add("/static/**");
        
        excludePaths.add("/admin/login");
        
        excludePaths.add("/error");

        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePaths);
    }
}
