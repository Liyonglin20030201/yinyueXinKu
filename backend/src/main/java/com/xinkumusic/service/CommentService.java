package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.Comment;

/**
 * 评论服务接口
 * 提供评论的增删改查、点赞等核心功能
 *
 * @author xinkumusic
 * @version 1.0.0
 */
public interface CommentService extends IService<Comment> {

    /**
     * 分页查询评论列表（前台使用）
     *
     * @param targetType 目标类型：0-音乐，1-歌单
     * @param targetId   目标ID（音乐ID或歌单ID）
     * @param pageNum    页码，从1开始
     * @param pageSize   每页数量
     * @param userId     当前登录用户ID（用于判断是否已点赞），可为null
     * @return 分页评论列表，包含用户信息和点赞状态
     * @throws IllegalArgumentException 如果 targetType、targetId、pageNum 或 pageSize 为 null
     */
    Page<Comment> getCommentPage(Integer targetType, Long targetId, Integer pageNum, Integer pageSize, Long userId);

    /**
     * 分页查询评论列表（后台管理使用）
     * 支持关键词搜索和类型筛选
     *
     * @param pageNum    页码，从1开始
     * @param pageSize   每页数量
     * @param keyword    搜索关键词（匹配评论内容），可为null
     * @param targetType 目标类型筛选：0-音乐，1-歌单，可为null
     * @return 分页评论列表，包含用户信息
     * @throws IllegalArgumentException 如果 pageNum 或 pageSize 为 null
     */
    Page<Comment> getAdminCommentPage(Integer pageNum, Integer pageSize, String keyword, Integer targetType);

    /**
     * 添加评论
     *
     * @param comment 评论对象，必须包含 userId、targetType、targetId、content
     * @return true-添加成功
     * @throws BusinessException 如果评论内容为空或超过500字
     * @throws IllegalArgumentException 如果 comment 为 null 或缺少必要字段
     */
    boolean addComment(Comment comment);

    /**
     * 删除评论
     * 采用逻辑删除方式，将评论状态设为禁用
     *
     * @param id     评论ID
     * @param userId 当前操作人ID
     * @param role   当前操作人角色：0-普通用户，1-管理员
     * @return true-删除成功
     * @throws BusinessException    如果评论不存在或无权限删除
     * @throws IllegalArgumentException 如果 id、userId 或 role 为 null
     */
    boolean deleteComment(Long id, Long userId, Integer role);

    /**
     * 点赞评论
     * 如果已点赞则不重复操作
     *
     * @param id     评论ID
     * @param userId 用户ID
     * @return true-点赞成功，false-已点赞无需操作
     * @throws BusinessException    如果评论不存在
     * @throws IllegalArgumentException 如果 id 或 userId 为 null
     */
    boolean likeComment(Long id, Long userId);

    /**
     * 取消点赞评论
     * 如果未点赞则不操作
     *
     * @param id     评论ID
     * @param userId 用户ID
     * @return true-取消点赞成功，false-未点赞无需操作
     * @throws BusinessException    如果评论不存在
     * @throws IllegalArgumentException 如果 id 或 userId 为 null
     */
    boolean unlikeComment(Long id, Long userId);

    /**
     * 检查用户是否已点赞某条评论
     *
     * @param id     评论ID
     * @param userId 用户ID
     * @return true-已点赞，false-未点赞或参数为空
     */
    boolean isLiked(Long id, Long userId);
}
