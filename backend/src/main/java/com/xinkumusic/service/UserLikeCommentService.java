package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.UserLikeComment;

/**
 * 用户点赞评论服务接口
 * 提供用户对评论点赞/取消点赞的相关操作
 *
 * @author xinkumusic
 * @version 1.0.0
 */
public interface UserLikeCommentService extends IService<UserLikeComment> {

    /**
     * 检查用户是否已点赞某条评论
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return true-已点赞，false-未点赞
     * @throws IllegalArgumentException 如果 userId 或 commentId 为 null
     */
    boolean isLiked(Long userId, Long commentId);

    /**
     * 用户点赞评论
     * 如果已点赞，则不重复操作
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return true-点赞成功，false-已点赞无需操作
     * @throws IllegalArgumentException 如果 userId 或 commentId 为 null
     */
    boolean likeComment(Long userId, Long commentId);

    /**
     * 用户取消点赞评论
     * 如果未点赞，则不操作
     *
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return true-取消点赞成功，false-未点赞无需操作
     * @throws IllegalArgumentException 如果 userId 或 commentId 为 null
     */
    boolean unlikeComment(Long userId, Long commentId);
}
