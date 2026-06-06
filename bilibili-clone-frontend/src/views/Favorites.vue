<template>
  <div class="favorites-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>我的收藏</h1>
    </div>
    
    <!-- 内容区域 -->
    <div class="content-section">
      <!-- 加载状态 -->
      <div v-if="isLoading" class="loading">
        <el-skeleton :rows="10" animated />
      </div>
      
      <!-- 错误状态 -->
      <div v-else-if="error" class="error-message">
        {{ error }}
      </div>
      
      <!-- 视频列表 -->
      <div v-else-if="favoritedVideos.length > 0" class="videos-grid">
        <div 
          v-for="video in favoritedVideos" 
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
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-empty description="暂无收藏的视频" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElSkeleton, ElEmpty } from 'element-plus'
import { useVideoStore } from '../store/video'
import { useUserStore } from '../store/user'

const router = useRouter()
const videoStore = useVideoStore()
const userStore = useUserStore()

// 视频列表和状态
const favoritedVideos = ref([])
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

// 获取用户收藏的视频列表
const fetchFavoritedVideos = async () => {
  if (!userStore.isAuthenticated || !userStore.currentUser) {
    error.value = '请先登录'
    return
  }
  
  isLoading.value = true
  error.value = null
  
  try {
    const videos = await videoStore.fetchFavoritedVideos(userStore.currentUser.id)
    favoritedVideos.value = videos
  } catch (err) {
    error.value = '获取收藏视频失败'
    console.error(err)
  } finally {
    isLoading.value = false
  }
}

// 组件挂载时获取收藏视频
onMounted(() => {
  fetchFavoritedVideos()
})
</script>

<style scoped>
.favorites-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 页面标题 */
.page-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.page-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: #333;
}

/* 内容区域 */
.content-section {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 24px;
}

/* 加载状态 */
.loading {
  padding: 20px 0;
}

/* 错误状态 */
.error-message {
  color: #f56c6c;
  padding: 20px;
  text-align: center;
  background-color: #fef0f0;
  border-radius: 8px;
  margin-bottom: 16px;
}

/* 视频网格 */
.videos-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

/* 视频卡片 */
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

/* 视频封面 */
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

/* 视频信息 */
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
  font-size: 13px;
  color: #909399;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
  text-align: center;
}
</style>