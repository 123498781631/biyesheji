<template>
  <div class="user-profile-container">
    <!-- 用户信息头部 -->
    <div v-if="isLoading" class="loading">
      <el-skeleton :rows="10" animated />
    </div>
    
    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>
    
    <div v-else class="profile-content">
      <!-- 用户基本信息 -->
      <div class="user-header">
        <div class="user-avatar-large">
          <span>{{ userInfo?.username?.charAt(0) || 'U' }}</span>
        </div>
        
        <div class="user-info">
          <h1 class="username">{{ userInfo?.username || '未知用户' }}</h1>
          <p class="user-meta">
            <span class="meta-item">用户ID: {{ userInfo?.id }}</span>
            <span class="meta-item">注册时间: {{ formatDate(userInfo?.createdAt) }}</span>
          </p>
          
          <div class="user-stats">
            <div class="stat">
              <span class="stat-label">视频</span>
              <span class="stat-value">{{ userVideos.length }}</span>
            </div>
            <div class="stat">
              <span class="stat-label">关注</span>
              <span class="stat-value">0</span>
            </div>
            <div class="stat">
              <span class="stat-label">粉丝</span>
              <span class="stat-value">0</span>
            </div>
          </div>
        </div>
        
        <div class="user-actions">
          <el-button type="primary" class="follow-button">关注</el-button>
        </div>
      </div>
      
      <!-- 用户视频列表 -->
      <div class="user-videos-section">
        <h2 class="section-title">发布的视频</h2>
        
        <div v-if="userVideos.length > 0" class="user-videos">
          <div 
            v-for="video in userVideos" 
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
        
        <div v-else class="empty-videos">
          <el-empty description="暂无发布的视频" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElSkeleton, ElEmpty, ElButton } from 'element-plus'
import { useVideoStore } from '../store/video'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const videoStore = useVideoStore()
const userStore = useUserStore()

// 用户ID
const userId = computed(() => parseInt(route.params.id))

// 用户信息和视频列表
const userInfo = ref(null)
const userVideos = ref([])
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
  return date.toLocaleDateString('zh-CN')
}

// 获取用户信息和视频列表
const fetchUserInfoAndVideos = async () => {
  if (isNaN(userId.value)) {
    error.value = '无效的用户ID'
    return
  }
  
  isLoading.value = true
  error.value = null
  
  try {
    // 获取用户信息
    const userData = await userStore.getUserInfo(userId.value)
    userInfo.value = userData
    
    // 获取用户视频列表
    const videos = await videoStore.fetchUserVideos(userId.value)
    userVideos.value = videos
  } catch (err) {
    error.value = '获取用户信息失败'
    console.error(err)
  } finally {
    isLoading.value = false
  }
}

// 监听用户ID变化，重新获取信息
watch(
  () => userId.value,
  () => {
    fetchUserInfoAndVideos()
  },
  { immediate: true }
)

// 组件挂载时获取数据
onMounted(() => {
  fetchUserInfoAndVideos()
})
</script>

<style scoped>
.user-profile-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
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

.profile-content {
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.user-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 30px;
  border-bottom: 1px solid #e5e7eb;
  background-color: #fafafa;
}

.user-avatar-large {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background-color: #fb7299;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 50px;
  font-weight: 600;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
  min-width: 0;
}

.username {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.user-meta {
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
}

.user-meta .meta-item {
  margin-right: 24px;
}

.user-stats {
  display: flex;
  gap: 40px;
}

.stat {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.user-actions {
  display: flex;
  gap: 12px;
}

.follow-button {
  min-width: 100px;
  background-color: #fb7299;
  border: none;
}

.follow-button:hover {
  background-color: #f56589;
}

.user-videos-section {
  padding: 30px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
}

.user-videos {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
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
  font-size: 13px;
  color: #909399;
}

.empty-videos {
  padding: 40px 0;
  text-align: center;
}
</style>