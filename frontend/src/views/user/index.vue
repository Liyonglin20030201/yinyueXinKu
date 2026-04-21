<template>
  <div class="user-page">
    <div class="user-header">
      <el-avatar :size="100" :src="userInfo.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
      <div class="user-info">
        <h1 class="username">{{ userInfo.username }}</h1>
        <div class="user-stats">
          <span class="stat-item">
            <span class="stat-value">{{ userInfo.musicCount || 0 }}</span>
            <span class="stat-label">收藏音乐</span>
          </span>
          <span class="stat-item">
            <span class="stat-value">{{ userInfo.songListCount || 0 }}</span>
            <span class="stat-label">歌单数</span>
          </span>
          <span class="stat-item">
            <span class="stat-value">{{ userInfo.playCount || 0 }}</span>
            <span class="stat-label">播放次数</span>
          </span>
        </div>
      </div>
      <el-button type="primary" class="edit-btn">编辑资料</el-button>
    </div>
    
    <div class="user-content">
      <div class="section">
        <div class="section-header">
          <h3 class="section-title">我的歌单</h3>
          <router-link to="/user/songlist" class="more-link">查看更多</router-link>
        </div>
        <div class="songlist-grid">
          <div
            v-for="i in 6"
            :key="i"
            class="songlist-item"
            @click="goToSongList(i)"
          >
            <div class="cover">
              <img :src="`https://picsum.photos/200/200?random=${i + 100}`" :alt="`歌单${i}`" />
              <div class="play-overlay">
                <el-icon><VideoPlay /></el-icon>
              </div>
            </div>
            <div class="info">
              <div class="title text-ellipsis">歌单名称示例 {{ i }}</div>
              <div class="count">{{ Math.floor(Math.random() * 100) }} 首</div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="section">
        <div class="section-header">
          <h3 class="section-title">最近播放</h3>
          <router-link to="/user/history" class="more-link">查看更多</router-link>
        </div>
        <el-table :data="recentMusic" style="width: 100%">
          <el-table-column type="index" label="#" width="50" align="center" />
          <el-table-column label="歌曲">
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
          <el-table-column label="专辑" prop="album" />
          <el-table-column label="时长" prop="duration" width="100" align="center" />
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { VideoPlay } from '@element-plus/icons-vue'

const router = useRouter()

const userInfo = reactive({
  username: '用户名',
  avatar: '',
  musicCount: 50,
  songListCount: 12,
  playCount: 1200
})

const recentMusic = ref([
  { id: 1, title: '歌曲名称1', artist: '歌手名', album: '专辑名', duration: '3:45' },
  { id: 2, title: '歌曲名称2', artist: '歌手名', album: '专辑名', duration: '4:20' },
  { id: 3, title: '歌曲名称3', artist: '歌手名', album: '专辑名', duration: '3:15' },
  { id: 4, title: '歌曲名称4', artist: '歌手名', album: '专辑名', duration: '4:30' },
  { id: 5, title: '歌曲名称5', artist: '歌手名', album: '专辑名', duration: '3:50' },
])

const goToSongList = (id) => {
  router.push(`/songlist/${id}`)
}

const playMusic = (row) => {
  router.push(`/player/${row.id}`)
}
</script>

<style lang="scss" scoped>
.user-page {
  min-height: 100%;
}

.user-header {
  display: flex;
  align-items: center;
  gap: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 30px;
  color: #fff;
}

.user-info {
  flex: 1;
  
  .username {
    font-size: 32px;
    font-weight: 600;
    margin-bottom: 16px;
  }
}

.user-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  
  .stat-value {
    font-size: 24px;
    font-weight: 600;
  }
  
  .stat-label {
    font-size: 14px;
    opacity: 0.8;
    margin-top: 4px;
  }
}

.edit-btn {
  align-self: flex-start;
}

.user-content {
  .section {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.more-link {
  color: #ec4141;
  font-size: 14px;
  
  &:hover {
    text-decoration: underline;
  }
}

.songlist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 20px;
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
    margin-bottom: 4px;
  }
  
  .count {
    font-size: 12px;
    color: #999;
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
</style>
