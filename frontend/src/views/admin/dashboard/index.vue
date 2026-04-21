<template>
  <div class="dashboard-page">
    <h1 class="page-title">数据概览</h1>
    
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
          <el-icon :size="32"><Music /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalMusic || 0 }}</div>
          <div class="stat-label">音乐总数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
          <el-icon :size="32"><User /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalUser || 0 }}</div>
          <div class="stat-label">用户总数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
          <el-icon :size="32"><List /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stats.totalSongList || 0 }}</div>
          <div class="stat-label">歌单总数</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
          <el-icon :size="32"><View /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ formatNumber(stats.totalPlayCount) }}</div>
          <div class="stat-label">总播放量</div>
        </div>
      </div>
    </div>
    
    <div class="dashboard-row">
      <div class="dashboard-card">
        <h3 class="card-title">热门音乐 Top 10</h3>
        <div class="music-rank">
          <div
            v-for="(music, index) in hotMusicList"
            :key="music.id"
            class="rank-item"
          >
            <span class="rank-num" :class="{ 'top-three': index < 3 }">{{ index + 1 }}</span>
            <img
              :src="music.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
              :alt="music.title"
              class="music-cover"
            />
            <div class="music-info">
              <div class="title">{{ music.title }}</div>
              <div class="artist">{{ music.artist }}</div>
            </div>
            <div class="play-count">{{ formatNumber(music.playCount) }} 播放</div>
          </div>
          <div v-if="hotMusicList.length === 0" class="empty-tip">
            暂无数据
          </div>
        </div>
      </div>
      
      <div class="dashboard-card">
        <h3 class="card-title">最新注册用户</h3>
        <div class="user-list">
          <div
            v-for="(user, index) in recentUsers"
            :key="user.id"
            class="user-item"
          >
            <el-avatar
              :size="40"
              :src="user.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
            />
            <div class="user-info">
              <div class="nickname">{{ user.nickname || user.username }}</div>
              <div class="time">{{ formatTime(user.createTime) }}</div>
            </div>
            <el-tag :type="user.role === 1 ? 'danger' : ''" size="small">
              {{ user.role === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </div>
          <div v-if="recentUsers.length === 0" class="empty-tip">
            暂无数据
          </div>
        </div>
      </div>
    </div>
    
    <div class="dashboard-card full-width">
      <h3 class="card-title">系统信息</h3>
      <div class="system-info">
        <div class="info-row">
          <span class="label">项目名称</span>
          <span class="value">鑫酷音乐网站</span>
        </div>
        <div class="info-row">
          <span class="label">技术栈</span>
          <span class="value">SpringBoot + Vue3 + MySQL + Redis</span>
        </div>
        <div class="info-row">
          <span class="label">当前时间</span>
          <span class="value">{{ currentTime }}</span>
        </div>
        <div class="info-row">
          <span class="label">版本</span>
          <span class="value">1.0.0</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Music, User, List, View } from '@element-plus/icons-vue'
import { getHotMusic } from '@/api/music'
import { getUserList } from '@/api/user'

const stats = ref({
  totalMusic: 0,
  totalUser: 0,
  totalSongList: 0,
  totalPlayCount: 0
})

const hotMusicList = ref([])
const recentUsers = ref([])

const currentTime = ref('')

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN')
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 100000000) {
    return (num / 100000000).toFixed(1) + '亿'
  } else if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toString()
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

const loadHotMusic = async () => {
  try {
    const res = await getHotMusic(10)
    hotMusicList.value = res.data || []
    
    let totalPlayCount = 0
    hotMusicList.value.forEach(m => {
      totalPlayCount += m.playCount || 0
    })
    stats.value.totalPlayCount = totalPlayCount
    stats.value.totalMusic = hotMusicList.value.length
  } catch (error) {
    console.error('加载热门音乐失败:', error)
  }
}

const loadRecentUsers = async () => {
  try {
    const res = await getUserList({
      pageNum: 1,
      pageSize: 10
    })
    recentUsers.value = res.data?.records || []
    stats.value.totalUser = res.data?.total || 0
  } catch (error) {
    console.error('加载用户列表失败:', error)
  }
}

onMounted(() => {
  updateTime()
  setInterval(updateTime, 1000)
  loadHotMusic()
  loadRecentUsers()
})
</script>

<style lang="scss" scoped>
.dashboard-page {
  min-height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s;
  
  &:hover {
    transform: translateY(-3px);
  }
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  .stat-value {
    font-size: 28px;
    font-weight: 600;
    color: #333;
  }
  
  .stat-label {
    font-size: 14px;
    color: #999;
    margin-top: 4px;
  }
}

.dashboard-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.dashboard-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  &.full-width {
    grid-column: 1 / -1;
  }
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.music-rank {
  .rank-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;
    
    &:last-child {
      border-bottom: none;
    }
  }
}

.rank-num {
  width: 24px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #999;
  
  &.top-three {
    color: #ec4141;
    font-size: 16px;
  }
}

.music-cover {
  width: 40px;
  height: 40px;
  border-radius: 4px;
  object-fit: cover;
}

.music-info {
  flex: 1;
  min-width: 0;
  
  .title {
    font-size: 14px;
    color: #333;
    margin-bottom: 2px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .artist {
    font-size: 12px;
    color: #999;
  }
}

.play-count {
  font-size: 12px;
  color: #999;
}

.user-list {
  .user-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;
    
    &:last-child {
      border-bottom: none;
    }
  }
}

.user-info {
  flex: 1;
  
  .nickname {
    font-size: 14px;
    color: #333;
    margin-bottom: 2px;
  }
  
  .time {
    font-size: 12px;
    color: #999;
  }
}

.system-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
  
  .label {
    font-size: 14px;
    color: #999;
    min-width: 100px;
  }
  
  .value {
    font-size: 14px;
    color: #333;
    font-weight: 500;
  }
}

.empty-tip {
  text-align: center;
  padding: 40px;
  color: #999;
  font-size: 14px;
}
</style>
