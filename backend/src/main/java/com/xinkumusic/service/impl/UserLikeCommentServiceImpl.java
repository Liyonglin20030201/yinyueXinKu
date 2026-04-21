package com.xinkumusic.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.entity.UserLikeComment;
import com.xinkumusic.mapper.UserLikeCommentMapper;
import com.xinkumusic.service.UserLikeCommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户点赞评论服务实现类
 * 提供用户对评论点赞/取消点赞的具体实现
 *
 * @author xinkumusic
 * @version 1.0.0
 */
@Slf4j
@Service
public class UserLikeCommentServiceImpl extends ServiceImpl<UserLikeCommentMapper, UserLikeComment> implements UserLikeCommentService {

    @Override
    public boolean isLiked(Long userId, Long commentId) {
        if (userId == null || commentId == null) {
            log.warn("isLiked 参数为空：userId={}, commentId={}", userId, commentId);
            return false;
        }

        LambdaQueryWrapper<UserLikeComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLikeComment::getUserId, userId)
               .eq(UserLikeComment::getCommentId, commentId);

        return count(wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeComment(Long userId, Long commentId) {
        if (userId == null || commentId == null) {
            throw new BusinessException("用户ID或评论ID不能为空");
        }

        if (isLiked(userId, commentId)) {
            log.debug("用户{}已点赞评论{}，无需重复操作", userId, commentId);
            return false;
        }

        UserLikeComment like = new UserLikeComment();
        like.setUserId(userId);
        like.setCommentId(commentId);
        like.setCreateTime(LocalDateTime.now());

        boolean result = save(like);
        log.info("用户{}点赞评论{}，结果：{}", userId, commentId, result);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlikeComment(Long userId, Long commentId) {
        if (userId == null || commentId == null) {
            throw new BusinessException("用户ID或评论ID不能为空");
        }

        if (!isLiked(userId, commentId)) {
            log.debug("用户{}未点赞评论{}，无需取消操作", userId, commentId);
            return false;
        }

        LambdaQueryWrapper<UserLikeComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLikeComment::getUserId, userId)
               .eq(UserLikeComment::getCommentId, commentId);

        boolean result = remove(wrapper);
        log.info("用户{}取消点赞评论{}，结果：{}", userId, commentId, result);

        return result;
    }
}
