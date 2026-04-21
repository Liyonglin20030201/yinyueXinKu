<template>
  <div class="songlist-page">
    <h1 class="page-title">歌单广场</h1>
    
    <div class="songlist-grid">
      <div
        v-for="i in 12"
        :key="i"
        class="songlist-card"
        @click="goToDetail(i)"
      >
        <div class="cover">
          <img
            :src="`https://picsum.photos/300/300?random=${i}`"
            :alt="`歌单${i}`"
          />
          <div class="play-btn">
            <el-icon><VideoPlay /></el-icon>
          </div>
        </div>
        <div class="info">
          <div class="title text-ellipsis-2">推荐歌单示例标题 {{ i }}</div>
          <div class="play-count">
            <el-icon><View /></el-icon>
            {{ (Math.random() * 100000).toFixed(0) }} 播放
          </div>
        </div>
      </div>
    </div>
    
    <div class="pagination-section">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        :total="100"
        layout="total, sizes, prev, pager, next"
      />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { VideoPlay, View } from '@element-plus/icons-vue'

const router = useRouter()

const pageNum = ref(1)
const pageSize = ref(12)

const goToDetail = (id) => {
  router.push(`/songlist/${id}`)
}
</script>

<style lang="scss" scoped>
.songlist-page {
  min-height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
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
    
    .cover .play-btn {
      opacity: 1;
    }
    
    .cover img {
      transform: scale(1.1);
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
  
  img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s;
  }
  
  .play-btn {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 50px;
    height: 50px;
    background: rgba(0, 0, 0, 0.5);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    opacity: 0;
    transition: opacity 0.3s;
    
    .el-icon {
      font-size: 24px;
      color: #fff;
      margin-left: 3px;
    }
  }
}

.songlist-card .info {
  .title {
    font-size: 14px;
    color: #333;
    line-height: 1.5;
    margin-bottom: 6px;
  }
  
  .play-count {
    font-size: 12px;
    color: #999;
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 40px;
}
</style>
