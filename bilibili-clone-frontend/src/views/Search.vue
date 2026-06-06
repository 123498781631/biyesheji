<template>
  <div class="search-container">
    <!-- 搜索结果标题 -->
    <div class="search-header">
      <h1>搜索结果："{{ keyword }}"</h1>
      <p class="search-count">共找到 {{ searchResults.length }} 个视频</p>
    </div>
    
    <!-- 搜索结果列表 -->
    <div v-if="isLoading" class="loading">
      <el-skeleton :rows="10" animated />
    </div>
    
    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>
    
    <div v-else-if="searchResults.length > 0" class="search-results">
      <div 
        v-for="video in searchResults" 
        :key="video.id" 
        class="video-card"
        @click="goToVideoDetail(video.id)"
      >
        <div class="video-cover">
          <img 
            :src="video.coverUrl || 'https://picsum.photos/320/180'" 
            :alt="video.title"
            class="cover-image"
          >
          <div class="video-duration">{{ formatDuration(video.duration) }}</div>
        </div>
        
        <div class="video-info">
          <h3 class="video-title">{{ video.title }}</h3>
          
          <div class="video-meta">
            <span class="meta-item view-count">{{ formatNumber(video.viewCount) }} 播放</span>
            <span class="meta-item like-count">{{ formatNumber(video.likeCount) }} 点赞</span>
            <span class="meta-item comment-count">{{ formatNumber(video.commentCount) }} 评论</span>
          </div>
          
          <div class="video-uploader">
            <div class="uploader-avatar">{{ video.userId?.toString().charAt(0) || 'U' }}</div>
            <span class="uploader-name">用户{{ video.userId }}</span>
            <span class="upload-time">{{ formatDate(video.createdAt) }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 搜索结果为空 -->
    <div v-else class="empty-results">
      <el-empty description="暂无搜索结果" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElSkeleton, ElEmpty } from 'element-plus'
import { useVideoStore } from '../store/video'

const route = useRoute()
const router = useRouter()
const videoStore = useVideoStore()

// 搜索关键词
const keyword = computed(() => route.query.keyword || '')

// 搜索结果
const searchResults = ref([])
const isLoading = ref(false)
const error = ref(null)

// 跳转到视频详情页
const goToVideoDetail = (id) => {
  router.push({ name: 'VideoDetail', params: { id } })
}

// 格式化播放量、点赞数等数字
const formatNumber = (num) => {
  if (num < 10000) {
    return num.toString()
  } else if (num < 100000000) {
    return (num / 10000).toFixed(1) + '万'
  } else {
    return (num / 100000000).toFixed(1) + '亿'
  }
}

// 格式化视频时长
const formatDuration = (seconds) => {
  if (!seconds || seconds === 0) return '00:00'
  
  const minutes = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date
  
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const minutes = Math.floor(diff / (1000 * 60))
  
  if (days > 0) return `${days}天前`
  if (hours > 0) return `${hours}小时前`
  if (minutes > 0) return `${minutes}分钟前`
  return '刚刚'
}

// 搜索视频
const searchVideos = async () => {
  if (!keyword.value.trim()) {
    searchResults.value = []
    return
  }
  
  isLoading.value = true
  error.value = null
  
  try {
    const results = await videoStore.searchVideos(keyword.value)
    searchResults.value = results
  } catch (err) {
    error.value = '搜索视频失败'
    console.error(err)
  } finally {
    isLoading.value = false
  }
}

// 监听关键词变化，重新搜索
watch(
  () => keyword.value,
  () => {
    searchVideos()
  },
  { immediate: true }
)

// 组件挂载时搜索
onMounted(() => {
  searchVideos()
})
</script>

<style scoped>
.search-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.search-header {
  margin-bottom: 20px;
  padding: 20px 0;
  border-bottom: 1px solid #e5e7eb;
}

.search-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.search-count {
  font-size: 14px;
  color: #909399;
}

.loading {
  padding: 20px 0;
}

.error-message {
  color: #f56c6c;
  padding: 20px;
  text-align: center;
  background-color: #fef0f0;
  border-radius: 8px;
}

.search-results {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  padding: 20px 0;
}

.video-card {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.video-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.video-cover {
  position: relative;
  width: 100%;
  padding-top: 56.25%; /* 16:9 比例 */
  overflow: hidden;
}

.cover-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.video-card:hover .cover-image {
  transform: scale(1.05);
}

.video-duration {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

.video-info {
  padding: 12px;
}

.video-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.video-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 13px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
}

.video-uploader {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #909399;
}

.uploader-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #fb7299;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 500;
}

.uploader-name {
  color: #606266;
  font-weight: 500;
}

.upload-time {
  margin-left: auto;
}

.empty-results {
  text-align: center;
  padding: 60px 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  margin-top: 20px;
}
</style>