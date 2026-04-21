<template>
  <div class="main-layout">
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/home')">
          <el-icon :size="32" color="#ec4141"><Music /></el-icon>
          <span class="logo-text">鑫酷音乐</span>
        </div>
        
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索音乐、歌手、专辑"
            prefix-icon="Search"
            @keyup.enter="handleSearch"
            @focus="showSearch = true"
          >
            <template #append>
              <el-button @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
        
        <div class="header-right">
          <template v-if="userStore.isLoggedIn">
            <div class="user-info" @click="goToUserCenter">
              <el-avatar :size="32" :src="userStore.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
              <span class="username">{{ userStore.nickname || userStore.username }}</span>
            </div>
            <el-button type="text" @click="goToAdmin" v-if="userStore.isAdmin">
              <el-icon><Setting /></el-icon>
              管理后台
            </el-button>
            <el-button type="text" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出
            </el-button>
          </template>
          <template v-else>
            <el-button type="text" @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </header>
    
    <nav class="nav">
      <div class="nav-content">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          active-class="active"
        >
          {{ item.name }}
        </router-link>
      </div>
    </nav>
    
    <main class="main-content">
      <router-view />
    </main>
    
    <footer class="footer">
      <div class="footer-content">
        <p>© 2024 鑫酷音乐 版权所有</p>
        <p>让音乐点亮生活</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Music, Search, Setting, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const showSearch = ref(false)

const navItems = [
  { name: '首页', path: '/home' },
  { name: '歌单广场', path: '/songlist' },
  { name: '音乐分类', path: '/category' }
]

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/search',
      query: { keyword: searchKeyword.value.trim() }
    })
  }
}

const goToUserCenter = () => {
  router.push('/user')
}

const goToAdmin = () => {
  router.push('/admin/dashboard')
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/home')
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #ec4141 0%, #ff6b6b 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(236, 65, 65, 0.3);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.logo-text {
  font-size: 20px;
  font-weight: 600;
}

.search-box {
  flex: 0 0 400px;
  
  :deep(.el-input__wrapper) {
    background: rgba(255, 255, 255, 0.2);
    box-shadow: none;
  }
  
  :deep(.el-input__inner) {
    color: #fff;
    &::placeholder {
      color: rgba(255, 255, 255, 0.7);
    }
  }
  
  :deep(.el-input-group__append) {
    background: rgba(255, 255, 255, 0.2);
    border: none;
    
    .el-button {
      background: transparent;
      border: none;
      color: #fff;
      &:hover {
        background: rgba(255, 255, 255, 0.1);
      }
    }
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 20px;
  transition: background 0.3s;
  
  &:hover {
    background: rgba(255, 255, 255, 0.1);
  }
}

.username {
  font-size: 14px;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav {
  background: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.nav-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  height: 50px;
  display: flex;
  align-items: center;
  gap: 40px;
}

.nav-item {
  font-size: 15px;
  color: #666;
  padding: 8px 0;
  position: relative;
  transition: color 0.3s;
  
  &:hover,
  &.active {
    color: #ec4141;
  }
  
  &.active::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 30px;
    height: 2px;
    background: #ec4141;
    border-radius: 1px;
  }
}

.main-content {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
}

.footer {
  background: #333;
  color: #999;
  padding: 30px 0;
  text-align: center;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  
  p {
    margin-bottom: 8px;
    font-size: 13px;
    
    &:last-child {
      margin-bottom: 0;
    }
  }
}
</style>
