<template>
  <div class="history-page">
    <div class="page-header">
      <h1 class="page-title">播放历史</h1>
      <el-button type="danger" :icon="Delete" @click="clearHistory">清空历史</el-button>
    </div>
    
    <div class="history-content">
      <el-table :data="historyList" style="width: 100%">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column label="播放时间" prop="playTime" width="180" align="center">
          <template #default="{ row }">
            <div class="time-info">
              <div class="date">{{ getDate(row.playTime) }}</div>
              <div class="time">{{ getTime(row.playTime) }}</div>
            </div>
          </template>
        </el-table-column>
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
        <el-table-column label="播放次数" prop="playCount" width="100" align="center" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="text" size="small" style="color: #f56c6c" @click.stop="removeFromHistory(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="200"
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
import { Delete } from '@element-plus/icons-vue'

const router = useRouter()

const pageNum = ref(1)
const pageSize = ref(10)

const historyList = ref([
  { id: 1, title: '歌曲名称1', artist: '歌手名', album: '专辑名', duration: '3:45', playTime: '2024-01-15 12:30:45', playCount: 5 },
  { id: 2, title: '歌曲名称2', artist: '歌手名', album: '专辑名', duration: '4:20', playTime: '2024-01-15 11:20:30', playCount: 3 },
  { id: 3, title: '歌曲名称3', artist: '歌手名', album: '专辑名', duration: '3:15', playTime: '2024-01-15 10:15:20', playCount: 8 },
  { id: 4, title: '歌曲名称4', artist: '歌手名', album: '专辑名', duration: '4:30', playTime: '2024-01-14 18:45:10', playCount: 2 },
  { id: 5, title: '歌曲名称5', artist: '歌手名', album: '专辑名', duration: '3:50', playTime: '2024-01-14 16:30:00', playCount: 10 },
  { id: 6, title: '歌曲名称6', artist: '歌手名', album: '专辑名', duration: '3:25', playTime: '2024-01-14 14:20:30', playCount: 4 },
  { id: 7, title: '歌曲名称7', artist: '歌手名', album: '专辑名', duration: '4:10', playTime: '2024-01-13 20:15:45', playCount: 6 },
  { id: 8, title: '歌曲名称8', artist: '歌手名', album: '专辑名', duration: '3:40', playTime: '2024-01-13 15:30:20', playCount: 1 },
])

const getDate = (datetime) => {
  return datetime.split(' ')[0]
}

const getTime = (datetime) => {
  return datetime.split(' ')[1]
}

const playMusic = (row) => {
  router.push(`/player/${row.id}`)
}

const removeFromHistory = (row) => {
  ElMessageBox.confirm('确定要从历史记录中移除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('已移除')
  }).catch(() => {})
}

const clearHistory = () => {
  ElMessageBox.confirm('确定要清空所有播放历史吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('播放历史已清空')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.history-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.history-content {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.time-info {
  .date {
    font-size: 13px;
    color: #666;
  }
  
  .time {
    font-size: 12px;
    color: #999;
    margin-top: 2px;
  }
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
