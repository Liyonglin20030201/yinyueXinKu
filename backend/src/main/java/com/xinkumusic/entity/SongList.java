package com.xinkumusic.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("song_list")
public class SongList implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String cover;

    private String description;

    private Long userId;

    private Integer type;

    private Long playCount;

    private Long likeCount;

    private Long collectCount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String creatorName;

    @TableField(exist = false)
    private String creatorAvatar;

    @TableField(exist = false)
    private List<Music> musicList;

    @TableField(exist = false)
    private Integer musicCount;

    @TableField(exist = false)
    private Boolean isCollected;
}
