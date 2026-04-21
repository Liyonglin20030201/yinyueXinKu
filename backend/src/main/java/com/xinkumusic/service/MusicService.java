package com.xinkumusic.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.xinkumusic.entity.Music;

import java.util.List;

/**
 * 音乐服务接口
 * 提供音乐的增删改查、搜索、推荐等核心功能
 *
 * @author xinkumusic
 * @version 1.0.0
 */
public interface MusicService extends IService<Music> {

    /**
     * 分页查询音乐列表（后台管理使用）
     * 支持关键词搜索、分类筛选、状态筛选
     *
     * @param pageNum    页码，从1开始
     * @param pageSize   每页数量
     * @param keyword    搜索关键词（匹配歌名、歌手、专辑），可为null
     * @param categoryId 分类ID筛选，可为null
     * @param status     状态筛选：0-下架，1-上架，可为null
     * @return 分页音乐列表，包含分类名称
     * @throws IllegalArgumentException 如果 pageNum 或 pageSize 为空
     */
    Page<Music> getMusicPage(Integer pageNum, Integer pageSize, String keyword, Long categoryId, Integer status);

    /**
     * 搜索音乐
     * 如果关键词为空，返回热门音乐
     *
     * @param keyword 搜索关键词（匹配歌名、歌手、专辑）
     * @param limit   返回数量限制，可为null（默认返回全部匹配）
     * @return 音乐列表，包含分类名称
     */
    List<Music> searchMusic(String keyword, Integer limit);

    /**
     * 根据分类查询音乐
     *
     * @param categoryId 分类ID
     * @param limit      返回数量限制，可为null（默认返回全部）
     * @return 该分类下的音乐列表，按播放量降序排序
     * @throws IllegalArgumentException 如果 categoryId 为空
     */
    List<Music> getMusicByCategory(Long categoryId, Integer limit);

    /**
     * 获取热门音乐
     * 按播放量降序排序，支持缓存
     *
     * @param limit 返回数量限制，可为null（默认20条）
     * @return 热门音乐列表
     */
    List<Music> getHotMusic(Integer limit);

    /**
     * 获取新歌推荐
     * 按创建时间降序排序，支持缓存
     *
     * @param limit 返回数量限制，可为null（默认20条）
     * @return 新歌列表
     */
    List<Music> getNewMusic(Integer limit);

    /**
     * 获取飙升音乐
     * 综合播放量和新上线时间排序，支持缓存
     *
     * @param limit 返回数量限制，可为null（默认20条）
     * @return 飙升音乐列表
     */
    List<Music> getSurgeMusic(Integer limit);

    /**
     * 获取音乐详情
     *
     * @param id     音乐ID
     * @param userId 当前登录用户ID（用于判断是否已收藏），可为null
     * @return 音乐详情，包含分类名称和收藏状态
     * @throws BusinessException    如果音乐不存在
     * @throws IllegalArgumentException 如果 id 为空
     */
    Music getMusicDetail(Long id, Long userId);

    /**
     * 增加音乐播放量
     * 同时清除相关缓存
     *
     * @param id 音乐ID
     * @return true-操作成功
     * @throws IllegalArgumentException 如果 id 为空
     */
    boolean incrementPlayCount(Long id);

    /**
     * 增加音乐点赞数
     *
     * @param id 音乐ID
     * @return true-操作成功
     * @throws IllegalArgumentException 如果 id 为空
     */
    boolean incrementLikeCount(Long id);

    /**
     * 减少音乐点赞数
     * 确保不会减为负数
     *
     * @param id 音乐ID
     * @return true-操作成功
     * @throws IllegalArgumentException 如果 id 为空
     */
    boolean decrementLikeCount(Long id);

    /**
     * 添加音乐（后台管理使用）
     * 自动设置播放量、点赞数为0，状态为上架
     *
     * @param music 音乐对象
     * @return true-添加成功
     * @throws IllegalArgumentException 如果 music 为空
     */
    boolean addMusic(Music music);

    /**
     * 更新音乐信息（后台管理使用）
     * 同时清除相关缓存
     *
     * @param music 包含更新信息的音乐对象，必须包含 id
     * @return true-更新成功
     * @throws BusinessException    如果音乐不存在
     * @throws IllegalArgumentException 如果 music 或 id 为空
     */
    boolean updateMusic(Music music);

    /**
     * 删除音乐（后台管理使用）
     * 采用物理删除，同时清除相关缓存
     *
     * @param id 音乐ID
     * @return true-删除成功
     * @throws IllegalArgumentException 如果 id 为空
     */
    boolean deleteMusic(Long id);

    /**
     * 批量删除音乐（后台管理使用）
     * 同时清除相关缓存
     *
     * @param ids 音乐ID列表
     * @return true-删除成功
     * @throws IllegalArgumentException 如果 ids 为空
     */
    boolean batchDeleteMusic(List<Long> ids);
}
