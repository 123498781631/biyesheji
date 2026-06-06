<template>
  <div class="video-detail-container">
    <div class="video-content-wrapper">
      <!-- 视频播放区域 -->
      <div class="video-player-section">
        <div v-if="isLoading" class="loading">
          <el-skeleton :rows="1" animated />
        </div>
        
        <div v-else-if="error" class="error-message">
          {{ error }}
        </div>
        
        <div v-else-if="currentVideo" class="video-player">
          <!-- 视频播放器（使用HTML5 video标签实现基本播放功能） -->
          <div class="video-container">
            <video 
              ref="videoPlayer" 
              class="video-element"
              :poster="currentVideo.coverUrl || 'https://picsum.photos/1280/720'"
              controls 
              preload="metadata"
              @timeupdate="onVideoTimeUpdate"
            >
              <!-- 实际项目中可以添加多种格式的视频源 -->
              <source 
                :src="currentVideo.videoUrl || 'https://sample-videos.com/video123/mp4/720/big_buck_bunny_720p_1mb.mp4'" 
                type="video/mp4"
              >
              您的浏览器不支持HTML5视频播放。
            </video>
            
            <!-- 弹幕展示层 -->
            <div 
              class="danmu-container" 
              ref="danmuContainer"
              :style="danmuContainerStyle"
              v-show="danmuVisible"
              id="danmu-layer"
            ></div>
            
            <!-- 弹幕设置和控制按钮 -->
            <div class="danmu-controls">
              <el-switch 
                v-model="danmuVisible" 
                active-text="弹幕"
                inactive-text="弹幕"
                size="small"
              />
              <div class="danmu-settings">
                <el-popover
                  placement="top"
                  :width="200"
                  trigger="click"
                >
                  <template #reference>
                    <el-button type="text" size="small">设置</el-button>
                  </template>
                  <div class="danmu-settings-content">
                    <div class="setting-item">
                      <span>字体大小</span>
                      <el-slider 
                        v-model="danmuFontSize" 
                        :min="14" 
                        :max="32" 
                        :step="2"
                      />
                      <span>{{ danmuFontSize }}px</span>
                    </div>
                    <div class="setting-item">
                      <span>透明度</span>
                      <el-slider 
                        v-model="danmuOpacity" 
                        :min="0.1" 
                        :max="1" 
                        :step="0.1"
                      />
                      <span>{{ Math.round(danmuOpacity * 100) }}%</span>
                    </div>
                    <div class="setting-item">
                      <span>显示密度</span>
                      <el-slider 
                        v-model="danmuDensity" 
                        :min="1" 
                        :max="5" 
                        :step="1"
                      />
                      <span>{{ ['稀疏', '较疏', '适中', '较密', '密集'][danmuDensity - 1] }}</span>
                    </div>
                    <div class="setting-item">
                      <span>弹幕速度</span>
                      <el-slider 
                        v-model="danmuSpeed" 
                        :min="1" 
                        :max="5" 
                        :step="1"
                      />
                      <span>{{ ['极慢', '慢速', '适中', '快速', '极快'][danmuSpeed - 1] }}</span>
                    </div>
                    <div class="setting-item">
                      <el-checkbox v-model="danmuTop">顶部弹幕</el-checkbox>
                    </div>
                    <div class="setting-item">
                      <el-checkbox v-model="danmuBottom">底部弹幕</el-checkbox>
                    </div>
                    <div class="setting-item">
                      <el-checkbox v-model="danmuNormal">滚动弹幕</el-checkbox>
                    </div>
                  </div>
                </el-popover>
              </div>
            </div>
          </div>
          
          <!-- 弹幕输入框 -->
          <div class="danmu-input-section">
            <div class="danmu-input-wrapper">
              <input
                v-model="danmuContent"
                type="text"
                class="danmu-input"
                placeholder="发送弹幕..."
                maxlength="50"
                @keyup.enter="sendDanmu"
              />
              <div class="danmu-type-selector">
                <el-radio-group v-model="danmuType" size="small">
                  <el-radio :label="0">滚动</el-radio>
                  <el-radio :label="1">顶部</el-radio>
                  <el-radio :label="2">底部</el-radio>
                </el-radio-group>
              </div>
              <div class="danmu-color-picker-wrapper">
                <el-color-picker 
                  v-model="selectedDanmuColor" 
                  size="small"
                  show-alpha
                  @change="updateDanmuColor"
                />
              </div>
            </div>
            <button 
              class="danmu-send-btn"
              @click="sendDanmu"
              :disabled="!danmuContent.trim()"
            >
              发送
            </button>
          </div>
          
          <!-- 视频信息 -->
          <div class="video-info-section">
            <h1 class="video-title">{{ currentVideo.title }}</h1>
            
            <div class="video-stats">
            <span class="stat-item">
              {{ formatNumber(currentVideo.viewCount) }} 播放
            </span>
            <span class="stat-item like-item" @click="toggleLike">
              <i :class="['like-icon', { 'is-liked': isLiked }]"></i>
              {{ formatNumber(currentVideo.likeCount) }} 点赞
            </span>
            <span class="stat-item comment-item" @click="scrollToComments">
              <i class="comment-icon"></i>
              {{ formatNumber(currentVideo.commentCount) }} 评论
            </span>
            <span class="stat-item favorite-item" @click="toggleFavorite">
              <i :class="['favorite-icon', { 'is-favorited': isFavorited }]"></i>
              {{ formatNumber(currentVideo.favoriteCount) }} 收藏
            </span>
          </div>
            
            <!-- 视频描述 -->
            <div class="video-description">
              <p>{{ currentVideo.description || '暂无描述' }}</p>
            </div>
            
            <!-- 视频上传者信息 -->
            <div class="uploader-info">
              <div class="uploader-avatar" @click="showUploaderInfo">
                <span>{{ currentVideo.userId?.toString().charAt(0) || 'U' }}</span>
              </div>
              <div class="uploader-details" @click="showUploaderInfo">
                <h3 class="uploader-name">用户{{ currentVideo.userId }}</h3>
                <p class="upload-time">{{ formatDate(currentVideo.createdAt) }}</p>
              </div>
              <el-button 
                v-if="currentUser && currentUser.id !== currentVideo.userId" 
                :type="isFollowing ? 'default' : 'primary'" 
                class="follow-button"
                @click="toggleFollow"
              >
                {{ isFollowing ? '已关注' : '关注' }}
              </el-button>
            </div>
            
            <!-- 用户信息弹窗 -->
            <el-dialog v-model="showUserInfoDialog" title="用户信息" width="400px" center>
              <div v-if="uploaderInfo" class="user-info-content">
                <div class="user-info-header">
                  <div class="user-info-avatar">
                    <span>{{ uploaderInfo.username?.charAt(0) || 'U' }}</span>
                  </div>
                  <div class="user-info-details">
                    <h3>{{ uploaderInfo.nickname || uploaderInfo.username }}</h3>
                    <p class="user-info-username">@{{ uploaderInfo.username }}</p>
                  </div>
                </div>
                <div class="user-info-stats">
                  <div class="stat-item">
                    <span class="stat-value">{{ uploaderInfo.followerCount || 0 }}</span>
                    <span class="stat-label">粉丝</span>
                  </div>
                  <div class="stat-item">
                    <span class="stat-value">{{ uploaderInfo.followingCount || 0 }}</span>
                    <span class="stat-label">关注</span>
                  </div>
                  <div class="stat-item">
                    <span class="stat-value">{{ uploaderInfo.videoCount || 0 }}</span>
                    <span class="stat-label">视频</span>
                  </div>
                </div>
                <div class="user-info-bio" v-if="uploaderInfo.bio">
                  <p>{{ uploaderInfo.bio }}</p>
                </div>
              </div>
            </el-dialog>
          </div>
        </div>
      </div>
      
      <!-- 相关推荐视频 -->
      <div class="related-videos-section">
        <h2 class="section-title">相关推荐</h2>
        
        <div class="related-video-list">
          <div 
            v-for="video in relatedVideos" 
            :key="video.id" 
            class="related-video-item"
            @click="goToVideoDetail(video.id)"
          >
            <div class="related-video-cover">
              <img 
                :src="video.coverUrl || 'https://picsum.photos/160/90'" 
                :alt="video.title"
              >
              <div class="video-duration">{{ formatDuration(video.duration) }}</div>
            </div>
            <div class="related-video-info">
              <h4 class="related-video-title">{{ video.title }}</h4>
              <p class="related-video-meta">{{ formatNumber(video.viewCount) }} 播放</p>
            </div>
          </div>
        </div>
        
        <div v-if="relatedVideos.length === 0" class="empty-related-videos">
          <p>暂无相关推荐</p>
        </div>
      </div>
    </div>
    
    <!-- 弹幕和评论区 -->
    <div class="video-comments-section" v-if="commentsVisible">
      <div class="comments-container">
        <h2 class="section-title">评论 ({{ formatNumber(currentVideo?.commentCount || 0) }})</h2>
        
        <!-- 评论输入框 -->
        <div class="comment-input-section">
          <div class="user-avatar-small">
            <span>{{ currentUser?.username?.charAt(0) || 'U' }}</span>
          </div>
          <el-input
            v-model="commentContent"
            placeholder="发表你的看法..."
            type="textarea"
            :rows="2"
            show-word-limit
            maxlength="200"
          />
          <el-button 
            type="primary" 
            @click="submitComment"
            :disabled="!commentContent.trim()"
          >
            发送
          </el-button>
        </div>
        
        <!-- 评论列表 -->
<div class="comments-list">
  <div v-if="commentsLoading" class="loading-comments">
    <el-skeleton :rows="3" animated />
  </div>
  
  <div v-else-if="comments.length === 0" class="no-comments">
    <p>暂无评论，快来抢沙发吧！</p>
  </div>
  
  <div v-else>
    <div v-for="comment in comments" :key="comment.id" class="comment-item">
      <div class="comment-avatar">
        <span>{{ comment.userId?.toString().charAt(0) || 'U' }}</span>
      </div>
      <div class="comment-content">
        <div class="comment-header">
          <span class="comment-username">用户{{ comment.userId }}</span>
          <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
        </div>
        <p class="comment-text">{{ comment.content }}</p>
        <div class="comment-actions">
          <span class="action-item like-action" @click="toggleCommentLike(comment.id, comment)">
            <i :class="['like-icon', { 'is-liked': commentLikedStatus[comment.id] }]"></i>
            {{ comment.likeCount || 0 }} 点赞
          </span>
          <span class="action-item reply-action" @click="toggleReply(comment)">
            <i class="reply-icon"></i>
            回复
          </span>
          <span class="action-item view-replies-action" @click="toggleRepliesVisible(comment.id)">
            <i class="view-replies-icon"></i>
            {{ commentReplies[comment.id]?.length || 0 }} 回复
          </span>
        </div>
        
        <!-- 回复列表 -->
        <div v-if="commentReplies[comment.id] && commentReplies[comment.id].length > 0 && commentRepliesVisible[comment.id]" class="replies-list">
          <div v-for="reply in commentReplies[comment.id]" :key="reply.id" class="reply-item">
            <div class="reply-avatar">
              <span>{{ reply.userId?.toString().charAt(0) || 'U' }}</span>
            </div>
            <div class="reply-content-text">
              <div class="reply-header">
                <span class="reply-username">用户{{ reply.userId }}</span>
                <span class="reply-time">{{ formatDate(reply.createdAt) }}</span>
              </div>
              <p class="reply-text">@用户{{ comment.userId }} {{ reply.content }}</p>
              <div class="reply-actions">
                <span class="action-item like-action" @click="toggleCommentLike(reply.id, reply)">
                  <i :class="['like-icon', { 'is-liked': commentLikedStatus[reply.id] }]"></i>
                  {{ reply.likeCount || 0 }} 点赞
                </span>
                <span class="action-item reply-action" @click="toggleReply(reply)">
                  <i class="reply-icon"></i>
                  回复
                </span>
                <span 
                  class="action-item reply-action" 
                  @click="toggleRepliesVisible(reply.id)"
                  v-if="commentReplies[reply.id]?.length || 0 > 0"
                >
                  <i class="reply-icon"></i>
                  {{ commentReplies[reply.id]?.length || 0 }} 回复
                </span>
              </div>
              
              <!-- 子评论的回复列表 -->
              <div v-if="commentReplies[reply.id] && commentReplies[reply.id].length > 0 && commentRepliesVisible[reply.id]" class="replies-list reply-to-reply">
                <div v-for="subReply in commentReplies[reply.id]" :key="subReply.id" class="reply-item">
                  <div class="reply-avatar">
                    <span>{{ subReply.userId?.toString().charAt(0) || 'U' }}</span>
                  </div>
                  <div class="reply-content-text">
                    <div class="reply-header">
                      <span class="reply-username">用户{{ subReply.userId }}</span>
                      <span class="reply-time">{{ formatDate(subReply.createdAt) }}</span>
                    </div>
                    <p class="reply-text">@用户{{ reply.userId }} {{ subReply.content }}</p>
                    <div class="reply-actions">
                      <span class="action-item like-action" @click="toggleCommentLike(subReply.id, subReply)">
                        <i :class="['like-icon', { 'is-liked': commentLikedStatus[subReply.id] }]"></i>
                        {{ subReply.likeCount || 0 }} 点赞
                      </span>
                      <span class="action-item reply-action" @click="toggleReply(subReply)">
                        <i class="reply-icon"></i>
                        回复
                      </span>
                      <span 
                        class="action-item reply-action" 
                        @click="toggleRepliesVisible(subReply.id)"
                        v-if="commentReplies[subReply.id]?.length || 0 > 0"
                      >
                        <i class="reply-icon"></i>
                        {{ commentReplies[subReply.id]?.length || 0 }} 回复
                      </span>
                    </div>
                  </div>
                  
                  <!-- 子评论的子评论的回复列表 -->
                  <div v-if="commentReplies[subReply.id] && commentReplies[subReply.id].length > 0 && commentRepliesVisible[subReply.id]" class="replies-list reply-to-reply">
                    <div v-for="subSubReply in commentReplies[subReply.id]" :key="subSubReply.id" class="reply-item">
                      <div class="reply-avatar">
                        <span>{{ subSubReply.userId?.toString().charAt(0) || 'U' }}</span>
                      </div>
                      <div class="reply-content-text">
                        <div class="reply-header">
                          <span class="reply-username">用户{{ subSubReply.userId }}</span>
                          <span class="reply-time">{{ formatDate(subSubReply.createdAt) }}</span>
                        </div>
                        <p class="reply-text">@用户{{ subReply.userId }} {{ subSubReply.content }}</p>
                        <div class="reply-actions">
                          <span class="action-item like-action" @click="toggleCommentLike(subSubReply.id, subSubReply)">
                            <i :class="['like-icon', { 'is-liked': commentLikedStatus[subSubReply.id] }]"></i>
                            {{ subSubReply.likeCount || 0 }} 点赞
                          </span>
                          <span class="action-item reply-action" @click="toggleReply(subSubReply)">
                            <i class="reply-icon"></i>
                            回复
                          </span>
                          <span 
                            class="action-item reply-action" 
                            @click="toggleRepliesVisible(subSubReply.id)"
                            v-if="commentReplies[subSubReply.id]?.length || 0 > 0"
                          >
                            <i class="reply-icon"></i>
                            {{ commentReplies[subSubReply.id]?.length || 0 }} 回复
                          </span>
                        </div>
                      </div>
                      
                      <!-- 子评论的子评论的回复输入框 -->
                      <div v-if="isReplying && replyToCommentId === subSubReply.id" class="reply-input-section reply-to-reply">
                        <el-input
                          v-model="replyContent"
                          placeholder="回复 @用户{{ subSubReply.userId }}..."
                          type="textarea"
                          :rows="2"
                          show-word-limit
                          maxlength="200"
                        />
                        <div class="reply-input-actions">
                          <el-button @click="cancelReply">取消</el-button>
                          <el-button type="primary" @click="submitReply">提交回复</el-button>
                        </div>
                      </div>
                    </div>
                  </div>
                  
                  <!-- 回复的回复输入框 -->
                  <div v-if="isReplying && replyToCommentId === subReply.id" class="reply-input-section reply-to-reply">
                    <el-input
                      v-model="replyContent"
                      placeholder="回复 @用户{{ subReply.userId }}..."
                      type="textarea"
                      :rows="2"
                      show-word-limit
                      maxlength="200"
                    />
                    <div class="reply-input-actions">
                      <el-button @click="cancelReply">取消</el-button>
                      <el-button type="primary" @click="submitReply">提交回复</el-button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 回复的回复输入框 -->
            <div v-if="isReplying && replyToCommentId === reply.id" class="reply-input-section reply-to-reply">
              <el-input
                v-model="replyContent"
                placeholder="回复 @用户{{ reply.userId }}..."
                type="textarea"
                :rows="2"
                show-word-limit
                maxlength="200"
              />
              <div class="reply-buttons">
                <el-button @click="cancelReply">取消</el-button>
                <el-button type="primary" @click="submitReply">发送回复</el-button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 评论的回复输入框 -->
        <div v-if="isReplying && replyToCommentId === comment.id" class="reply-input-section">
          <el-input
            v-model="replyContent"
            placeholder="回复 @用户{{ comment.userId }}..."
            type="textarea"
            :rows="2"
            show-word-limit
            maxlength="200"
          />
          <div class="reply-buttons">
            <el-button @click="cancelReply">取消</el-button>
            <el-button type="primary" @click="submitReply">发送回复</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useVideoStore } from '../store/video'
import { useUserStore } from '../store/user'
import { ElSkeleton, ElButton, ElInput } from 'element-plus'

const route = useRoute()
const router = useRouter()
const videoStore = useVideoStore()
const userStore = useUserStore()

// 评论相关
const commentContent = ref('')
const comments = ref([])
const commentsLoading = ref(false)
const commentReplies = ref({}) // 存储评论回复，key为评论ID，value为回复列表
const commentRepliesVisible = ref({}) // 存储评论回复列表显示状态，key为评论ID，value为是否显示
const replyContent = ref('')
const replyToCommentId = ref(null)
const replyToUsername = ref('')
const isReplying = ref(false)
const commentLikedStatus = ref({}) // 存储评论点赞状态，key为评论ID，value为是否点赞
const replyLoading = ref({}) // 存储获取回复的加载状态，key为评论ID，value为是否正在加载

// 弹幕相关
const danmuContent = ref('')
const danmus = ref([])
const visibleDanmus = ref([])
const danmuContainer = ref(null)
const videoPlayer = ref(null)
let lastDanmuTimestamp = 0

// 弹幕轨道管理
const danmuTracks = ref([])
const trackHeight = ref(30) // 每个轨道的高度

// 弹幕设置
const danmuVisible = ref(true) // 是否显示弹幕
const danmuFontSize = ref(20) // 弹幕字体大小
const danmuOpacity = ref(1) // 弹幕透明度
const danmuDensity = ref(3) // 弹幕显示密度（1-5）
const danmuTop = ref(true) // 是否显示顶部弹幕

// 用户信息相关
const showUserInfoDialog = ref(false)
const uploaderInfo = ref(null)
const isFollowing = ref(false)
const danmuBottom = ref(true) // 是否显示底部弹幕
const danmuNormal = ref(true) // 是否显示滚动弹幕
const selectedDanmuColor = ref('#FFFFFF') // 当前选择的弹幕颜色

// 点赞收藏状态
const isLiked = ref(false)
const isFavorited = ref(false)
// 评论区显示状态
const commentsVisible = ref(false)

// 计算属性
const isLoading = computed(() => videoStore.isLoading)
const error = computed(() => videoStore.error)
const currentVideo = computed(() => videoStore.currentVideo)
const relatedVideos = ref([])
const currentUser = computed(() => userStore.currentUser)

// 弹幕容器样式，根据设置动态调整
const danmuContainerStyle = computed(() => ({
  opacity: danmuOpacity.value
}))

// 更新弹幕颜色
const updateDanmuColor = (color) => {
  selectedDanmuColor.value = color
}

// 初始化弹幕轨道
const initDanmuTracks = () => {
  if (!danmuContainer.value) return
  
  const containerHeight = danmuContainer.value.offsetHeight
  // 根据容器高度和轨道高度计算轨道数量
  // 顶部和底部弹幕各占2个轨道，中间普通弹幕占剩余轨道
  const totalTracks = Math.floor(containerHeight / trackHeight.value)
  
  // 初始化轨道数组，0表示空闲，1表示占用
  danmuTracks.value = new Array(totalTracks).fill(0)
}

// 分配弹幕轨道
const assignDanmuTrack = (danmu) => {
  if (danmuTracks.value.length === 0) {
    initDanmuTracks()
  }
  
  let trackIndex
  if (danmu.position === 1) {
    // 顶部弹幕，分配前2个轨道
    trackIndex = findAvailableTrack(0, 2)
  } else if (danmu.position === 2) {
    // 底部弹幕，分配后2个轨道
    trackIndex = findAvailableTrack(danmuTracks.value.length - 2, danmuTracks.value.length)
  } else {
    // 普通弹幕，分配中间轨道
    trackIndex = findAvailableTrack(2, danmuTracks.value.length - 2)
  }
  
  return trackIndex
}

// 查找可用轨道
const findAvailableTrack = (start, end) => {
  // 从起始位置开始查找空闲轨道
  for (let i = start; i < end; i++) {
    if (danmuTracks.value[i] === 0) {
      // 标记轨道为占用
      danmuTracks.value[i] = 1
      // 3秒后释放轨道
      setTimeout(() => {
        danmuTracks.value[i] = 0
      }, 3000)
      return i
    }
  }
  // 如果没有可用轨道，返回随机轨道
  return Math.floor(Math.random() * (end - start)) + start
}

// 格式化数字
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
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 跳转到其他视频详情页
const goToVideoDetail = (id) => {
  router.push({ name: 'VideoDetail', params: { id } })
}

// 提交评论
const submitComment = async () => {
  if (!commentContent.value.trim() || !currentUser.value) {
    return
  }
  
  const newComment = {
    content: commentContent.value.trim(),
    videoId: currentVideo.value.id,
    userId: currentUser.value.id,
    parentId: null // 顶级评论
  }
  
  const success = await videoStore.addComment(newComment)
  if (success) {
    commentContent.value = ''
    // 重新获取评论列表
    await fetchComments()
  }
}

// 递归获取评论及其子评论的回复
const fetchAllReplies = async (commentList) => {
  for (const comment of commentList) {
    // 初始化回复列表为空数组
    if (commentReplies.value[comment.id] === undefined) {
      commentReplies.value[comment.id] = []
    }
    // 初始化回复列表显示状态为false
    if (commentRepliesVisible.value[comment.id] === undefined) {
      commentRepliesVisible.value[comment.id] = false
    }
    // 初始化回复加载状态为false
    if (replyLoading.value[comment.id] === undefined) {
      replyLoading.value[comment.id] = false
    }
    // 获取当前评论的回复
    await fetchCommentReplies(comment.id)
    // 递归获取子评论的回复
    if (commentReplies.value[comment.id] && commentReplies.value[comment.id].length > 0) {
      await fetchAllReplies(commentReplies.value[comment.id])
    }
  }
}

// 获取评论
const fetchComments = async () => {
  if (!currentVideo.value) return
  
  commentsLoading.value = true
  try {
    const fetchedComments = await videoStore.fetchVideoComments(currentVideo.value.id)
    comments.value = fetchedComments
    
    // 初始化评论点赞状态
    for (const comment of fetchedComments) {
      // 初始化点赞状态为false
      if (commentLikedStatus.value[comment.id] === undefined) {
        commentLikedStatus.value[comment.id] = false
      }
    }
    
    // 递归获取所有评论及其子评论的回复
    await fetchAllReplies(fetchedComments)
    
    // 重新获取视频详情，确保评论数正确
    await videoStore.fetchVideoDetail(currentVideo.value.id)
  } catch (error) {
    console.error('获取评论失败:', error)
  } finally {
    commentsLoading.value = false
  }
}

// 获取评论回复列表
const fetchCommentReplies = async (commentId) => {
  if (!commentId || replyLoading.value[commentId]) return
  
  replyLoading.value[commentId] = true
  try {
    const replies = await videoStore.fetchCommentReplies(commentId)
    commentReplies.value[commentId] = replies
    // 不自动显示回复列表，保持当前状态
  } catch (error) {
    console.error('获取评论回复失败:', error)
  } finally {
    replyLoading.value[commentId] = false
  }
}

// 切换回复状态
const toggleReply = (comment) => {
  if (isReplying.value && replyToCommentId.value === comment.id) {
    // 如果已经在回复该评论，则取消回复
    cancelReply()
  } else {
    // 开始回复该评论
    isReplying.value = true
    replyToCommentId.value = comment.id
    replyToUsername.value = `用户${comment.userId}`
    replyContent.value = ''
  }
}

// 切换评论回复列表显示状态
const toggleRepliesVisible = async (commentId) => {
  // 初始化回复列表显示状态
  if (commentRepliesVisible.value[commentId] === undefined) {
    commentRepliesVisible.value[commentId] = false
  }
  // 如果回复列表还没有获取，则先获取
  if (!commentReplies.value[commentId] || commentReplies.value[commentId].length === 0) {
    await fetchCommentReplies(commentId)
  } else {
    // 否则切换回复列表的显示状态
    commentRepliesVisible.value[commentId] = !commentRepliesVisible.value[commentId]
  }
}

// 取消回复
const cancelReply = () => {
  isReplying.value = false
  replyToCommentId.value = null
  replyToUsername.value = ''
  replyContent.value = ''
}

// 提交回复
const submitReply = async () => {
  if (!replyContent.value.trim() || !currentUser.value || !currentVideo.value || !replyToCommentId.value) {
    return
  }
  
  const newReply = {
    content: replyContent.value.trim(),
    videoId: currentVideo.value.id,
    userId: currentUser.value.id,
    parentId: replyToCommentId.value
  }
  
  try {
    const success = await videoStore.addComment(newReply)
    if (success) {
      // 清空回复内容，关闭回复框
      replyContent.value = ''
      isReplying.value = false
      replyToCommentId.value = null
      replyToUsername.value = ''
      
      // 重新获取所有相关评论的回复列表，确保最新回复显示
      // 首先获取当前视频的所有顶级评论
      await fetchComments()
      
      // 然后递归获取所有评论的回复列表，包括子评论的回复
      const fetchAllReplies = async (commentList) => {
        for (const comment of commentList) {
          await fetchCommentReplies(comment.id)
          // 递归获取子评论的回复
          if (commentReplies.value[comment.id] && commentReplies.value[comment.id].length > 0) {
            await fetchAllReplies(commentReplies.value[comment.id])
          }
        }
      }
      
      // 开始递归获取所有回复
      await fetchAllReplies(comments.value)
      
      // 重新获取视频详情，更新评论数
      await videoStore.fetchVideoDetail(currentVideo.value.id)
    }
  } catch (error) {
    console.error('提交回复失败:', error)
  }
}

// 切换评论点赞状态
const toggleCommentLike = async (commentId, comment) => {
  if (!currentUser.value) {
    // 如果用户未登录，跳转到登录页或提示登录
    return
  }
  
  try {
    let response
    if (commentLikedStatus.value[commentId]) {
      // 取消点赞
      response = await fetch(`http://localhost:8081/api/like?userId=${currentUser.value.id}&targetId=${commentId}&targetType=2`, {
        method: 'DELETE'
      })
      if (response.ok) {
        commentLikedStatus.value[commentId] = false
        comment.likeCount--
      }
    } else {
      // 点赞
      response = await fetch(`http://localhost:8081/api/like?userId=${currentUser.value.id}&targetId=${commentId}&targetType=2`, {
        method: 'POST'
      })
      if (response.ok) {
        commentLikedStatus.value[commentId] = true
        comment.likeCount++
      }
    }
  } catch (error) {
    console.error('切换评论点赞状态失败:', error)
  }
}

// 检查用户是否已点赞当前视频
const checkLikeStatus = async () => {
  if (!currentUser.value || !currentVideo.value) {
    isLiked.value = false
    return
  }
  
  try {
    const response = await fetch(`http://localhost:8081/api/like/check?userId=${currentUser.value.id}&targetId=${currentVideo.value.id}&targetType=1`)
    isLiked.value = await response.json()
  } catch (error) {
    console.error('检查点赞状态失败:', error)
    isLiked.value = false
  }
}

// 检查用户是否已收藏当前视频
const checkFavoriteStatus = async () => {
  if (!currentUser.value || !currentVideo.value) {
    isFavorited.value = false
    return
  }
  
  try {
    const response = await fetch(`http://localhost:8081/api/favorite/check?userId=${currentUser.value.id}&videoId=${currentVideo.value.id}`)
    isFavorited.value = await response.json()
  } catch (error) {
    console.error('检查收藏状态失败:', error)
    isFavorited.value = false
  }
}

// 切换点赞状态
const toggleLike = async () => {
  if (!currentUser.value || !currentVideo.value) {
    // 如果用户未登录，跳转到登录页或提示登录
    return
  }
  
  try {
    let response
    if (isLiked.value) {
      // 取消点赞
      response = await fetch(`http://localhost:8081/api/like?userId=${currentUser.value.id}&targetId=${currentVideo.value.id}&targetType=1`, {
        method: 'DELETE'
      })
      if (response.ok) {
        isLiked.value = false
        currentVideo.value.likeCount--
      }
    } else {
      // 点赞
      response = await fetch(`http://localhost:8081/api/like?userId=${currentUser.value.id}&targetId=${currentVideo.value.id}&targetType=1`, {
        method: 'POST'
      })
      if (response.ok) {
        isLiked.value = true
        currentVideo.value.likeCount++
      }
    }
  } catch (error) {
    console.error('切换点赞状态失败:', error)
  }
}

// 切换收藏状态
const toggleFavorite = async () => {
  if (!currentUser.value || !currentVideo.value) {
    // 如果用户未登录，跳转到登录页或提示登录
    return
  }
  
  try {
    let response
    if (isFavorited.value) {
      // 取消收藏
      response = await fetch(`http://localhost:8081/api/favorite?userId=${currentUser.value.id}&videoId=${currentVideo.value.id}`, {
        method: 'DELETE'
      })
      if (response.ok) {
        isFavorited.value = false
        currentVideo.value.favoriteCount--
      }
    } else {
      // 收藏
      response = await fetch(`http://localhost:8081/api/favorite?userId=${currentUser.value.id}&videoId=${currentVideo.value.id}`, {
        method: 'POST'
      })
      if (response.ok) {
        isFavorited.value = true
        currentVideo.value.favoriteCount++
      }
    }
  } catch (error) {
    console.error('切换收藏状态失败:', error)
  }
}

// 切换评论区显示状态
const scrollToComments = () => {
  // 切换评论区显示状态
  commentsVisible.value = !commentsVisible.value
  
  // 如果显示评论区，则获取评论列表
  if (commentsVisible.value && currentVideo.value) {
    fetchComments()
  }
}

// 获取视频详情
const fetchVideoDetail = async () => {
    const videoId = parseInt(route.params.id)
    if (isNaN(videoId)) {
      videoStore.error = '无效的视频ID'
      return
    }
    
    await videoStore.fetchVideoDetail(videoId)
    
    // 获取相关视频（这里使用推荐视频代替，实际项目中可以调用相关视频API）
    if (videoStore.currentVideo) {
      const videos = await videoStore.fetchRecommendedVideos(1, 5)
      // 过滤掉当前视频
      relatedVideos.value = videos.filter(v => v.id !== videoId)
      
      // 检查点赞和收藏状态
      await checkLikeStatus()
      await checkFavoriteStatus()
      
      // 不自动获取评论列表，只有用户点击评论按钮才获取
    }
  }

// 监听路由变化，重新获取视频详情
watch(
  () => route.params.id,
  () => {
    fetchVideoDetail()
  },
  { immediate: true }
)

// 从后端获取弹幕
const fetchDanmus = async (page = 1, size = 100) => {
  if (!currentVideo.value) return
  
  try {
    const videoId = currentVideo.value.id
    const response = await fetch(`http://localhost:8081/api/danmu/video/${videoId}?page=${page}&size=${size}`)
    const fetchedDanmus = await response.json()
    // 转换后端返回的弹幕数据格式，适配前端需求
    const formattedDanmus = fetchedDanmus.map(danmu => ({
      id: danmu.id,
      content: danmu.content,
      timestamp: danmu.time, // 后端字段名为time，前端使用timestamp
      userId: danmu.userId,
      username: `用户${danmu.userId}`,
      color: danmu.color,
      position: danmu.type // 后端字段名为type，前端使用position
    }))
    
    // 如果是第一页，替换弹幕列表；否则追加
    if (page === 1) {
      danmus.value = formattedDanmus
    } else {
      danmus.value = [...danmus.value, ...formattedDanmus]
    }
  } catch (error) {
    console.error('获取弹幕失败:', error)
  }
}

// 实时更新弹幕
let danmuUpdateInterval = null

const startDanmuUpdate = () => {
  // 每30秒更新一次弹幕
  danmuUpdateInterval = setInterval(() => {
    if (currentVideo.value) {
      fetchDanmus()
    }
  }, 30000)
}

const stopDanmuUpdate = () => {
  if (danmuUpdateInterval) {
    clearInterval(danmuUpdateInterval)
    danmuUpdateInterval = null
  }
}

// 视频播放时间更新，更新可见弹幕
// 记录观看历史的时间间隔（毫秒）
const RECORD_INTERVAL = 30000 // 30秒
let lastRecordTime = 0

const onVideoTimeUpdate = () => {
  if (!videoPlayer.value) return
  
  const currentTime = videoPlayer.value.currentTime
  // 更新可见弹幕
  updateVisibleDanmus(currentTime)
  
  // 记录观看历史，每隔一段时间记录一次
  const now = Date.now()
  if (now - lastRecordTime > RECORD_INTERVAL) {
    recordWatchHistory(currentTime)
    lastRecordTime = now
  }
}

// 记录观看历史
const recordWatchHistory = async (watchProgress) => {
  console.log('recordWatchHistory called with progress:', watchProgress)
  
  // 确保用户已登录
  if (!userStore.isAuthenticated || !userStore.currentUser) {
    console.log('用户未登录，跳过记录观看历史')
    return
  }
  
  // 确保当前视频已加载
  if (!currentVideo.value) {
    console.log('当前视频未加载，跳过记录观看历史')
    return
  }
  
  try {
    console.log('调用videoStore.recordWatchHistory，用户ID:', userStore.currentUser.id, '视频ID:', currentVideo.value.id, '进度:', Math.floor(watchProgress))
    // 调用videoStore的recordWatchHistory方法记录观看历史
    await videoStore.recordWatchHistory(
      userStore.currentUser.id,
      currentVideo.value.id,
      Math.floor(watchProgress) // 转换为秒
    )
    console.log('记录观看历史成功')
  } catch (error) {
    console.error('记录观看历史失败:', error)
    // 记录失败不影响用户体验，所以不显示错误信息
  }
}

// 存储当前显示的弹幕ID，避免重复创建
const displayedDanmuIds = new Set()

// 弹幕速度设置
const danmuSpeed = ref(3) // 1-5，数字越大速度越快

// 更新可见弹幕 - 使用DOM操作实现平滑动画
const updateVisibleDanmus = (currentTime) => {
  if (!danmuContainer.value) return
  
  const container = danmuContainer.value
  const containerWidth = container.offsetWidth
  const containerHeight = container.offsetHeight
  
  // 清理已过期弹幕（动画已结束）
  const existingDanmus = container.querySelectorAll('.danmu-item')
  existingDanmus.forEach(el => {
    if (el.dataset.timestamp) {
      const danmuTime = parseFloat(el.dataset.timestamp)
      if (Math.abs(danmuTime - currentTime) > 3) {
        el.remove()
        displayedDanmuIds.delete(el.dataset.id)
      }
    }
  })
  
  // 根据当前时间过滤弹幕
  const timeWindow = 2
  
  let filteredDanmus = danmus.value.filter(danmu => {
    // 跳过已显示的弹幕
    if (displayedDanmuIds.has(danmu.id)) return false
    
    // 时间过滤
    const isInTimeWindow = Math.abs(danmu.timestamp - currentTime) <= timeWindow
    if (!isInTimeWindow) return false
    
    // 类型过滤
    let isVisibleType = false
    if (danmu.position === 0 && danmuNormal.value) {
      isVisibleType = true
    } else if (danmu.position === 1 && danmuTop.value) {
      isVisibleType = true
    } else if (danmu.position === 2 && danmuBottom.value) {
      isVisibleType = true
    }
    
    return isVisibleType
  })
  
  // 密度限制
  if (danmuDensity.value < 5) {
    const baseMaxDanmus = Math.floor((containerWidth * containerHeight) / (100000))
    const densityFactor = [0.3, 0.5, 0.7, 0.9, 1][danmuDensity.value - 1]
    const maxDanmus = Math.max(5, Math.floor(baseMaxDanmus * densityFactor))
    
    if (filteredDanmus.length > maxDanmus) {
      filteredDanmus.sort((a, b) => {
        return Math.abs(a.timestamp - currentTime) - Math.abs(b.timestamp - currentTime)
      })
      filteredDanmus = filteredDanmus.slice(0, maxDanmus)
    }
  }
  
  // 为每个弹幕分配轨道并创建DOM元素
  const trackCount = Math.floor(containerHeight / (danmuFontSize.value + 10))
  const tracks = new Array(trackCount).fill(0)
  
  filteredDanmus.forEach(danmu => {
    // 找到最早可用的轨道
    let minTime = Infinity
    let selectedTrack = 0
    for (let i = 0; i < trackCount; i++) {
      if (tracks[i] < minTime) {
        minTime = tracks[i]
        selectedTrack = i
      }
    }
    
    // 创建弹幕DOM元素
    const danmuEl = document.createElement('div')
    danmuEl.className = 'danmu-item'
    danmuEl.textContent = danmu.content
    danmuEl.dataset.id = danmu.id
    danmuEl.dataset.timestamp = danmu.timestamp
    
    // 设置样式
    const fontSize = danmuFontSize.value
    const topPos = selectedTrack * (fontSize + 10) + 10
    const danmuLength = danmu.content.length
    
    // 根据弹幕速度设置调整动画时长
    const baseDuration = 8 / (danmuSpeed.value / 3)
    const duration = Math.max(4, baseDuration + (danmuLength - 10) * 0.2)
    const screenFactor = containerWidth / 1280
    const finalDuration = duration * screenFactor
    
    // 根据弹幕位置设置不同的样式
    let positionStyle = ''
    if (danmu.position === 1) {
      // 顶部弹幕
      positionStyle = `top: 10px;`
    } else if (danmu.position === 2) {
      // 底部弹幕
      positionStyle = `bottom: 10px;`
    } else {
      // 滚动弹幕
      positionStyle = `top: ${topPos}px;`
    }
    
    danmuEl.style.cssText = `
      color: ${danmu.color || '#fff'};
      font-size: ${fontSize}px;
      font-weight: 600;
      text-shadow: 2px 2px 4px rgba(0,0,0,0.8), -1px -1px 2px rgba(0,0,0,0.5), 1px -1px 2px rgba(0,0,0,0.5), -1px 1px 2px rgba(0,0,0,0.5);
      ${positionStyle}
      left: ${containerWidth}px;
      opacity: 1;
      z-index: 11;
      white-space: nowrap;
      position: absolute;
      pointer-events: none;
      letter-spacing: 1px;
      will-change: transform, opacity;
      animation: danmuMove ${finalDuration}s linear forwards;
    `
    
    // 添加到容器
    container.appendChild(danmuEl)
    displayedDanmus.add(danmu.id)
    
    // 更新轨道时间
    tracks[selectedTrack] = finalDuration
    
    // 动画结束后移除
    setTimeout(() => {
      if (danmuEl.parentNode) {
        danmuEl.parentNode.removeChild(danmuEl)
        displayedDanmus.delete(danmu.id)
      }
    }, finalDuration * 1000)
  })
}

// 弹幕类型选择
const danmuType = ref(0) // 0: 滚动弹幕, 1: 顶部弹幕, 2: 底部弹幕

// 发送弹幕
const sendDanmu = async () => {
  if (!danmuContent.value.trim() || !currentUser.value || !currentVideo.value) return
  
  const currentTime = videoPlayer.value?.currentTime || 0
  
  const newDanmu = {
    content: danmuContent.value.trim(),
    time: currentTime,
    videoId: currentVideo.value.id,
    userId: currentUser.value.id,
    color: selectedDanmuColor.value, // 使用当前选择的弹幕颜色
    type: danmuType.value // 使用用户选择的弹幕类型
  }
  
  try {
    // 调用后端API发送弹幕
    const response = await fetch('http://localhost:8081/api/danmu/send', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(newDanmu)
    })
    
    if (response.ok) {
      // 发送成功，将弹幕添加到本地列表
      const result = await response.text()
      if (result.includes('成功')) {
        const newDanmuItem = {
          id: Date.now() + Math.random(), // 临时ID，实际应该使用后端返回的ID
          content: newDanmu.content,
          timestamp: newDanmu.time,
          userId: newDanmu.userId,
          username: `用户${newDanmu.userId}`,
          color: newDanmu.color,
          position: newDanmu.type
        }
        danmus.value.push(newDanmuItem)
        // 立即更新可见弹幕，使新发送的弹幕能立即显示
        updateVisibleDanmus(newDanmu.time)
        danmuContent.value = ''
        // 重置弹幕类型为默认值
        danmuType.value = 0
      } else {
        ElMessage.error('发送弹幕失败: ' + result)
      }
    } else {
      const errorMessage = await response.text()
      ElMessage.error('发送弹幕失败: ' + errorMessage)
      console.error('发送弹幕失败:', errorMessage)
    }
  } catch (error) {
    ElMessage.error('发送弹幕失败，请检查网络连接')
    console.error('发送弹幕失败:', error)
  }
}

// 获取随机颜色（用于弹幕）
const getRandomColor = () => {
  const colors = ['#FFFFFF', '#FF0000', '#00FF00', '#0000FF', '#FFFF00', '#FF00FF', '#00FFFF']
  return colors[Math.floor(Math.random() * colors.length)]
}

// 计算弹幕样式
const getDanmuStyle = (danmu) => {
  if (!danmuContainer.value) return {}
  
  const containerHeight = danmuContainer.value.offsetHeight
  const containerWidth = danmuContainer.value.offsetWidth
  
  // 初始化轨道
  if (danmuTracks.value.length === 0) {
    initDanmuTracks()
  }
  
  // 计算轨道位置
  let positionTop
  if (danmu.trackIndex !== undefined) {
    // 使用分配的轨道，居中显示
    positionTop = danmu.trackIndex * trackHeight.value + (trackHeight.value - danmuFontSize.value) / 2
  } else if (danmu.position === 1) {
    // 顶部弹幕，固定在顶部区域
    positionTop = trackHeight.value
  } else if (danmu.position === 2) {
    // 底部弹幕，固定在底部区域
    positionTop = containerHeight - trackHeight.value * 2
  } else {
    // 普通弹幕，随机分布
    positionTop = trackHeight.value * 2 + Math.random() * (containerHeight - trackHeight.value * 4)
  }
  
  // 根据弹幕长度调整动画时长，使弹幕移动速度更均匀
  const danmuLength = danmu.content.length
  const baseDuration = 8 // 基础时长
  const duration = Math.max(baseDuration, baseDuration + (danmuLength - 10) * 0.3) // 长度每增加1个字符，时长增加0.3秒
  
  // 根据屏幕宽度调整动画时长
  const screenFactor = containerWidth / 1280 // 以1280px宽度为基准
  const finalDuration = duration * screenFactor
  
  return {
    color: danmu.color,
    fontSize: `${danmuFontSize.value}px`, // 使用设置的字体大小
    top: `${positionTop}px`,
    left: `${containerWidth}px`, // 从屏幕右侧开始
    animationDuration: `${finalDuration}s`, // 根据弹幕长度和屏幕宽度调整动画时长
    animationDelay: `${Math.random() * 0.3}s`, // 更短的延迟，使弹幕出现更自然
    animationTimingFunction: 'ease-in-out' // 更自然的动画曲线
  }
}

// 显示上传者信息
const showUploaderInfo = async () => {
  if (!currentVideo.value || !currentVideo.value.userId) return
  
  try {
    // 获取用户详细信息
    const userInfo = await userStore.fetchUserDetail(currentVideo.value.userId)
    uploaderInfo.value = userInfo
    showUserInfoDialog.value = true
    
    // 检查是否已关注
    if (currentUser.value && currentUser.value.id !== currentVideo.value.userId) {
      isFollowing.value = await userStore.checkFollowing(currentUser.value.id, currentVideo.value.userId)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 切换关注状态
const toggleFollow = async () => {
  if (!currentUser.value) {
    ElMessage.warning('请先登录')
    return
  }
  
  if (!currentVideo.value || !currentVideo.value.userId) return
  
  try {
    if (isFollowing.value) {
      // 取消关注
      const success = await userStore.unfollowUser(currentUser.value.id, currentVideo.value.userId)
      if (success) {
        isFollowing.value = false
        ElMessage.success('已取消关注')
      } else {
        ElMessage.error('取消关注失败')
      }
    } else {
      // 关注
      const success = await userStore.followUser(currentUser.value.id, currentVideo.value.userId)
      if (success) {
        isFollowing.value = true
        ElMessage.success('关注成功')
      } else {
        ElMessage.error('关注失败')
      }
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 组件挂载时初始化
onMounted(() => {
  // 确保用户状态已初始化
  userStore.initUser()
  fetchVideoDetail()
  // 启动弹幕实时更新
  startDanmuUpdate()
})

// 组件卸载时清理
onUnmounted(() => {
  // 停止弹幕实时更新
  stopDanmuUpdate()
})

// 监听当前视频变化，重新获取弹幕和关注状态
watch(
  () => currentVideo.value,
  async (newVideo) => {
    if (newVideo) {
      fetchDanmus()
      // 检查关注状态
      if (currentUser.value && newVideo.userId) {
        isFollowing.value = await userStore.checkFollowing(currentUser.value.id, newVideo.userId)
      }
    } else {
      danmus.value = []
      visibleDanmus.value = []
    }
  }
)
</script>

<style scoped>
.video-detail-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.video-content-wrapper {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

/* 视频播放区域 */
.video-player-section {
  flex: 1;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.loading {
  padding: 20px;
}

.error-message {
  color: #f56c6c;
  padding: 20px;
  text-align: center;
  background-color: #fef0f0;
  border-radius: 8px;
}

.video-player {
  width: 100%;
}

.video-container {
  width: 100%;
  background-color: #000;
  position: relative;
  padding-top: 56.25%; /* 16:9 比例 */
  overflow: hidden;
}

.video-element {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: contain;
  background-color: #000;
}

.video-info-section {
  padding: 20px;
}

.video-title {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
  line-height: 1.4;
}

.video-stats {
  display: flex;
  gap: 24px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #606266;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: color 0.2s;
}

.stat-item:hover {
  color: #303133;
}

.like-item:hover,
.favorite-item:hover {
  color: #fb7299;
}

.like-icon::before {
  content: '👍';
  font-size: 16px;
  transition: transform 0.2s;
}

.like-icon.is-liked::before {
  content: '❤️';
  color: #fb7299;
  transform: scale(1.2);
}

.favorite-icon::before {
  content: '⭐';
  font-size: 16px;
  transition: transform 0.2s;
}

.favorite-icon.is-favorited::before {
  content: '🌟';
  color: #fb7299;
  transform: scale(1.2);
}

.comment-icon::before {
  content: '💬';
  font-size: 16px;
}

.video-description {
  margin-bottom: 20px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  word-break: break-word;
}

.uploader-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.uploader-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background-color: #fb7299;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 500;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.uploader-avatar:hover {
  transform: scale(1.05);
}

.uploader-details {
  flex: 1;
  cursor: pointer;
}

.uploader-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.upload-time {
  font-size: 13px;
  color: #909399;
}

.follow-button {
  background-color: #fb7299;
  border: none;
  border-radius: 20px;
  padding: 8px 20px;
  color: white;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.follow-button:hover {
  background-color: #f56589;
}

/* 相关推荐视频 */
.related-videos-section {
  width: 320px;
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 16px;
}

.related-video-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.related-video-item {
  display: flex;
  gap: 12px;
  cursor: pointer;
  transition: transform 0.2s;
}

.related-video-item:hover {
  transform: translateX(4px);
}

.related-video-cover {
  position: relative;
  width: 120px;
  height: 67.5px; /* 16:9 比例 */
  border-radius: 4px;
  overflow: hidden;
}

.related-video-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.related-video-info {
  flex: 1;
  min-width: 0;
}

.related-video-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.related-video-meta {
  font-size: 12px;
  color: #909399;
}

.empty-related-videos {
  text-align: center;
  padding: 20px 0;
  color: #909399;
  font-size: 14px;
}

/* 弹幕和评论区 */
.video-comments-section {
  margin-top: 20px;
}

.comments-container {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.comment-input-section {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  align-items: flex-start;
}

.user-avatar-small {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #fb7299;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 500;
  flex-shrink: 0;
}

.comment-input-section .el-input {
  flex: 1;
}

.comment-input-section .el-button {
  align-self: flex-end;
  margin-bottom: 4px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  display: flex;
  gap: 12px;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #e5e7eb;
  color: #606266;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 500;
  flex-shrink: 0;
}

.comment-content {
  flex: 1;
}

.comment-header {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 14px;
}

.comment-username {
  font-weight: 500;
  color: #333;
}

.comment-time {
  color: #909399;
}

.comment-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 8px;
  word-break: break-word;
}

.comment-actions {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.action-item {
  cursor: pointer;
  transition: color 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.action-item:hover {
  color: #fb7299;
}

/* 回复输入框样式 */
.reply-input-section {
  margin-top: 12px;
  margin-left: 48px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reply-input-section .el-input {
  margin: 0;
}

.reply-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 评论点赞和回复图标样式 */
.like-icon::before {
  content: '👍';
  font-size: 14px;
  transition: transform 0.2s;
}

.like-icon.is-liked::before {
  content: '❤️';
  color: #fb7299;
  transform: scale(1.2);
}

.reply-icon::before {
  content: '💬';
  font-size: 14px;
}

/* 评论点赞和回复动作的样式 */
.like-action:hover .like-icon::before {
  color: #fb7299;
}

.reply-action:hover .reply-icon::before {
  color: #fb7299;
}

/* 查看回复动作的样式 */
.view-replies-action:hover .view-replies-icon::before {
  color: #fb7299;
}

/* 查看回复图标样式 */
.view-replies-icon::before {
  content: '💬';
  font-size: 14px;
}

/* 回复列表样式 */
.replies-list {
  margin-top: 12px;
  margin-left: 48px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 单个回复样式 */
.reply-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

/* 回复头像样式 */
.reply-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #e5e7eb;
  color: #606266;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 500;
  flex-shrink: 0;
}

/* 回复内容样式 */
.reply-content-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 回复头部样式 */
.reply-header {
  display: flex;
  gap: 12px;
  font-size: 13px;
}

/* 回复用户名样式 */
.reply-username {
  font-weight: 500;
  color: #333;
}

/* 回复时间样式 */
.reply-time {
  color: #909399;
}

/* 回复文本样式 */
.reply-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  word-break: break-word;
}

/* 回复操作样式 */
.reply-actions {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #909399;
}

/* 回复操作项样式 */
.reply-actions .action-item {
  font-size: 12px;
}

.loading-comments {
  padding: 20px 0;
}

.no-comments {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

/* 弹幕样式 */
.danmu-container {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  z-index: 10;
  transition: opacity 0.3s ease;
}

.danmu-item {
  position: absolute;
  white-space: nowrap;
  font-weight: 600;
  text-shadow: 
    2px 2px 4px rgba(0, 0, 0, 0.8),
    -1px -1px 2px rgba(0, 0, 0, 0.5),
    1px -1px 2px rgba(0, 0, 0, 0.5),
    -1px 1px 2px rgba(0, 0, 0, 0.5);
  pointer-events: none;
  z-index: 11;
  letter-spacing: 1px;
}

@keyframes danmuMove {
  0% {
    transform: translateX(0);
  }
  100% {
    transform: translateX(-120%);
  }
}

/* 弹幕控制按钮 */
.danmu-controls {
  position: absolute;
  bottom: 60px;
  right: 20px;
  display: flex;
  gap: 12px;
  align-items: center;
  z-index: 20;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.7) 0%, rgba(0, 0, 0, 0.5) 100%);
  padding: 10px 16px;
  border-radius: 30px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.danmu-controls .el-switch {
  --el-switch-on-color: #f5576c;
}

.danmu-controls .el-switch__core {
  border-color: rgba(255, 255, 255, 0.3);
  background-color: rgba(255, 255, 255, 0.2);
}

.danmu-settings {
  display: flex;
  align-items: center;
}

.danmu-settings .el-button {
  color: #fff;
  font-size: 13px;
  padding: 6px 12px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.danmu-settings .el-button:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
}

/* 弹幕设置弹窗内容 */
.danmu-settings-content {
  padding: 20px;
  background: linear-gradient(180deg, #fff 0%, #f8f9fa 100%);
  border-radius: 12px;
}

.setting-item {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.setting-item:last-child {
  margin-bottom: 0;
}

.setting-item > span:first-child {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.setting-item > span:last-child {
  font-size: 12px;
  color: #f5576c;
  text-align: right;
  font-weight: 500;
}

.setting-item .el-slider {
  margin: 0;
}

.setting-item .el-slider__runway {
  background-color: #e8e8e8;
}

.setting-item .el-slider__bar {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.setting-item .el-slider__button {
  border-color: #764ba2;
}

/* 弹幕输入区域样式 */
.danmu-input-section {
  padding: 12px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  gap: 12px;
  align-items: center;
}

.danmu-input-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  padding: 4px 16px;
  gap: 10px;
  transition: all 0.3s ease;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.1);
}

.danmu-input-wrapper:focus-within {
  background: #fff;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.5), inset 0 2px 4px rgba(0, 0, 0, 0.1);
}

.danmu-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  color: #333;
  padding: 8px 0;
}

.danmu-input::placeholder {
  color: #999;
}

.danmu-color-picker-wrapper {
  display: flex;
  align-items: center;
}

.danmu-type-selector {
  display: flex;
  align-items: center;
}

.danmu-type-selector .el-radio-group {
  display: flex;
  gap: 5px;
}

.danmu-type-selector .el-radio {
  font-size: 12px;
  color: #666;
}

.danmu-send-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border: none;
  border-radius: 24px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(245, 87, 108, 0.4);
}

.danmu-send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(245, 87, 108, 0.6);
}

.danmu-send-btn:active:not(:disabled) {
  transform: translateY(0);
}

.danmu-send-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  box-shadow: none;
}

/* 用户信息弹窗样式 */
.user-info-content {
  padding: 10px 0;
}

.user-info-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.user-info-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 600;
}

.user-info-details h3 {
  margin: 0 0 4px 0;
  font-size: 18px;
  color: #333;
}

.user-info-username {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.user-info-stats {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;
  border-top: 1px solid #eee;
  border-bottom: 1px solid #eee;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.user-info-bio {
  margin-top: 16px;
  padding-top: 16px;
}

.user-info-bio p {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}
</style>