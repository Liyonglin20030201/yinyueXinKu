package com.xinkumusic.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinkumusic.common.BusinessException;
import com.xinkumusic.common.Constants;
import com.xinkumusic.entity.Comment;
import com.xinkumusic.entity.User;
import com.xinkumusic.mapper.CommentMapper;
import com.xinkumusic.service.CommentService;
import com.xinkumusic.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private UserService userService;

    @Override
    public Page<Comment> getCommentPage(Integer targetType, Long targetId, Integer pageNum, Integer pageSize, Long userId) {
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
        
        return result;
    }

    @Override
    public Page<Comment> getAdminCommentPage(Integer pageNum, Integer pageSize, String keyword, Integer targetType) {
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
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addComment(Comment comment) {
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
        
        return save(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteComment(Long id, Long userId, Integer role) {
        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        if (!Constants.ROLE_ADMIN.equals(role) && !comment.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除该评论");
        }

        comment.setStatus(Constants.STATUS_DISABLED);
        return updateById(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean likeComment(Long id, Long userId) {
        if (isLiked(id, userId)) {
            return false;
        }
        
        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        
        comment.setLikeCount(comment.getLikeCount() + 1);
        return updateById(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlikeComment(Long id, Long userId) {
        if (!isLiked(id, userId)) {
            return false;
        }
        
        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        
        if (comment.getLikeCount() > 0) {
            comment.setLikeCount(comment.getLikeCount() - 1);
            return updateById(comment);
        }
        
        return false;
    }

    @Override
    public boolean isLiked(Long id, Long userId) {
        return false;
    }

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
