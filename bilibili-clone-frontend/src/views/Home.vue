<template>
  <div class="home-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>{{ categoryName }}</h1>
    </div>
    
    <!-- 视频列表 -->
    <div v-if="isLoading" class="loading">
      <el-skeleton :rows="10" animated />
    </div>
    
    <div v-else-if="error" class="error-message">
      {{ error }}
    </div>
    
    <div v-else class="video-list">
      <div 
        v-for="video in recommendedVideos" 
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
    
    <!-- 分页控件 -->
    <div v-if="!isLoading && !error && recommendedVideos.length > 0" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 15, 20]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total" 
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 空状态 -->
    <div v-if="!isLoading && !error && recommendedVideos.length === 0" class="empty-state">
      <p>暂无推荐视频</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useVideoStore } from '../store/video'
import { ElSkeleton, ElPagination } from 'element-plus'

const router = useRouter()
const route = useRoute()
const videoStore = useVideoStore()

// 分类ID，从路由参数获取
const categoryId = ref(route.query.categoryId || '')
const categoryName = ref('推荐视频')

// 分页相关变量
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 从store获取状态
const recommendedVideos = ref([])
const isLoading = computed(() => videoStore.isLoading)
const error = computed(() => videoStore.error)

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

// 获取视频列表
const fetchVideos = async () => {
  try {
    let result
    if (categoryId.value) {
      // 根据分类ID获取视频
      result = await videoStore.fetchVideosByCategory(categoryId.value, currentPage.value, pageSize.value)
      // 设置分类名称
      const categoryMap = {
        '1': '动画',
        '2': '番剧',
        '3': '国创',
        '4': '音乐',
        '5': '舞蹈',
        '6': '游戏',
        '7': '科技'
      }
      categoryName.value = categoryMap[categoryId.value] || '推荐视频'
    } else {
      // 获取推荐视频
      result = await videoStore.fetchRecommendedVideos(currentPage.value, pageSize.value)
      categoryName.value = '推荐视频'
    }
    // 正确处理后端返回的分页数据结构
    recommendedVideos.value = result.records || result
    // 从后端获取真实总条数
    total.value = result.total || 0
  } catch (err) {
    console.error('获取视频失败:', err)
  }
}

// 处理页码变化
const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchVideos()
}

// 处理每页条数变化
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchVideos()
}

// 监听分类ID变化，重新获取视频列表
watch(
  () => route.query.categoryId,
  (newCategoryId) => {
    categoryId.value = newCategoryId || ''
    // 重置页码
    currentPage.value = 1
    fetchVideos()
  }
)

// 组件挂载时获取数据
onMounted(() => {
  fetchVideos()
})
</script>

<style scoped>
.home-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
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

.video-list {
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

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 分页控件样式 */
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
  background-color: white;
  padding: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}
</style>