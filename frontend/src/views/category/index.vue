<template>
  <div class="category-page">
    <h1 class="page-title">音乐分类</h1>
    
    <div class="category-grid">
      <div
        v-for="category in categories"
        :key="category.id"
        class="category-card"
        @click="goToCategory(category.id)"
      >
        <div class="category-cover">
          <img :src="category.cover || `https://picsum.photos/200/200?random=${category.id}`" :alt="category.name" />
        </div>
        <div class="category-name">{{ category.name }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAllCategories } from '@/api/category'

const router = useRouter()

const categories = ref([
  { id: 1, name: '流行音乐' },
  { id: 2, name: '摇滚音乐' },
  { id: 3, name: '古风音乐' },
  { id: 4, name: '电子音乐' },
  { id: 5, name: '民谣音乐' },
  { id: 6, name: '古典音乐' },
  { id: 7, name: '说唱音乐' },
  { id: 8, name: '轻音乐' },
])

const loadCategories = async () => {
  try {
    const res = await getAllCategories()
    if (res.data && res.data.length > 0) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const goToCategory = (id) => {
  router.push(`/category/${id}`)
}

onMounted(() => {
  loadCategories()
})
</script>

<style lang="scss" scoped>
.category-page {
  min-height: 100%;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 24px;
}

.category-card {
  cursor: pointer;
  text-align: center;
  transition: transform 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    
    .category-cover img {
      transform: scale(1.1);
    }
  }
}

.category-cover {
  width: 100%;
  padding-top: 100%;
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  
  img {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s;
  }
}

.category-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}
</style>
