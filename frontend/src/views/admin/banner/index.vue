<template>
  <div class="admin-banner-page">
    <div class="page-header">
      <h1 class="page-title">轮播图管理</h1>
      <el-button type="primary" :icon="Plus" @click="handleAdd">添加轮播图</el-button>
    </div>
    
    <div class="table-section">
      <el-table :data="bannerList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column label="图片" width="200" align="center">
          <template #default="{ row }">
            <el-image
              :src="row.image || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
              :preview-src-list="[row.image || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png']"
              fit="cover"
              class="banner-image"
            />
          </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" min-width="180" />
        <el-table-column label="跳转链接" prop="linkUrl" min-width="200">
          <template #default="{ row }">
            <span v-if="row.linkUrl">{{ row.linkUrl }}</span>
            <span v-else class="no-link">无跳转</span>
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sort" width="80" align="center" />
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
            <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleDisable(row)">禁用</el-button>
            <el-button v-else type="success" link size="small" @click="handleEnable(row)">启用</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <div class="tips-section">
      <el-alert
        title="轮播图规范"
        type="info"
        :closable="false"
        show-icon
      >
        <template #default>
          <ul class="tips-list">
            <li>建议图片尺寸：1920 x 500 像素（宽 x 高）</li>
            <li>支持的图片格式：JPG、PNG、GIF</li>
            <li>排序数字越小，轮播图显示越靠前</li>
            <li>禁用的轮播图不会在前台显示</li>
          </ul>
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)

const bannerList = ref([
  { id: 1, title: '新歌首发 - 限时收听', image: '', linkUrl: '/songlist/1', sort: 1, status: 1, createTime: '2024-01-15 10:00:00' },
  { id: 2, title: '热门歌单推荐', image: '', linkUrl: '/songlist', sort: 2, status: 1, createTime: '2024-01-10 15:30:00' },
  { id: 3, title: '会员专属优惠活动', image: '', linkUrl: '', sort: 3, status: 0, createTime: '2024-01-05 09:00:00' },
  { id: 4, title: '年度精选歌单', image: '', linkUrl: '/songlist/2', sort: 4, status: 1, createTime: '2024-01-01 12:00:00' },
])

const loadData = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

const handleAdd = () => {
  ElMessage.info('添加轮播图功能')
}

const handleEdit = (row) => {
  ElMessage.info(`编辑轮播图: ${row.title}`)
}

const handleDisable = (row) => {
  ElMessageBox.confirm('确定要禁用该轮播图吗？禁用后将不会在前台显示。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 0
    ElMessage.success('已禁用')
  }).catch(() => {})
}

const handleEnable = (row) => {
  ElMessageBox.confirm('确定要启用该轮播图吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 1
    ElMessage.success('已启用')
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除轮播图"${row.title}"吗？此操作不可恢复！`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = bannerList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      bannerList.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.admin-banner-page {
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
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.banner-image {
  width: 160px;
  height: 50px;
  border-radius: 4px;
}

.no-link {
  color: #999;
  font-style: italic;
}

.tips-section {
  .tips-list {
    margin: 0;
    padding-left: 20px;
    
    li {
      font-size: 14px;
      color: #666;
      line-height: 2;
    }
  }
}
</style>
