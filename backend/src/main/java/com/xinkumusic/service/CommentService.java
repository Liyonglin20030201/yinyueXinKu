package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.Comment;

public interface CommentService extends IService<Comment> {

    Page<Comment> getCommentPage(Integer targetType, Long targetId, Integer pageNum, Integer pageSize, Long userId);

    Page<Comment> getAdminCommentPage(Integer pageNum, Integer pageSize, String keyword, Integer targetType);

    boolean addComment(Comment comment);

    boolean deleteComment(Long id, Long userId, Integer role);

    boolean likeComment(Long id, Long userId);

    boolean unlikeComment(Long id, Long userId);

    boolean isLiked(Long id, Long userId);
}
