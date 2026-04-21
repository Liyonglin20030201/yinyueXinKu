<template>
  <div class="home-page">
    <div class="banner-section" v-if="banners.length > 0">
      <el-carousel :interval="4000" height="300px" indicator-position="outside">
        <el-carousel-item v-for="banner in banners" :key="banner.id">
          <div class="banner-item" @click="handleBannerClick(banner)">
            <img :src="banner.imageUrl" :alt="banner.title" />
            <div class="banner-title" v-if="banner.title">{{ banner.title }}</div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </div>

    <section class="section">
      <div class="section-header flex-between">
        <h2 class="section-title">热门音乐</h2>
        <router-link to="/search" class="more-link">查看更多 ></router-link>
      </div>
      <div class="music-grid">
        <div
          v-for="music in hotMusic"
          :key="music.id"
          class="music-card"
          @click="goToPlayer(music.id)"
        >
          <div class="cover">
            <img :src="music.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" :alt="music.title" />
            <div class="play-btn">
              <el-icon><VideoPlay /></el-icon>
            </div>
          </div>
          <div class="info">
            <div class="title text-ellipsis">{{ music.title }}</div>
            <div class="artist text-ellipsis">{{ music.artist }}</div>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="section-header flex-between">
        <h2 class="section-title">新歌首发</h2>
        <router-link to="/search" class="more-link">查看更多 ></router-link>
      </div>
      <div class="music-grid">
        <div
          v-for="music in newMusic"
          :key="music.id"
          class="music-card"
          @click="goToPlayer(music.id)"
        >
          <div class="cover">
            <img :src="music.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" :alt="music.title" />
            <div class="play-btn">
              <el-icon><VideoPlay /></el-icon>
            </div>
          </div>
          <div class="info">
            <div class="title text-ellipsis">{{ music.title }}</div>
            <div class="artist text-ellipsis">{{ music.artist }}</div>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="section-header flex-between">
        <h2 class="section-title">飙升榜</h2>
        <router-link to="/search" class="more-link">查看更多 ></router-link>
      </div>
      <div class="rank-list">
        <div
          v-for="(music, index) in surgeMusic"
          :key="music.id"
          class="rank-item flex-between"
          @click="goToPlayer(music.id)"
        >
          <div class="rank-left flex">
            <span class="rank-num" :class="{ 'top-three': index < 3 }">{{ index + 1 }}</span>
            <div class="music-info">
              <div class="title text-ellipsis">{{ music.title }}</div>
              <div class="artist text-ellipsis">{{ music.artist }}</div>
            </div>
          </div>
          <div class="rank-right">
            <span class="play-count">{{ formatPlayCount(music.playCount) }}播放</span>
          </div>
        </div>
      </div>
    </section>

    <section class="section">
      <div class="section-header flex-between">
        <h2 class="section-title">音乐分类</h2>
        <router-link to="/category" class="more-link">查看更多 ></router-link>
      </div>
      <div class="category-grid">
        <div
          v-for="category in categories"
          :key="category.id"
          class="category-card"
          @click="goToCategory(category.id)"
        >
          <div class="category-cover">
            <img :src="category.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" :alt="category.name" />
          </div>
          <div class="category-name">{{ category.name }}</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { VideoPlay } from '@element-plus/icons-vue'
import { getActiveBanners } from '@/api/banner'
import { getHotMusic, getNewMusic, getSurgeMusic } from '@/api/music'
import { getAllCategories } from '@/api/category'

const router = useRouter()

const banners = ref([])
const hotMusic = ref([])
const newMusic = ref([])
const surgeMusic = ref([])
const categories = ref([])

const loadBanners = async () => {
  try {
    const res = await getActiveBanners()
    banners.value = res.data || []
  } catch (error) {
    console.error('加载轮播图失败:', error)
  }
}

const loadHotMusic = async () => {
  try {
    const res = await getHotMusic(12)
    hotMusic.value = res.data || []
  } catch (error) {
    console.error('加载热门音乐失败:', error)
  }
}

const loadNewMusic = async () => {
  try {
    const res = await getNewMusic(12)
    newMusic.value = res.data || []
  } catch (error) {
    console.error('加载新歌失败:', error)
  }
}

const loadSurgeMusic = async () => {
  try {
    const res = await getSurgeMusic(10)
    surgeMusic.value = res.data || []
  } catch (error) {
    console.error('加载飙升榜失败:', error)
  }
}

const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    categories.value = (res.data || []).slice(0, 8)
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const goToPlayer = (id) => {
  router.push(`/player/${id}`)
}

const goToCategory = (id) => {
  router.push(`/category/${id}`)
}

const handleBannerClick = (banner) => {
  if (banner.linkUrl) {
    window.open(banner.linkUrl, '_blank')
  }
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
  loadBanners()
  loadHotMusic()
  loadNewMusic()
  loadSurgeMusic()
  loadCategories()
})
</script>

<style lang="scss" scoped>
.home-page {
  padding-bottom: 40px;
}

.banner-section {
  margin-bottom: 30px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.banner-item {
  width: 100%;
  height: 100%;
  position: relative;
  cursor: pointer;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  
  .banner-title {
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    padding: 20px 30px;
    background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
    color: #fff;
    font-size: 18px;
    font-weight: 500;
  }
}

.section {
  margin-bottom: 40px;
}

.section-header {
  margin-bottom: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  border-left: 3px solid #ec4141;
  padding-left: 12px;
}

.more-link {
  font-size: 14px;
  color: #999;
  transition: color 0.3s;
  
  &:hover {
    color: #ec4141;
  }
}

.music-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.rank-list {
  background: #fff;
  border-radius: 12px;
  padding: 10px 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.rank-item {
  padding: 12px 20px;
  cursor: pointer;
  transition: background 0.3s;
  
  &:hover {
    background: #f5f5f5;
  }
  
  & + & {
    border-top: 1px solid #f0f0f0;
  }
}

.rank-left {
  align-items: center;
  gap: 15px;
  flex: 1;
  min-width: 0;
}

.rank-num {
  width: 24px;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: #999;
  
  &.top-three {
    color: #ec4141;
    font-size: 18px;
  }
}

.music-info {
  min-width: 0;
}

.music-info .title {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}

.music-info .artist {
  font-size: 12px;
  color: #999;
}

.play-count {
  font-size: 12px;
  color: #999;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 20px;
}

.category-card {
  cursor: pointer;
  text-align: center;
  transition: transform 0.3s;
  
  &:hover {
    transform: translateY(-5px);
  }
}

.category-cover {
  width: 100%;
  padding-top: 100%;
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 10px;
  
  img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.category-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}
</style>
