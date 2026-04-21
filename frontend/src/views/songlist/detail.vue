<template>
  <div class="songlist-detail-page">
    <div class="songlist-header">
      <div class="cover">
        <img :src="`https://picsum.photos/300/300?random=${id}`" :alt="歌单封面" />
      </div>
      <div class="info">
        <h1 class="title">歌单名称示例</h1>
        <div class="creator">
          <el-avatar size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
          <span class="creator-name">创建者昵称</span>
          <span class="create-time">2024-01-01</span>
        </div>
        <div class="description">
          这是歌单的描述信息，描述了这个歌单的主题和特色内容。
        </div>
        <div class="actions">
          <el-button type="primary" :icon="Plus">添加音乐</el-button>
          <el-button :type="isCollected ? 'danger' : 'default'" :icon="Star" @click="toggleCollect">
            {{ isCollected ? '已收藏' : '收藏' }}
          </el-button>
          <el-button :icon="Share">分享</el-button>
        </div>
        <div class="stats">
          <span><el-icon><View /></el-icon> 10,000 播放</span>
          <span><el-icon><Star /></el-icon> 500 收藏</span>
          <span><el-icon><ChatDotRound /></el-icon> 100 评论</span>
        </div>
      </div>
    </div>
    
    <div class="music-table-section">
      <h3 class="section-title">歌曲列表</h3>
      <el-table :data="musicList" style="width: 100%">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="标题" min-width="200">
          <template #default="{ row }">
            <div class="music-cell" @click="playMusic(row)">
              <img
                :src="row.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
                class="music-cover"
              />
              <div class="music-info">
                <div class="title">{{ row.title }}</div>
                <div class="artist">{{ row.artist }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="专辑" prop="album" min-width="150" />
        <el-table-column label="时长" prop="duration" width="100" align="center" />
        <el-table-column label="播放量" prop="playCount" width="100" align="center" />
        <el-table-column label="操作" width="150" align="center">
          <template #default="{ row }">
            <el-button type="text" size="small" @click.stop="removeFromList(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="100"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Star, Share, View, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const id = computed(() => route.params.id)
const isCollected = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)

const musicList = ref([
  { id: 1, title: '歌曲名称1', artist: '歌手名', album: '专辑名', duration: '3:45', playCount: 10000 },
  { id: 2, title: '歌曲名称2', artist: '歌手名', album: '专辑名', duration: '4:20', playCount: 8000 },
  { id: 3, title: '歌曲名称3', artist: '歌手名', album: '专辑名', duration: '3:15', playCount: 5000 },
  { id: 4, title: '歌曲名称4', artist: '歌手名', album: '专辑名', duration: '4:30', playCount: 3000 },
  { id: 5, title: '歌曲名称5', artist: '歌手名', album: '专辑名', duration: '3:50', playCount: 2000 },
])

const toggleCollect = () => {
  isCollected.value = !isCollected.value
  ElMessage.success(isCollected.value ? '收藏成功' : '已取消收藏')
}

const playMusic = (row) => {
  router.push(`/player/${row.id}`)
}

const removeFromList = (row) => {
  ElMessage.success('已从歌单移除')
}
</script>

<style lang="scss" scoped>
.songlist-detail-page {
  min-height: 100%;
}

.songlist-header {
  display: flex;
  gap: 40px;
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.songlist-header .cover {
  flex-shrink: 0;
  width: 200px;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.songlist-header .info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.songlist-header .title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.songlist-header .creator {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #666;
  
  .creator-name {
    color: #ec4141;
  }
  
  .create-time {
    margin-left: 10px;
    color: #999;
  }
}

.songlist-header .description {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin-bottom: 20px;
  max-height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.songlist-header .actions {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.songlist-header .stats {
  display: flex;
  gap: 24px;
  font-size: 14px;
  color: #999;
  
  span {
    display: flex;
    align-items: center;
    gap: 6px;
  }
}

.music-table-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.music-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  
  .music-cover {
    width: 40px;
    height: 40px;
    border-radius: 4px;
    object-fit: cover;
  }
  
  .music-info {
    .title {
      font-size: 14px;
      color: #333;
      margin-bottom: 2px;
    }
    
    .artist {
      font-size: 12px;
      color: #999;
    }
  }
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
