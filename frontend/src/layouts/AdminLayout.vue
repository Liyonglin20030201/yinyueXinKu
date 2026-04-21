<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <div class="logo">
        <el-icon :size="28" color="#ec4141"><Music /></el-icon>
        <span class="logo-text">鑫酷音乐</span>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#ec4141"
        router
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>控制台</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/music">
          <el-icon><VideoPlay /></el-icon>
          <span>音乐管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/songlist">
          <el-icon><List /></el-icon>
          <span>歌单管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/comment">
          <el-icon><ChatDotRound /></el-icon>
          <span>评论管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/category">
          <el-icon><Grid /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        
        <el-menu-item index="/admin/banner">
          <el-icon><Picture /></el-icon>
          <span>轮播图管理</span>
        </el-menu-item>
      </el-menu>
    </aside>
    
    <div class="main-container">
      <header class="header">
        <div class="header-left">
          <router-link to="/home" class="go-front">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回前台</span>
          </router-link>
        </div>
        
        <div class="header-right">
          <div class="user-info">
            <el-avatar :size="32" :src="userStore.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
            <span class="username">{{ userStore.nickname || userStore.username }}</span>
          </div>
          <el-button type="text" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </header>
      
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Music, DataLine, VideoPlay, List, User, ChatDotRound, Grid, Picture, ArrowLeft, SwitchButton } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/admin/login')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 210px;
  background: #304156;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid #3a4a5f;
  
  .logo-text {
    color: #fff;
    font-size: 18px;
    font-weight: 600;
  }
}

.sidebar-menu {
  border-right: none;
  
  .el-menu-item {
    height: 50px;
    line-height: 50px;
    
    &:hover {
      background-color: #263445;
    }
  }
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.header-left {
  .go-front {
    display: flex;
    align-items: center;
    gap: 6px;
    color: #666;
    font-size: 14px;
    transition: color 0.3s;
    
    &:hover {
      color: #ec4141;
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  
  .username {
    font-size: 14px;
    color: #333;
  }
}

.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}
</style>
