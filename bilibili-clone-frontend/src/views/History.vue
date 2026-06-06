<template>
  <div class="history-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>观看历史</h1>
    </div>
    
    <!-- 时间筛选器 -->
    <div class="filter-section">
      <div class="filter-header">
        <h3>时间筛选</h3>
        <div class="time-range-buttons">
          <el-button 
            type="primary" 
            :plain="selectedTimeRange !== 'today'" 
            @click="setTimeRange('today')"
          >
            今天
          </el-button>
          <el-button 
            type="primary" 
            :plain="selectedTimeRange !== 'week'" 
            @click="setTimeRange('week')"
          >
            近7天
          </el-button>
          <el-button 
            type="primary" 
            :plain="selectedTimeRange !== 'month'" 
            @click="setTimeRange('month')"
          >
            近30天
          </el-button>
          <el-button 
            type="primary" 
            :plain="selectedTimeRange !== 'custom'" 
            @click="selectedTimeRange = 'custom'"
          >
            自定义
          </el-button>
        </div>
      </div>
      
      <!-- 自定义时间范围选择器 -->
      <div v-if="selectedTimeRange === 'custom'" class="custom-time-range">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="handleDateRangeChange"
          format="YYYY-MM-DD HH:mm:ss"
          value-format="YYYY-MM-DD HH:mm:ss"
        >
        </el-date-picker>
      </div>
      
      <!-- 当前筛选条件 -->
      <div class="current-filter" v-if="currentFilterText">
        当前筛选：{{ currentFilterText }}
        <el-button type="text" @click="resetFilter">清除筛选</el-button>
      </div>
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
      
      <!-- 历史记录列表 -->
      <div v-else-if="watchHistory.length > 0" class="history-list">
        <div 
          v-for="item in watchHistory" 
          :key="item.id"
          class="history-item"
          @click="goToVideoDetail(item.videoId)"
        >
          <div class="video-cover">
            <img 
              :src="item.video?.coverUrl || 'https://picsum.photos/320/180'" 
              :alt="item.video?.title"
              class="cover-image"
            >
            <div class="video-duration">{{ formatDuration(item.video?.duration) }}</div>
            <div class="watch-progress-bar">
              <div class="progress" :style="{ width: getProgressPercentage(item) + '%' }"></div>
            </div>
            <div class="watch-progress-text">{{ formatDuration(item.watchProgress) }}</div>
          </div>
          
          <div class="video-info">
            <h3 class="video-title">{{ item.video?.title }}</h3>
            
            <div class="video-meta">
              <span class="meta-item view-count">{{ formatNumber(item.video?.viewCount) }} 播放</span>
              <span class="meta-item watch-time">观看于 {{ formatHistoryTime(item.lastWatchTime) }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-empty description="暂无观看历史记录" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElSkeleton, ElEmpty, ElButton, ElDatePicker } from 'element-plus'
import { useVideoStore } from '../store/video'
import { useUserStore } from '../store/user'

const router = useRouter()
const videoStore = useVideoStore()
const userStore = useUserStore()

// 历史记录列表和状态
const watchHistory = ref([])
const isLoading = ref(false)
const error = ref(null)

// 时间范围筛选
const selectedTimeRange = ref('week') // 默认近7天
const dateRange = ref([]) // 自定义时间范围
const startTime = ref('')
const endTime = ref('')

// 当前筛选条件文本
const currentFilterText = computed(() => {
  if (selectedTimeRange.value === 'today') {
    return '今天'
  } else if (selectedTimeRange.value === 'week') {
    return '近7天'
  } else if (selectedTimeRange.value === 'month') {
    return '近30天'
  } else if (selectedTimeRange.value === 'custom' && dateRange.value.length === 2) {
    return `${dateRange.value[0]} 至 ${dateRange.value[1]}`
  }
  return ''
})

// 设置时间范围
const setTimeRange = (range) => {
  selectedTimeRange.value = range
  const now = new Date()
  
  // 格式化日期为东八区时间，格式：yyyy-MM-dd HH:mm:ss
  const formatDate = (date) => {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    const seconds = String(date.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
  }
  
  if (range === 'today') {
    // 今天
    const todayStart = new Date(now.getFullYear(), now.getMonth(), now.getDate())
    startTime.value = formatDate(todayStart)
    endTime.value = formatDate(now)
  } else if (range === 'week') {
    // 近7天
    const sevenDaysAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000)
    startTime.value = formatDate(sevenDaysAgo)
    endTime.value = formatDate(now)
  } else if (range === 'month') {
    // 近30天
    const thirtyDaysAgo = new Date(now.getTime() - 30 * 24 * 60 * 60 * 1000)
    startTime.value = formatDate(thirtyDaysAgo)
    endTime.value = formatDate(now)
  }
  
  // 获取观看历史
  fetchWatchHistory()
}

// 处理自定义日期范围变化
const handleDateRangeChange = () => {
  if (dateRange.value.length === 2) {
    startTime.value = dateRange.value[0]
    endTime.value = dateRange.value[1]
    fetchWatchHistory()
  }
}

// 重置筛选条件
const resetFilter = () => {
  selectedTimeRange.value = 'week'
  dateRange.value = []
  startTime.value = ''
  endTime.value = ''
  setTimeRange('week') // 重置为默认近7天
}

// 跳转到视频详情页
const goToVideoDetail = (videoId) => {
  router.push({ name: 'VideoDetail', params: { id: videoId } })
}

// 格式化播放量、点赞数等数字
const formatNumber = (num) => {
  if (!num) return '0'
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

// 格式化历史记录时间
const formatHistoryTime = (dateString) => {
  if (!dateString) return ''
  
  const date = new Date(dateString)
  const now = new Date()
  const diffTime = Math.abs(now - date)
  const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    // 今天
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    // 昨天
    return `昨天 ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else if (diffDays < 7) {
    // 近7天
    return `${diffDays}天前 ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else {
    // 更早
    return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
  }
}

// 获取观看进度百分比
const getProgressPercentage = (historyItem) => {
  if (!historyItem.video?.duration || historyItem.video.duration === 0) return 0
  return Math.min(Math.round((historyItem.watchProgress / historyItem.video.duration) * 100), 100)
}

// 获取用户观看历史
const fetchWatchHistory = async () => {
  if (!userStore.isAuthenticated || !userStore.currentUser) {
    error.value = '请先登录'
    return
  }
  
  isLoading.value = true
  error.value = null
  
  try {
    const history = await videoStore.fetchWatchHistory(
      userStore.currentUser.id,
      1, // 页码
      20, // 每页数量
      startTime.value,
      endTime.value
    )
    watchHistory.value = history
  } catch (err) {
    error.value = '获取观看历史失败'
    console.error(err)
  } finally {
    isLoading.value = false
  }
}

// 组件挂载时获取观看历史
onMounted(() => {
  setTimeRange(selectedTimeRange.value)
})
</script>

<style scoped>
.history-container {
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

/* 筛选区域 */
.filter-section {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 24px;
  margin-bottom: 24px;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.filter-header h3 {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0;
}

/* 时间范围按钮 */
.time-range-buttons {
  display: flex;
  gap: 12px;
}

/* 自定义时间范围 */
.custom-time-range {
  margin-top: 16px;
}

/* 当前筛选条件 */
.current-filter {
  margin-top: 16px;
  font-size: 14px;
  color: #606266;
  display: flex;
  align-items: center;
  gap: 12px;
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

/* 历史记录列表 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 历史记录项 */
.history-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  transition: all 0.2s ease;
  cursor: pointer;
}

.history-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

/* 视频封面 */
.video-cover {
  position: relative;
  width: 320px;
  height: 180px;
  flex-shrink: 0;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f0f0f0;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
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
  z-index: 10;
}

/* 观看进度条 */
.watch-progress-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 10;
}

.progress {
  height: 100%;
  background-color: #fb7299;
  transition: width 0.3s ease;
}

/* 观看进度文本 */
.watch-progress-text {
  position: absolute;
  bottom: 8px;
  left: 8px;
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
  z-index: 10;
}

/* 视频信息 */
.video-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.video-title {
  font-size: 18px;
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
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
  color: #909399;
}

/* 空状态 */
.empty-state {
  padding: 60px 0;
  text-align: center;
}
</style>