package com.xinkumusic.common;

public class Constants {

    // 用户角色
    public static final Integer ROLE_USER = 0;
    public static final Integer ROLE_ADMIN = 1;

    // 用户状态
    public static final Integer STATUS_DISABLED = 0;
    public static final Integer STATUS_ENABLED = 1;

    // 评论目标类型
    public static final Integer COMMENT_TYPE_MUSIC = 0;
    public static final Integer COMMENT_TYPE_SONG_LIST = 1;

    // 歌单类型
    public static final Integer SONG_LIST_TYPE_USER = 0;
    public static final Integer SONG_LIST_TYPE_SYSTEM = 1;

    // Redis Key前缀
    public static final String REDIS_KEY_PREFIX = "xinkumusic:";
    public static final String REDIS_KEY_USER_TOKEN = REDIS_KEY_PREFIX + "user:token:";
    public static final String REDIS_KEY_MUSIC_PLAY_COUNT = REDIS_KEY_PREFIX + "music:playcount:";
    public static final String REDIS_KEY_CATEGORY = REDIS_KEY_PREFIX + "category";
    public static final String REDIS_KEY_BANNER = REDIS_KEY_PREFIX + "banner";
    public static final String REDIS_KEY_HOT_MUSIC = REDIS_KEY_PREFIX + "hot:music";
    public static final String REDIS_KEY_NEW_MUSIC = REDIS_KEY_PREFIX + "new:music";
    public static final String REDIS_KEY_SURGE_MUSIC = REDIS_KEY_PREFIX + "surge:music";

    // 文件类型
    public static final String FILE_TYPE_MUSIC = "music";
    public static final String FILE_TYPE_IMAGE = "image";
    public static final String FILE_TYPE_AVATAR = "avatar";

    // 默认分页参数
    public static final Integer DEFAULT_PAGE_NUM = 1;
    public static final Integer DEFAULT_PAGE_SIZE = 10;
    public static final Integer MAX_PAGE_SIZE = 100;

    // JWT相关
    public static final String JWT_CLAIMS_USER_ID = "userId";
    public static final String JWT_CLAIMS_USERNAME = "username";
    public static final String JWT_CLAIMS_ROLE = "role";

    // 正则表达式
    public static final String REGEX_USERNAME = "^[a-zA-Z0-9_]{4,20}$";
    public static final String REGEX_PASSWORD = "^[a-zA-Z0-9]{6,20}$";
    public static final String REGEX_PHONE = "^1[3-9]\\d{9}$";
    public static final String REGEX_EMAIL = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
}
