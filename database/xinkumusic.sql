-- 创建数据库
CREATE DATABASE IF NOT EXISTS xinkumusic DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE xinkumusic;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '账号',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `phone` VARCHAR(20) COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `role` TINYINT(1) DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 音乐分类表
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `cover` VARCHAR(255) COMMENT '分类封面',
  `sort` INT(11) DEFAULT 0 COMMENT '排序',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='音乐分类表';

-- 音乐表
CREATE TABLE IF NOT EXISTS `music` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '音乐ID',
  `title` VARCHAR(100) NOT NULL COMMENT '歌名',
  `artist` VARCHAR(100) COMMENT '歌手',
  `album` VARCHAR(100) COMMENT '专辑',
  `music_url` VARCHAR(500) NOT NULL COMMENT '音乐文件URL',
  `cover` VARCHAR(255) COMMENT '封面图片URL',
  `lyrics` TEXT COMMENT '歌词',
  `category_id` BIGINT(20) COMMENT '分类ID',
  `duration` INT(11) DEFAULT 0 COMMENT '时长（秒）',
  `play_count` BIGINT(20) DEFAULT 0 COMMENT '播放量',
  `like_count` BIGINT(20) DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_title` (`title`),
  KEY `idx_artist` (`artist`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='音乐表';

-- 歌单表
CREATE TABLE IF NOT EXISTS `song_list` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '歌单ID',
  `title` VARCHAR(100) NOT NULL COMMENT '歌单名',
  `cover` VARCHAR(255) COMMENT '歌单封面',
  `description` TEXT COMMENT '描述',
  `user_id` BIGINT(20) NOT NULL COMMENT '创建人ID',
  `type` TINYINT(1) DEFAULT 0 COMMENT '类型：0-用户歌单，1-系统推荐歌单',
  `play_count` BIGINT(20) DEFAULT 0 COMMENT '播放量',
  `like_count` BIGINT(20) DEFAULT 0 COMMENT '点赞数',
  `collect_count` BIGINT(20) DEFAULT 0 COMMENT '收藏数',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-隐藏，1-公开',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌单表';

-- 歌单与音乐关联表
CREATE TABLE IF NOT EXISTS `song_list_music` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `song_list_id` BIGINT(20) NOT NULL COMMENT '歌单ID',
  `music_id` BIGINT(20) NOT NULL COMMENT '音乐ID',
  `sort` INT(11) DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_song_list_music` (`song_list_id`, `music_id`),
  KEY `idx_song_list_id` (`song_list_id`),
  KEY `idx_music_id` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='歌单与音乐关联表';

-- 评论表
CREATE TABLE IF NOT EXISTS `comment` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `target_type` TINYINT(1) NOT NULL COMMENT '目标类型：0-音乐，1-歌单',
  `target_id` BIGINT(20) NOT NULL COMMENT '目标ID',
  `parent_id` BIGINT(20) DEFAULT 0 COMMENT '父评论ID，0表示一级评论',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `like_count` BIGINT(20) DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_target` (`target_type`, `target_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- 用户点赞评论表（新增，用于记录用户对评论的点赞关系）
CREATE TABLE IF NOT EXISTS `user_like_comment` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `comment_id` BIGINT(20) NOT NULL COMMENT '评论ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_comment` (`user_id`, `comment_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_comment_id` (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户点赞评论表';

-- 用户收藏音乐表
CREATE TABLE IF NOT EXISTS `user_collect_music` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `music_id` BIGINT(20) NOT NULL COMMENT '音乐ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_music` (`user_id`, `music_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_music_id` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏音乐表';

-- 用户收藏歌单表
CREATE TABLE IF NOT EXISTS `user_collect_song_list` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `song_list_id` BIGINT(20) NOT NULL COMMENT '歌单ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_song_list` (`user_id`, `song_list_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_song_list_id` (`song_list_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏歌单表';

-- 播放历史表
CREATE TABLE IF NOT EXISTS `play_history` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '历史ID',
  `user_id` BIGINT(20) NOT NULL COMMENT '用户ID',
  `music_id` BIGINT(20) NOT NULL COMMENT '音乐ID',
  `play_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '播放时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_music_id` (`music_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='播放历史表';

-- 轮播图表
CREATE TABLE IF NOT EXISTS `banner` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` VARCHAR(100) COMMENT '标题',
  `image_url` VARCHAR(255) NOT NULL COMMENT '图片URL',
  `link_url` VARCHAR(255) COMMENT '跳转链接',
  `sort` INT(11) DEFAULT 0 COMMENT '排序',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 插入默认分类数据
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('流行', 1, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('摇滚', 2, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('古风', 3, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('电音', 4, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('民谣', 5, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('古典', 6, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('说唱', 7, 1);
INSERT INTO `category` (`name`, `sort`, `status`) VALUES ('轻音乐', 8, 1);

-- 插入默认管理员账号（密码：admin123，BCrypt加密）
-- 注意：这里使用的是BCrypt加密后的密码，请根据实际情况调整
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt7iAt6', '管理员', 1, 1);
