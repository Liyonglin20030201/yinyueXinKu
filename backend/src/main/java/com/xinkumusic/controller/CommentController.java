package com.xinkumusic.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinkumusic.common.Constants;
import com.xinkumusic.common.Result;
import com.xinkumusic.entity.Comment;
import com.xinkumusic.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.List;

@Api(tags = "评论模块")
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @ApiOperation("获取评论列表")
    @GetMapping("/list/{targetType}/{targetId}")
    public Result<Page<Comment>> getCommentList(
            @PathVariable @NotNull(message = "目标类型不能为空") Integer targetType,
            @PathVariable @NotNull(message = "目标ID不能为空") Long targetId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Page<Comment> page = commentService.getCommentPage(targetType, targetId, pageNum, pageSize, userId);
        return Result.success(page);
    }

    @ApiOperation("发表评论")
    @PostMapping("/add")
    public Result<Boolean> addComment(@RequestBody Comment comment, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        comment.setUserId(userId);
        boolean result = commentService.addComment(comment);
        return Result.success("评论成功", result);
    }

    @ApiOperation("删除评论")
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteComment(
            @PathVariable @NotNull(message = "评论ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        boolean result = commentService.deleteComment(id, userId, role);
        return Result.success("删除成功", result);
    }

    @ApiOperation("点赞评论")
    @PostMapping("/like/{id}")
    public Result<Boolean> likeComment(
            @PathVariable @NotNull(message = "评论ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = commentService.likeComment(id, userId);
        return Result.success(result ? "点赞成功" : "已点赞", result);
    }

    @ApiOperation("取消点赞评论")
    @DeleteMapping("/like/{id}")
    public Result<Boolean> unlikeComment(
            @PathVariable @NotNull(message = "评论ID不能为空") Long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        boolean result = commentService.unlikeComment(id, userId);
        return Result.success("已取消点赞", result);
    }

    @ApiOperation("管理员获取评论列表")
    @GetMapping("/admin/list")
    public Result<Page<Comment>> getAdminCommentList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer targetType,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("role");
        if (!Constants.ROLE_ADMIN.equals(userRole)) {
            return Result.error(403, "权限不足");
        }
        Page<Comment> page = commentService.getAdminCommentPage(pageNum, pageSize, keyword, targetType);
        return Result.success(page);
    }
}
