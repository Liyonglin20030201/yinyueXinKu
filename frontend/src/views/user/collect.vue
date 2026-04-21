<template>
  <div class="collect-page">
    <div class="page-header">
      <h1 class="page-title">我的收藏</h1>
      <el-tabs v-model="activeTab" class="collect-tabs">
        <el-tab-pane label="音乐" name="music" />
        <el-tab-pane label="歌单" name="songlist" />
      </el-tabs>
    </div>
    
    <div v-show="activeTab === 'music'" class="music-section">
      <el-table :data="collectedMusic" style="width: 100%">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="歌曲" min-width="200">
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
        <el-table-column label="收藏时间" prop="collectTime" width="150" align="center" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="text" size="small" style="color: #f56c6c" @click.stop="cancelCollect(row)">取消收藏</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="musicPage"
          v-model:page-size="musicPageSize"
          :page-sizes="[10, 20, 50]"
          :total="100"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </div>
    
    <div v-show="activeTab === 'songlist'" class="songlist-section">
      <div class="songlist-grid">
        <div
          v-for="i in 12"
          :key="i"
          class="songlist-item"
          @click="goToSongList(i)"
        >
          <div class="cover">
            <img :src="`https://picsum.photos/300/300?random=${i + 200}`" :alt="`歌单${i}`" />
            <div class="play-overlay">
              <el-icon><VideoPlay /></el-icon>
            </div>
          </div>
          <div class="info">
            <div class="title text-ellipsis-2">收藏的歌单名称示例 {{ i }}</div>
            <div class="meta">
              <span class="count">{{ Math.floor(Math.random() * 50) }} 首</span>
              <el-button type="text" size="small" style="color: #f56c6c; margin-left: auto" @click.stop="cancelCollectSongList(i)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="songlistPage"
          v-model:page-size="songlistPageSize"
          :page-sizes="[12, 24, 48]"
          :total="50"
          layout="total, sizes, prev, pager, next"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { VideoPlay } from '@element-plus/icons-vue'

const router = useRouter()

const activeTab = ref('music')
const musicPage = ref(1)
const musicPageSize = ref(10)
const songlistPage = ref(1)
const songlistPageSize = ref(12)

const collectedMusic = ref([
  { id: 1, title: '歌曲名称1', artist: '歌手名', album: '专辑名', duration: '3:45', collectTime: '2024-01-15 12:30' },
  { id: 2, title: '歌曲名称2', artist: '歌手名', album: '专辑名', duration: '4:20', collectTime: '2024-01-14 10:20' },
  { id: 3, title: '歌曲名称3', artist: '歌手名', album: '专辑名', duration: '3:15', collectTime: '2024-01-13 08:15' },
  { id: 4, title: '歌曲名称4', artist: '歌手名', album: '专辑名', duration: '4:30', collectTime: '2024-01-12 15:45' },
  { id: 5, title: '歌曲名称5', artist: '歌手名', album: '专辑名', duration: '3:50', collectTime: '2024-01-11 09:00' },
])

const playMusic = (row) => {
  router.push(`/player/${row.id}`)
}

const cancelCollect = (row) => {
  ElMessageBox.confirm('确定要取消收藏该音乐吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('已取消收藏')
  }).catch(() => {})
}

const goToSongList = (id) => {
  router.push(`/songlist/${id}`)
}

const cancelCollectSongList = (id) => {
  ElMessageBox.confirm('确定要取消收藏该歌单吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('已取消收藏')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.collect-page {
  min-height: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
}

.collect-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 0 20px;
}

.music-section,
.songlist-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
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

.songlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 24px;
}

.songlist-item {
  cursor: pointer;
  transition: transform 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    
    .cover .play-overlay {
      opacity: 1;
    }
  }
}

.songlist-item .cover {
  position: relative;
  width: 100%;
  padding-top: 100%;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 12px;
  
  img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .play-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s;
    
    .el-icon {
      font-size: 36px;
      color: #fff;
    }
  }
}

.songlist-item .info {
  .title {
    font-size: 14px;
    color: #333;
    line-height: 1.5;
    margin-bottom: 8px;
  }
  
  .meta {
    display: flex;
    align-items: center;
    
    .count {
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
