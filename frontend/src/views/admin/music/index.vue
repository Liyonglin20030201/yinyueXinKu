<template>
  <div class="admin-music-page">
    <div class="page-header">
      <h1 class="page-title">音乐管理</h1>
      <el-button type="primary" :icon="Plus" @click="handleAdd">添加音乐</el-button>
    </div>
    
    <div class="search-section">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入歌曲名/歌手名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类" clearable style="width: 150px">
            <el-option label="全部" value="" />
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-section">
      <el-table :data="musicList" style="width: 100%" v-loading="loading">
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
        <el-table-column label="歌曲名称" prop="title" min-width="180" />
        <el-table-column label="歌手" prop="artist" min-width="120" />
        <el-table-column label="专辑" prop="album" min-width="120" />
        <el-table-column label="分类" prop="categoryName" width="100" align="center" />
        <el-table-column label="时长" prop="duration" width="80" align="center" />
        <el-table-column label="播放量" prop="playCount" width="100" align="center" />
        <el-table-column label="状态" prop="status" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" link size="small" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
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
  categoryId: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const categories = ref([
  { id: 1, name: '流行' },
  { id: 2, name: '摇滚' },
  { id: 3, name: '民谣' },
  { id: 4, name: '电子' },
  { id: 5, name: '古典' }
])

const musicList = ref([
  { id: 1, title: '歌曲名称1', artist: '歌手名', album: '专辑名', categoryName: '流行', duration: '3:45', playCount: 10000, status: 1, cover: '' },
  { id: 2, title: '歌曲名称2', artist: '歌手名', album: '专辑名', categoryName: '摇滚', duration: '4:20', playCount: 8000, status: 1, cover: '' },
  { id: 3, title: '歌曲名称3', artist: '歌手名', album: '专辑名', categoryName: '民谣', duration: '3:15', playCount: 5000, status: 1, cover: '' },
  { id: 4, title: '歌曲名称4', artist: '歌手名', album: '专辑名', categoryName: '电子', duration: '4:30', playCount: 3000, status: 0, cover: '' },
  { id: 5, title: '歌曲名称5', artist: '歌手名', album: '专辑名', categoryName: '古典', duration: '3:50', playCount: 2000, status: 1, cover: '' },
])

const loadData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    pagination.total = 50
  }, 500)
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadData()
  ElMessage.success('搜索完成')
}

const handleReset = () => {
  searchForm.keyword = ''
  searchForm.categoryId = undefined
  pagination.pageNum = 1
  loadData()
}

const handleAdd = () => {
  ElMessage.info('添加音乐功能')
}

const handleEdit = (row) => {
  ElMessage.info(`编辑音乐: ${row.title}`)
}

const handleToggleStatus = (row) => {
  const action = row.status === 1 ? '下架' : '上架'
  ElMessageBox.confirm(`确定要${action}该音乐吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.success(`${action}成功`)
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该音乐吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = musicList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      musicList.value.splice(index, 1)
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
.admin-music-page {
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
