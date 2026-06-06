<template>
  <div class="upload-container">
    <div class="upload-form-wrapper">
      <h2 class="form-title">上传视频</h2>
      
      <el-form 
        :model="uploadForm" 
        :rules="uploadRules" 
        ref="uploadFormRef"
        label-position="top"
        class="upload-form"
      >
        <!-- 视频基本信息 -->
        <el-form-item label="视频标题" prop="title">
          <el-input 
            v-model="uploadForm.title" 
            placeholder="请输入视频标题（不超过50字）"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="视频描述" prop="description">
          <el-input 
            v-model="uploadForm.description" 
            type="textarea" 
            placeholder="请输入视频描述"
            :rows="3"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="视频分类" prop="categoryId">
              <el-select v-model="uploadForm.categoryId" placeholder="请选择视频分类">
                <el-option label="动画" :value="1" />
                <el-option label="番剧" :value="2" />
                <el-option label="国创" :value="3" />
                <el-option label="音乐" :value="4" />
                <el-option label="舞蹈" :value="5" />
                <el-option label="游戏" :value="6" />
                <el-option label="科技" :value="7" />
                <el-option label="生活" :value="8" />
                <el-option label="美食" :value="9" />
                <el-option label="鬼畜" :value="10" />
              </el-select>
            </el-form-item>
          </el-col>
          
          <el-col :span="12">
            <el-form-item label="视频时长（秒）" prop="duration">
              <el-input 
                v-model.number="uploadForm.duration" 
                placeholder="请输入视频时长"
                type="number"
                min="0"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="视频标签" prop="tags">
          <el-input 
            v-model="uploadForm.tags" 
            placeholder="请输入视频标签，用逗号分隔"
          />
        </el-form-item>
        
        <!-- 视频文件上传区域 -->
        <el-form-item>
          <h3 class="section-subtitle">视频文件</h3>
          <el-upload
            class="video-uploader"
            action="#"
            :on-change="handleVideoChange"
            :auto-upload="false"
            :show-file-list="true"
            :accept="'.mp4,.avi,.mov,.wmv'"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon> 选择视频文件
            </el-button>
            <template #tip>
              <div class="upload-tip">
                支持MP4、AVI、MOV、WMV格式，建议大小不超过2GB
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <!-- 封面文件上传区域 -->
        <el-form-item>
          <h3 class="section-subtitle">封面图片</h3>
          <el-upload
            class="cover-uploader"
            action="#"
            :on-change="handleCoverChange"
            :auto-upload="false"
            :show-file-list="true"
            :accept="'.jpg,.jpeg,.png,.gif'"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon> 选择封面图片
            </el-button>
            <template #tip>
              <div class="upload-tip">
                支持JPG、JPEG、PNG、GIF格式，建议尺寸16:9
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <!-- 表单操作按钮 -->
        <el-form-item>
          <div class="form-actions">
            <el-button @click="resetForm">重置</el-button>
            <el-button 
              type="primary" 
              @click="handleUpload" 
              :loading="isLoading"
              class="upload-button"
            >
              提交上传
            </el-button>
          </div>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElForm, ElFormItem, ElInput, ElButton, ElSelect, ElOption, ElUpload, ElIcon, ElRow, ElCol } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import { useVideoStore } from '../store/video'
import { useUserStore } from '../store/user'
import axios from 'axios'

const router = useRouter()
const videoStore = useVideoStore()
const userStore = useUserStore()
const uploadFormRef = ref()
const isLoading = ref(false)

// 获取当前用户
const currentUser = computed(() => userStore.currentUser)

// 上传表单数据
const uploadForm = reactive({
  title: '',
  description: '',
  categoryId: 1, // 默认分类：动画
  duration: 0,
  tags: '',
  coverUrl: '',
  videoUrl: '',
  userId: null // 从当前登录用户获取
})

// 初始化用户状态和表单数据
onMounted(() => {
  // 初始化用户状态
  userStore.initUser()
  // 设置当前用户ID
  if (currentUser.value) {
    uploadForm.userId = currentUser.value.id
  }
})

// 表单验证规则
const uploadRules = {
  title: [
    { required: true, message: '请输入视频标题', trigger: 'blur' },
    { min: 2, max: 50, message: '视频标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 500, message: '视频描述不能超过 500 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择视频分类', trigger: 'change' }
  ]
}

// 视频文件变化处理
const handleVideoChange = async (file) => {
  try {
    // 创建FormData对象
    const formData = new FormData()
    formData.append('file', file.raw)
    
    // 调用文件上传API
    const response = await axios.post('http://localhost:8081/api/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    // 解析响应，获取文件URL
    const fileUrl = response.data.url
    uploadForm.videoUrl = fileUrl
    
    ElMessage.success('视频文件上传成功')
    console.log('视频文件上传成功，URL:', fileUrl)
  } catch (error) {
    ElMessage.error('视频文件上传失败，请稍后重试')
    console.error('视频文件上传失败:', error)
  }
}

// 封面图片变化处理
const handleCoverChange = async (file) => {
  try {
    // 创建FormData对象
    const formData = new FormData()
    formData.append('file', file.raw)
    
    // 调用文件上传API
    const response = await axios.post('http://localhost:8081/api/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    // 解析响应，获取文件URL
    const fileUrl = response.data.url
    uploadForm.coverUrl = fileUrl
    
    ElMessage.success('封面图片上传成功')
    console.log('封面图片上传成功，URL:', fileUrl)
  } catch (error) {
    ElMessage.error('封面图片上传失败，请稍后重试')
    console.error('封面图片上传失败:', error)
  }
}

// 重置表单
const resetForm = () => {
  if (uploadFormRef.value) {
    uploadFormRef.value.resetFields()
  }
}

// 提交上传
const handleUpload = async () => {
  if (!uploadFormRef.value) return
  
  // 检查用户是否已经登录
  if (!currentUser.value) {
    ElMessage.error('请先登录后再上传视频')
    router.push('/login')
    return
  }
  
  // 确保userId已经设置
  uploadForm.userId = currentUser.value.id
  
  await uploadFormRef.value.validate(async (valid) => {
    if (valid) {
      isLoading.value = true
      
      try {
        // 提交视频信息到后端
        const success = await videoStore.uploadVideo(uploadForm)
        
        if (success) {
          ElMessage.success('视频上传成功，正在审核中')
          router.push('/')
        } else {
          ElMessage.error('视频上传失败，请稍后重试')
        }
      } catch (error) {
        ElMessage.error('视频上传失败，请稍后重试')
        console.error('上传失败:', error)
      } finally {
        isLoading.value = false
      }
    }
  })
}
</script>

<style scoped>
.upload-container {
  width: 100%;
  max-width: 800px;
  margin: 0 auto;
}

.upload-form-wrapper {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  padding: 40px;
}

.form-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin-bottom: 30px;
}

.section-subtitle {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 16px;
}

.upload-form {
  width: 100%;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
}

.upload-button {
  min-width: 120px;
}
</style>