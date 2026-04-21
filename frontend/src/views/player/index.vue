<template>
  <div class="player-page">
    <div v-if="music" class="player-container">
      <div class="player-main">
        <div class="cover-section">
          <div class="cover-wrapper" :class="{ playing: isPlaying }">
            <img :src="music.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" :alt="music.title" class="cover-image" />
          </div>
        </div>
        
        <div class="info-section">
          <h1 class="title">{{ music.title }}</h1>
          <p class="artist">{{ music.artist }}</p>
          <p class="album" v-if="music.album">专辑：{{ music.album }}</p>
          <p class="category" v-if="music.categoryName">分类：{{ music.categoryName }}</p>
          
          <div class="action-buttons">
            <el-button type="primary" :icon="isPlaying ? VideoPause : VideoPlay" @click="togglePlay">
              {{ isPlaying ? '暂停' : '播放' }}
            </el-button>
            <el-button :type="music.isCollected ? 'danger' : 'default'" :icon="Star" @click="toggleCollect">
              {{ music.isCollected ? '已收藏' : '收藏' }}
            </el-button>
            <el-button :icon="Share">分享</el-button>
          </div>
          
          <div class="stats">
            <span><el-icon><View /></el-icon> {{ formatPlayCount(music.playCount) }} 播放</span>
            <span><el-icon><Star /></el-icon> {{ music.likeCount || 0 }} 喜欢</span>
          </div>
        </div>
      </div>
      
      <div class="player-controls">
        <audio ref="audioRef" :src="music.musicUrl" @timeupdate="onTimeUpdate" @ended="onEnded" @loadedmetadata="onLoadedMetadata" />
        
        <div class="progress-section">
          <span class="time">{{ formatTime(currentTime) }}</span>
          <el-slider v-model="progress" :max="duration" @change="onProgressChange" class="progress-slider" />
          <span class="time">{{ formatTime(duration) }}</span>
        </div>
        
        <div class="control-buttons">
          <el-button type="text" size="large"><el-icon :size="24"><RefreshLeft /></el-icon></el-button>
          <el-button type="text" size="large"><el-icon :size="28"><CaretLeft /></el-icon></el-button>
          <el-button type="primary" circle size="large" @click="togglePlay">
            <el-icon :size="32">{{ isPlaying ? VideoPause : VideoPlay }}</el-icon>
          </el-button>
          <el-button type="text" size="large"><el-icon :size="28"><CaretRight /></el-icon></el-button>
          <el-button type="text" size="large"><el-icon :size="24"><RefreshRight /></el-icon></el-button>
        </div>
        
        <div class="volume-section">
          <el-icon :size="20"><Volume /></el-icon>
          <el-slider v-model="volume" :max="100" @change="onVolumeChange" class="volume-slider" />
        </div>
      </div>
      
      <div class="lyrics-section" v-if="music.lyrics">
        <h3 class="lyrics-title">歌词</h3>
        <div class="lyrics-content">
          <pre>{{ music.lyrics }}</pre>
        </div>
      </div>
    </div>
    
    <div v-else class="loading">
      <el-icon :size="48" class="loading-icon"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { VideoPlay, VideoPause, Star, Share, View, RefreshLeft, CaretLeft, CaretRight, RefreshRight, Volume, Loading } from '@element-plus/icons-vue'
import { getMusicDetail, incrementPlayCount } from '@/api/music'

const route = useRoute()

const audioRef = ref(null)
const music = ref(null)
const isPlaying = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const volume = ref(80)

const progress = computed({
  get: () => currentTime.value,
  set: (val) => { currentTime.value = val }
})

const loadMusic = async () => {
  const id = route.params.id
  if (!id) return
  
  try {
    const res = await getMusicDetail(id)
    music.value = res.data
    if (res.data) {
      await incrementPlayCount(id)
    }
  } catch (error) {
    console.error('加载音乐失败:', error)
    ElMessage.error('加载音乐失败')
  }
}

const togglePlay = () => {
  if (!audioRef.value) return
  
  if (isPlaying.value) {
    audioRef.value.pause()
  } else {
    audioRef.value.play()
  }
  isPlaying.value = !isPlaying.value
}

const onTimeUpdate = () => {
  if (audioRef.value) {
    currentTime.value = audioRef.value.currentTime
  }
}

const onLoadedMetadata = () => {
  if (audioRef.value) {
    duration.value = audioRef.value.duration
  }
}

const onEnded = () => {
  isPlaying.value = false
  currentTime.value = 0
}

const onProgressChange = (val) => {
  if (audioRef.value) {
    audioRef.value.currentTime = val
    currentTime.value = val
  }
}

const onVolumeChange = (val) => {
  if (audioRef.value) {
    audioRef.value.volume = val / 100
  }
}

const toggleCollect = () => {
  if (music.value) {
    music.value.isCollected = !music.value.isCollected
    ElMessage.success(music.value.isCollected ? '收藏成功' : '已取消收藏')
  }
}

const formatTime = (seconds) => {
  if (!seconds) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

const formatPlayCount = (count) => {
  if (count >= 100000000) {
    return (count / 100000000).toFixed(1) + '亿'
  } else if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count || 0
}

onMounted(() => {
  loadMusic()
})

onUnmounted(() => {
  if (audioRef.value) {
    audioRef.value.pause()
  }
})
</script>

<style lang="scss" scoped>
.player-page {
  min-height: 100%;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  color: #fff;
  padding: 20px;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  
  .loading-icon {
    animation: spin 1s linear infinite;
    color: #ec4141;
  }
  
  p {
    margin-top: 20px;
    color: #999;
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.player-container {
  max-width: 1200px;
  margin: 0 auto;
}

.player-main {
  display: flex;
  gap: 60px;
  margin-bottom: 40px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
  backdrop-filter: blur(10px);
}

.cover-section {
  flex-shrink: 0;
}

.cover-wrapper {
  width: 300px;
  height: 300px;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  
  &.playing {
    animation: rotate 20s linear infinite;
  }
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.info-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.title {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 12px;
}

.artist {
  font-size: 18px;
  color: #ec4141;
  margin-bottom: 8px;
}

.album,
.category {
  font-size: 14px;
  color: #999;
  margin-bottom: 6px;
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin: 30px 0;
}

.stats {
  display: flex;
  gap: 30px;
  color: #999;
  font-size: 14px;
  
  span {
    display: flex;
    align-items: center;
    gap: 6px;
  }
}

.player-controls {
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px 30px;
  margin-bottom: 40px;
}

.progress-section {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
}

.time {
  font-size: 12px;
  color: #999;
  min-width: 45px;
}

.progress-slider {
  flex: 1;
  
  :deep(.el-slider__runway) {
    background: rgba(255, 255, 255, 0.2);
  }
  
  :deep(.el-slider__bar) {
    background: #ec4141;
  }
  
  :deep(.el-slider__button) {
    border-color: #ec4141;
  }
}

.control-buttons {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  
  .el-button {
    color: #fff;
    
    &:hover {
      color: #ec4141;
    }
    
    &.el-button--primary {
      background: #ec4141;
      border-color: #ec4141;
      
      &:hover {
        background: #ff6b6b;
        border-color: #ff6b6b;
      }
    }
  }
}

.volume-section {
  display: flex;
  align-items: center;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 15px;
  color: #999;
}

.volume-slider {
  width: 120px;
  
  :deep(.el-slider__runway) {
    background: rgba(255, 255, 255, 0.2);
  }
  
  :deep(.el-slider__bar) {
    background: #ec4141;
  }
  
  :deep(.el-slider__button) {
    border-color: #ec4141;
    width: 14px;
    height: 14px;
  }
}

.lyrics-section {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 30px;
}

.lyrics-title {
  font-size: 18px;
  font-weight: 500;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.lyrics-content {
  pre {
    white-space: pre-wrap;
    line-height: 2;
    color: #ccc;
    font-size: 14px;
  }
}
</style>
