package com.xinkumusic.interceptor;

import cn.hutool.core.util.StrUtil;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.common.Constants;
import com.xinkumusic.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String token = request.getHeader(jwtUtils.getHeader());
        
        if (StrUtil.isBlank(token)) {
            throw new BusinessException(401, "请先登录");
        }

        if (token.startsWith(jwtUtils.getPrefix())) {
            token = token.substring(jwtUtils.getPrefix().length());
        }

        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(401, "Token已过期或无效，请重新登录");
        }

        Long userId = jwtUtils.getUserId(token);
        String username = jwtUtils.getUsername(token);
        Integer role = jwtUtils.getRole(token);

        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("role", role);

        return true;
    }
}
