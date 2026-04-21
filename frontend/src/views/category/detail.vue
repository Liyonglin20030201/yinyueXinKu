<template>
  <div class="category-detail-page">
    <div class="category-header">
      <h1 class="page-title">{{ categoryName }}</h1>
      <p class="category-desc">探索精选的{{ categoryName }}音乐</p>
    </div>
    
    <div class="music-table-section">
      <h3 class="section-title">热门歌曲</h3>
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
        <el-table-column label="播放量" prop="playCount" width="100" align="center">
          <template #default="{ row }">
            {{ formatPlayCount(row.playCount) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="text" size="small" @click.stop="toggleCollect(row)">
              <el-icon><Star :color="row.isCollected ? '#ec4141' : '#999'" /></el-icon>
            </el-button>
            <el-button type="text" size="small" @click.stop="addToList(row)">
              <el-icon><Plus /></el-icon>
            </el-button>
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
import { Star, Plus } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const categoryId = computed(() => route.params.id)
const categoryName = ref('流行音乐')
const pageNum = ref(1)
const pageSize = ref(10)

const musicList = ref([
  { id: 1, title: '歌曲名称1', artist: '歌手名', album: '专辑名', playCount: 100000, isCollected: false },
  { id: 2, title: '歌曲名称2', artist: '歌手名', album: '专辑名', playCount: 80000, isCollected: false },
  { id: 3, title: '歌曲名称3', artist: '歌手名', album: '专辑名', playCount: 50000, isCollected: true },
  { id: 4, title: '歌曲名称4', artist: '歌手名', album: '专辑名', playCount: 30000, isCollected: false },
  { id: 5, title: '歌曲名称5', artist: '歌手名', album: '专辑名', playCount: 20000, isCollected: false },
])

const playMusic = (row) => {
  router.push(`/player/${row.id}`)
}

const toggleCollect = (row) => {
  row.isCollected = !row.isCollected
  ElMessage.success(row.isCollected ? '收藏成功' : '已取消收藏')
}

const addToList = (row) => {
  ElMessage.success('已添加到歌单')
}

const formatPlayCount = (count) => {
  if (!count) return '0'
  if (count >= 100000000) {
    return (count / 100000000).toFixed(1) + '亿'
  } else if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}
</script>

<style lang="scss" scoped>
.category-detail-page {
  min-height: 100%;
}

.category-header {
  background: linear-gradient(135deg, #ec4141 0%, #ff6b6b 100%);
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 24px;
  color: #fff;
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 8px;
}

.category-desc {
  font-size: 16px;
  opacity: 0.9;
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
