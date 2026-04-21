<template>
  <div class="admin-comment-page">
    <div class="page-header">
      <h1 class="page-title">评论管理</h1>
    </div>
    
    <div class="search-section">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="请输入评论内容"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="评论类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 120px">
            <el-option label="全部" value="" />
            <el-option label="音乐评论" :value="0" />
            <el-option label="歌单评论" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="table-section">
      <el-table :data="commentList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="#" width="60" align="center" />
        <el-table-column label="评论者" width="150">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar
                :size="32"
                :src="row.userAvatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'"
              />
              <span class="username">{{ row.userName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评论类型" prop="type" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.type === 0 ? 'primary' : 'success'" size="small">
              {{ row.type === 0 ? '音乐评论' : '歌单评论' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评论对象" prop="targetName" min-width="150" />
        <el-table-column label="评论内容" prop="content" min-width="250">
          <template #default="{ row }">
            <div class="content-cell">
              {{ row.content }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="点赞数" prop="likeCount" width="80" align="center" />
        <el-table-column label="状态" prop="status" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评论时间" prop="createTime" width="180" align="center" />
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看详情</el-button>
            <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleHide(row)">隐藏</el-button>
            <el-button v-else type="success" link size="small" @click="handleShow(row)">显示</el-button>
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
import { Search, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)

const searchForm = reactive({
  keyword: '',
  type: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const commentList = ref([
  { id: 1, userName: '用户A', userAvatar: '', type: 0, targetName: '歌曲名称1', content: '这首歌很好听，旋律优美，歌词也很有深意，推荐大家去听一下！', likeCount: 128, status: 1, createTime: '2024-01-15 10:30:00' },
  { id: 2, userName: '用户B', userAvatar: '', type: 0, targetName: '歌曲名称2', content: '一般般吧，不太喜欢这种风格。', likeCount: 5, status: 1, createTime: '2024-01-14 15:20:00' },
  { id: 3, userName: '用户C', userAvatar: '', type: 1, targetName: '推荐歌单示例1', content: '这个歌单很棒，收藏了很多我喜欢的歌曲，感谢分享！', likeCount: 256, status: 1, createTime: '2024-01-13 08:45:00' },
  { id: 4, userName: '用户D', userAvatar: '', type: 0, targetName: '歌曲名称3', content: '经典老歌，百听不厌，满满的回忆！', likeCount: 512, status: 1, createTime: '2024-01-12 12:00:00' },
  { id: 5, userName: '用户E', userAvatar: '', type: 1, targetName: '热门歌曲精选', content: '歌单里的歌都很好听，希望能持续更新。', likeCount: 64, status: 0, createTime: '2024-01-11 09:15:00' },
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
  searchForm.type = undefined
  pagination.pageNum = 1
  loadData()
}

const handleView = (row) => {
  ElMessage.info('查看评论详情')
}

const handleHide = (row) => {
  ElMessageBox.confirm('确定要隐藏该评论吗？隐藏后将不会在前台显示。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 0
    ElMessage.success('已隐藏')
  }).catch(() => {})
}

const handleShow = (row) => {
  ElMessageBox.confirm('确定要显示该评论吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 1
    ElMessage.success('已显示')
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该评论吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = commentList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      commentList.value.splice(index, 1)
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
.admin-comment-page {
  min-height: 100%;
}

.page-header {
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

.user-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .username {
    font-size: 14px;
    color: #333;
  }
}

.content-cell {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.pagination-section {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
