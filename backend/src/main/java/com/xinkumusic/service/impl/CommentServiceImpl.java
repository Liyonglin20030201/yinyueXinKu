package com.xinkumusic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Comment;
import com.xinkumusic.entity.User;
import com.xinkumusic.mapper.CommentMapper;
import com.xinkumusic.service.CommentService;
import com.xinkumusic.service.UserLikeCommentService;
import com.xinkumusic.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 评论服务实现类
 * 提供评论的增删改查、点赞等核心功能的具体实现
 *
 * @author xinkumusic
 * @version 1.0.0
 */
@Slf4j
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserLikeCommentService userLikeCommentService;

    @Override
    public Page<Comment> getCommentPage(Integer targetType, Long targetId, Integer pageNum, Integer pageSize, Long userId) {
        if (targetType == null || targetId == null || pageNum == null || pageSize == null) {
            log.error("getCommentPage 参数非法：targetType={}, targetId={}, pageNum={}, pageSize={}", 
                    targetType, targetId, pageNum, pageSize);
            throw new IllegalArgumentException("参数不能为空");
        }

        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Comment::getTargetType, targetType)
               .eq(Comment::getTargetId, targetId)
               .eq(Comment::getParentId, 0L)
               .eq(Comment::getStatus, Constants.STATUS_ENABLED)
               .orderByDesc(Comment::getCreateTime);

        Page<Comment> result = page(page, wrapper);
        
        result.getRecords().forEach(comment -> {
            fillUserInfo(comment);
            if (userId != null) {
                comment.setIsLiked(isLiked(comment.getId(), userId));
            }
        });
        
        log.info("查询评论列表：targetType={}, targetId={}, 总数={}", targetType, targetId, result.getTotal());
        return result;
    }

    @Override
    public Page<Comment> getAdminCommentPage(Integer pageNum, Integer pageSize, String keyword, Integer targetType) {
        if (pageNum == null || pageSize == null) {
            log.error("getAdminCommentPage 参数非法：pageNum={}, pageSize={}", pageNum, pageSize);
            throw new IllegalArgumentException("页码和每页数量不能为空");
        }

        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Comment::getContent, keyword);
        }

        if (targetType != null) {
            wrapper.eq(Comment::getTargetType, targetType);
        }

        wrapper.orderByDesc(Comment::getCreateTime);
        Page<Comment> result = page(page, wrapper);
        
        result.getRecords().forEach(this::fillUserInfo);
        log.info("后台查询评论列表：keyword={}, targetType={}, 总数={}", keyword, targetType, result.getTotal());
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addComment(Comment comment) {
        if (comment == null) {
            throw new IllegalArgumentException("评论对象不能为空");
        }
        if (comment.getUserId() == null || comment.getTargetType() == null || comment.getTargetId() == null) {
            throw new IllegalArgumentException("缺少必要的评论参数");
        }
        if (StrUtil.isBlank(comment.getContent())) {
            throw new BusinessException("评论内容不能为空");
        }
        if (comment.getContent().length() > 500) {
            throw new BusinessException("评论内容不能超过500字");
        }
        
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        
        comment.setLikeCount(0L);
        comment.setStatus(Constants.STATUS_ENABLED);
        comment.setCreateTime(LocalDateTime.now());
        
        boolean result = save(comment);
        log.info("用户{}添加评论：targetType={}, targetId={}, 结果={}", 
                comment.getUserId(), comment.getTargetType(), comment.getTargetId(), result);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long id, Long userId, Integer role) {
        if (id == null || userId == null || role == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        if (!Constants.ROLE_ADMIN.equals(role) && !comment.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除该评论");
        }

        comment.setStatus(Constants.STATUS_DISABLED);
        boolean result = updateById(comment);
        log.info("删除评论：id={}, 操作人={}, 结果={}", id, userId, result);
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeComment(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("评论ID或用户ID不能为空");
        }

        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        if (userLikeCommentService.isLiked(userId, id)) {
            log.debug("用户{}已点赞评论{}，无需重复操作", userId, id);
            return false;
        }

        boolean result = userLikeCommentService.likeComment(userId, id);
        if (result) {
            LambdaUpdateWrapper<Comment> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Comment::getId, id)
                   .setSql("like_count = like_count + 1");
            update(wrapper);
        }

        log.info("用户{}点赞评论{}，结果={}", userId, id, result);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlikeComment(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new IllegalArgumentException("评论ID或用户ID不能为空");
        }

        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        if (!userLikeCommentService.isLiked(userId, id)) {
            log.debug("用户{}未点赞评论{}，无需取消操作", userId, id);
            return false;
        }

        boolean result = userLikeCommentService.unlikeComment(userId, id);
        if (result) {
            LambdaUpdateWrapper<Comment> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Comment::getId, id)
                   .setSql("like_count = GREATEST(0, like_count - 1)");
            update(wrapper);
        }

        log.info("用户{}取消点赞评论{}，结果={}", userId, id, result);
        return result;
    }

    @Override
    public boolean isLiked(Long id, Long userId) {
        if (id == null || userId == null) {
            log.warn("isLiked 参数为空：id={}, userId={}", id, userId);
            return false;
        }
        return userLikeCommentService.isLiked(userId, id);
    }

    /**
     * 填充评论的用户信息（用户名和头像）
     *
     * @param comment 评论对象
     */
    private void fillUserInfo(Comment comment) {
        if (comment.getUserId() != null) {
            User user = userService.getById(comment.getUserId());
            if (user != null) {
                comment.setUserName(user.getNickname() != null ? user.getNickname() : user.getUsername());
                comment.setUserAvatar(user.getAvatar());
            }
        }
    }
}
