<template>
  <div class="user-songlist-page">
    <div class="page-header">
      <h1 class="page-title">我的歌单</h1>
      <el-button type="primary" :icon="Plus">创建歌单</el-button>
    </div>
    
    <div class="songlist-grid">
      <div
        v-for="i in 12"
        :key="i"
        class="songlist-card"
        @click="goToDetail(i)"
      >
        <div class="cover">
          <img :src="`https://picsum.photos/300/300?random=${i + 300}`" :alt="`歌单${i}`" />
          <div class="play-overlay">
            <el-icon><VideoPlay /></el-icon>
          </div>
          <div class="music-count">{{ Math.floor(Math.random() * 100) }} 首</div>
        </div>
        <div class="info">
          <div class="title text-ellipsis-2">我的歌单名称示例 {{ i }}</div>
          <div class="actions">
            <el-button type="text" size="small" @click.stop="editSongList(i)">编辑</el-button>
            <el-button type="text" size="small" style="color: #f56c6c" @click.stop="deleteSongList(i)">删除</el-button>
          </div>
        </div>
      </div>
    </div>
    
    <div class="pagination-section">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        :total="50"
        layout="total, sizes, prev, pager, next"
      />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, VideoPlay } from '@element-plus/icons-vue'

const router = useRouter()

const pageNum = ref(1)
const pageSize = ref(12)

const goToDetail = (id) => {
  router.push(`/songlist/${id}`)
}

const editSongList = (id) => {
  ElMessage.info('编辑歌单功能')
}

const deleteSongList = (id) => {
  ElMessageBox.confirm('确定要删除该歌单吗？删除后无法恢复！', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.user-songlist-page {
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

.songlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 24px;
}

.songlist-card {
  cursor: pointer;
  transition: transform 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    
    .cover .play-overlay {
      opacity: 1;
    }
  }
}

.songlist-card .cover {
  position: relative;
  width: 100%;
  padding-top: 100%;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  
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
      font-size: 48px;
      color: #fff;
    }
  }
  
  .music-count {
    position: absolute;
    bottom: 8px;
    right: 8px;
    background: rgba(0, 0, 0, 0.6);
    color: #fff;
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 4px;
  }
}

.songlist-card .info {
  .title {
    font-size: 14px;
    color: #333;
    line-height: 1.5;
    margin-bottom: 8px;
  }
  
  .actions {
    display: flex;
    gap: 4px;
  }
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
</style>
