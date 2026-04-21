package com.xinkumusic.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户点赞评论关联实体
 * 用于记录用户对评论的点赞关系
 *
 * @author xinkumusic
 * @version 1.0.0
 */
@Data
@TableName("user_like_comment")
public class UserLikeComment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long commentId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
