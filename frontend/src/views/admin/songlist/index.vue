<template>
  <div class="admin-songlist-page">
    <div class="page-header">
      <h1 class="page-title">歌单管理</h1>
      <el-button type="primary" :icon="Plus" @click="handleAdd">创建歌单</el-button>
    </div>
    
    <div class="search-section">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入歌单名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="创建者">
          <el-input
            v-model="searchForm.creator"
            placeholder="请输入创建者"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-section">
      <el-table :data="songList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column label="封面" width="100" align="center">
          <template #default="{ row }">
            <el-image
              :src="row.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
              :preview-src-list="[row.cover || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png']"
              fit="cover"
              class="cover-image"
            />
          </template>
        </el-table-column>
        <el-table-column label="歌单名称" prop="title" min-width="200" />
        <el-table-column label="创建者" prop="creatorName" width="120" align="center" />
        <el-table-column label="歌曲数" prop="musicCount" width="80" align="center" />
        <el-table-column label="播放量" prop="playCount" width="100" align="center" />
        <el-table-column label="收藏数" prop="collectCount" width="100" align="center" />
        <el-table-column label="状态" prop="status" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="180" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link size="small" @click="handleViewSongs(row)">查看歌曲</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)

const searchForm = reactive({
  keyword: '',
  creator: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const songList = ref([
  { id: 1, title: '推荐歌单示例1', creatorName: '用户A', musicCount: 50, playCount: 10000, collectCount: 2000, status: 1, createTime: '2024-01-15 10:30:00', cover: '' },
  { id: 2, title: '热门歌曲精选', creatorName: '管理员', musicCount: 100, playCount: 50000, collectCount: 8000, status: 1, createTime: '2024-01-10 09:20:00', cover: '' },
  { id: 3, title: '经典老歌回忆', creatorName: '用户B', musicCount: 80, playCount: 25000, collectCount: 5000, status: 1, createTime: '2024-01-08 15:45:00', cover: '' },
  { id: 4, title: '新歌速递', creatorName: '管理员', musicCount: 30, playCount: 15000, collectCount: 3000, status: 1, createTime: '2024-01-05 11:10:00', cover: '' },
  { id: 5, title: '私人珍藏', creatorName: '用户C', musicCount: 20, playCount: 1000, collectCount: 100, status: 0, createTime: '2024-01-01 08:00:00', cover: '' },
])

const loadData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    pagination.total = 30
  }, 500)
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
  ElMessage.success('搜索完成')
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.creator = ''
  pagination.pageNum = 1
  loadData()
}

const handleAdd = () => {
  ElMessage.info('创建歌单功能')
}

const handleEdit = (row) => {
  ElMessage.info(`编辑歌单: ${row.title}`)
}

const handleViewSongs = (row) => {
  ElMessage.info(`查看歌单歌曲: ${row.title}`)
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该歌单吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = songList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      songList.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  loadData()
}

const handleCurrentChange = (val) => {
  pagination.pageNum = val
  loadData()
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.admin-songlist-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.search-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.cover-image {
  width: 50px;
  height: 50px;
  border-radius: 6px;
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
