<template>
  <div class="search-page">
    <div class="search-header">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索音乐、歌手、专辑"
        size="large"
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <div class="search-results" v-if="musicList.length > 0">
      <h2 class="results-title">搜索结果</h2>
      
      <div class="music-table">
        <table>
          <thead>
            <tr>
              <th style="width: 60px;"></th>
              <th style="width: 60px;"></th>
              <th>歌曲</th>
              <th style="width: 150px;">歌手</th>
              <th style="width: 150px;">专辑</th>
              <th style="width: 100px;">时长</th>
              <th style="width: 120px;">播放量</th>
              <th style="width: 100px;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="(music, index) in musicList"
              :key="music.id"
              class="music-row"
              @dblclick="goToPlayer(music.id)"
            >
              <td class="index">{{ index + 1 }}</td>
              <td class="play-btn-cell">
                <el-button type="text" @click.stop="goToPlayer(music.id)">
                  <el-icon><VideoPlay /></el-icon>
                </el-button>
              </td>
              <td class="music-info">
                <img
                  :src="music.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
                  :alt="music.title"
                  class="music-cover"
                />
                <span class="music-title">{{ music.title }}</span>
              </td>
              <td>{{ music.artist }}</td>
              <td>{{ music.album || '-' }}</td>
              <td>{{ formatDuration(music.duration) }}</td>
              <td>{{ formatPlayCount(music.playCount) }}</td>
              <td class="actions">
                <el-button type="text" size="small" @click.stop="toggleCollect(music)">
                  <el-icon><Star :color="music.isCollected ? '#ec4141' : '#999'" /></el-icon>
                </el-button>
                <el-button type="text" size="small" @click.stop="addToList(music)">
                  <el-icon><Plus /></el-icon>
                </el-button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination-section" v-if="total > 0">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <div class="empty-state" v-else-if="!loading && searchKeyword">
      <el-empty description="没有找到相关音乐">
        <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
      </el-empty>
    </div>

    <div class="empty-state" v-else-if="!searchKeyword">
      <el-empty description="请输入关键词搜索音乐">
        <div class="hot-tags">
          <h3>热门搜索</h3>
          <div class="tags">
            <el-tag
              v-for="tag in hotTags"
              :key="tag"
              class="tag-item"
              @click="searchByTag(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </div>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, VideoPlay, Star, Plus } from '@element-plus/icons-vue'
import { searchMusic, getMusicList } from '@/api/music'

const router = useRouter()
const route = useRoute()

const searchKeyword = ref('')
const musicList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(20)
const total = ref(0)

const hotTags = [
  '周杰伦', '林俊杰', '陈奕迅', '邓紫棋', '薛之谦',
  '流行', '摇滚', '古风', '电音', '民谣'
]

const searchByTag = (tag) => {
  searchKeyword.value = tag
  handleSearch()
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  loading.value = true
  musicList.value = []

  try {
    const res = await searchMusic(searchKeyword.value.trim(), 100)
    musicList.value = res.data || []
    total.value = musicList.value.length
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const goToPlayer = (id) => {
  router.push(`/player/${id}`)
}

const toggleCollect = (music) => {
  music.isCollected = !music.isCollected
  ElMessage.success(music.isCollected ? '收藏成功' : '已取消收藏')
}

const addToList = (music) => {
  ElMessage.success('已添加到歌单')
}

const handleSizeChange = (val) => {
  pageSize.value = val
  handleSearch()
}

const handlePageChange = (val) => {
  pageNum.value = val
  handleSearch()
}

const formatDuration = (seconds) => {
  if (!seconds) return '--:--'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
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

onMounted(() => {
  if (route.query.keyword) {
    searchKeyword.value = route.query.keyword
    handleSearch()
  }
})

watch(() => route.query.keyword, (newKeyword) => {
  if (newKeyword && newKeyword !== searchKeyword.value) {
    searchKeyword.value = newKeyword
    handleSearch()
  }
})
</script>

<style lang="scss" scoped>
.search-page {
  min-height: 100%;
  background: #f5f5f5;
  padding: 20px;
}

.search-header {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

  :deep(.el-input__wrapper) {
    box-shadow: 0 0 0 1px #dcdfe6 inset;
    &:hover,
    &:focus {
      box-shadow: 0 0 0 1px #ec4141 inset;
    }
  }

  :deep(.el-input-group__append .el-button) {
    background: #ec4141;
    border-color: #ec4141;
    &:hover {
      background: #ff6b6b;
      border-color: #ff6b6b;
    }
  }
}

.search-results {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.results-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.music-table {
  width: 100%;

  table {
    width: 100%;
    border-collapse: collapse;
  }

  thead {
    th {
      text-align: left;
      padding: 12px 10px;
      color: #999;
      font-weight: 400;
      font-size: 13px;
      border-bottom: 1px solid #f0f0f0;
    }
  }

  tbody {
    .music-row {
      cursor: pointer;
      transition: background 0.2s;

      &:hover {
        background: #fafafa;
      }

      td {
        padding: 12px 10px;
        border-bottom: 1px solid #f0f0f0;
        font-size: 14px;
      }
    }
  }
}

.index {
  color: #999;
  font-size: 13px;
  text-align: center;
}

.play-btn-cell {
  text-align: center;
}

.music-info {
  display: flex;
  align-items: center;
  gap: 12px;

  .music-cover {
    width: 40px;
    height: 40px;
    border-radius: 4px;
    object-fit: cover;
  }

  .music-title {
    font-weight: 500;
  }
}

.actions {
  display: flex;
  gap: 5px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.empty-state {
  background: #fff;
  border-radius: 12px;
  padding: 60px 20px;
  text-align: center;

  .hot-tags {
    margin-top: 30px;

    h3 {
      font-size: 16px;
      color: #333;
      margin-bottom: 15px;
    }

    .tags {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: 10px;
    }

    .tag-item {
      cursor: pointer;
      transition: all 0.2s;

      &:hover {
        background: #ec4141;
        border-color: #ec4141;
        color: #fff;
      }
    }
  }
}
</style>
