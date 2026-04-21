<template>
  <div class="admin-category-page">
    <div class="page-header">
      <h1 class="page-title">分类管理</h1>
      <el-button type="primary" :icon="Plus" @click="handleAdd">添加分类</el-button>
    </div>
    
    <div class="table-section">
      <el-table :data="categoryList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column label="分类图标" width="100" align="center">
          <template #default="{ row }">
            <el-avatar
              :size="40"
              :src="row.icon || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
            />
          </template>
        </el-table-column>
        <el-table-column label="分类名称" prop="name" min-width="150" />
        <el-table-column label="排序" prop="sort" width="100" align="center" />
        <el-table-column label="音乐数量" prop="musicCount" width="120" align="center" />
        <el-table-column label="状态" prop="status" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime" width="180" align="center" />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link size="small" @click="handleMoveUp(row)" :disabled="row.sort === 1">上移</el-button>
            <el-button type="warning" link size="small" @click="handleMoveDown(row)" :disabled="row.sort === totalCategories">下移</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)

const categoryList = ref([
  { id: 1, name: '流行', icon: '', sort: 1, musicCount: 128, status: 1, createTime: '2024-01-01 00:00:00' },
  { id: 2, name: '摇滚', icon: '', sort: 2, musicCount: 86, status: 1, createTime: '2024-01-01 00:00:00' },
  { id: 3, name: '民谣', icon: '', sort: 3, musicCount: 64, status: 1, createTime: '2024-01-01 00:00:00' },
  { id: 4, name: '电子', icon: '', sort: 4, musicCount: 52, status: 1, createTime: '2024-01-01 00:00:00' },
  { id: 5, name: '古典', icon: '', sort: 5, musicCount: 38, status: 1, createTime: '2024-01-01 00:00:00' },
  { id: 6, name: '爵士', icon: '', sort: 6, musicCount: 25, status: 0, createTime: '2024-01-01 00:00:00' },
])

const totalCategories = computed(() => categoryList.value.length)

const loadData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

const handleAdd = () => {
  ElMessage.info('添加分类功能')
}

const handleEdit = (row) => {
  ElMessage.info(`编辑分类: ${row.name}`)
}

const handleMoveUp = (row) => {
  const currentIndex = categoryList.value.findIndex(item => item.id === row.id)
  if (currentIndex > 0) {
    const prevItem = categoryList.value[currentIndex - 1]
    const currentSort = row.sort
    row.sort = prevItem.sort
    prevItem.sort = currentSort
    categoryList.value.splice(currentIndex, 1)
    categoryList.value.splice(currentIndex - 1, 0, row)
    ElMessage.success('上移成功')
  }
}

const handleMoveDown = (row) => {
  const currentIndex = categoryList.value.findIndex(item => item.id === row.id)
  if (currentIndex < categoryList.value.length - 1) {
    const nextItem = categoryList.value[currentIndex + 1]
    const currentSort = row.sort
    row.sort = nextItem.sort
    nextItem.sort = currentSort
    categoryList.value.splice(currentIndex, 1)
    categoryList.value.splice(currentIndex + 1, 0, row)
    ElMessage.success('下移成功')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除分类"${row.name}"吗？此操作不可恢复！`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = categoryList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      categoryList.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.admin-category-page {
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

.table-section {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}
</style>
