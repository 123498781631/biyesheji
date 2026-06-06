<template>
  <div class="app-container">
    <!-- 导航栏 - 仅在非管理页面显示 -->
    <header class="navbar" v-if="!isAdminPage">
      <div class="navbar-content">
        <div class="navbar-left">
          <router-link to="/" class="logo">
            <span class="logo-text">Bilibili Clone</span>
          </router-link>
          <div class="nav-menu">
            <router-link to="/" class="nav-item">首页</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 1 } }" class="nav-item">动画</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 2 } }" class="nav-item">番剧</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 3 } }" class="nav-item">国创</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 4 } }" class="nav-item">音乐</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 5 } }" class="nav-item">舞蹈</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 6 } }" class="nav-item">游戏</router-link>
            <router-link :to="{ path: '/', query: { categoryId: 7 } }" class="nav-item">科技</router-link>
          </div>
        </div>
        
        <div class="navbar-center">
          <div class="search-box">
            <input 
              type="text" 
              placeholder="搜索视频..." 
              v-model="searchKeyword"
              @keyup.enter="handleSearch"
            >
            <button @click="handleSearch">搜索</button>
          </div>
        </div>
        
        <div class="navbar-right">
          <div v-if="!isAuthenticated" class="auth-buttons">
            <router-link to="/login" class="btn btn-primary">登录</router-link>
            <router-link to="/register" class="btn btn-secondary">注册</router-link>
          </div>
          
          <div v-else class="user-menu">
            <router-link to="/upload" class="upload-btn">
              <span class="icon">+</span> 上传
            </router-link>
            
            <div class="dropdown">
  <div class="user-avatar" @click="toggleDropdown">
    <span>{{ currentUser?.username?.charAt(0) || 'U' }}</span>
  </div>
  <div class="dropdown-menu" v-if="dropdownVisible">
    <router-link :to="`/user/${currentUser?.id}`" class="dropdown-item" @click="closeDropdown">个人中心</router-link>

    <router-link to="/favorites" class="dropdown-item" @click="closeDropdown">我的收藏</router-link>
    <router-link to="/history" class="dropdown-item" @click="closeDropdown">历史记录</router-link>
    <template v-if="isAdmin">
      <router-link to="/admin" class="dropdown-item admin-item" @click="closeDropdown">管理中心</router-link>
    </template>
    <div class="dropdown-divider"></div>
    <div class="dropdown-item logout" @click="handleLogout">退出登录</div>
  </div>
</div>
          </div>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 - 根据页面类型调整样式 -->
    <main :class="['main-content', { 'admin-content': isAdminPage }]">
      <router-view />
    </main>
    
    <!-- 页脚 - 仅在非管理页面显示 -->
    <footer class="footer" v-if="!isAdminPage">
      <div class="footer-content">
        <p>&copy; 2025 Bilibili Clone. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from './store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const searchKeyword = ref('')

// 计算属性
const isAuthenticated = computed(() => userStore.isAuthenticated)
const currentUser = computed(() => userStore.currentUser)
const isAdmin = computed(() => userStore.isAdmin)
const isAdminPage = computed(() => route.path === '/admin')

// 控制用户菜单显示/隐藏
const dropdownVisible = ref(false)

// 切换菜单显示状态
const toggleDropdown = () => {
  dropdownVisible.value = !dropdownVisible.value
}

// 关闭菜单
const closeDropdown = () => {
  dropdownVisible.value = false
}

// 点击外部关闭菜单
onMounted(() => {
  userStore.initUser()
  
  // 添加点击外部关闭菜单的事件监听
  document.addEventListener('click', (e) => {
    const dropdown = document.querySelector('.dropdown')
    const userAvatar = document.querySelector('.user-avatar')
    
    if (dropdown && !dropdown.contains(e.target) && userAvatar && !userAvatar.contains(e.target)) {
      closeDropdown()
    }
  })
})

// 搜索处理
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ name: 'Search', query: { keyword: searchKeyword.value } })
    closeDropdown()
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/')
  closeDropdown()
}
</script>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.navbar {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.navbar-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fb7299;
  font-size: 20px;
  font-weight: bold;
  text-decoration: none;
}

.logo-text {
  color: #fb7299;
}

.nav-menu {
  display: flex;
  gap: 20px;
}

.nav-item {
  color: #333;
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: color 0.2s;
}

.nav-item:hover {
  color: #fb7299;
}

.navbar-center {
  flex: 1;
  max-width: 400px;
  margin: 0 40px;
}

.search-box {
  display: flex;
  height: 36px;
}

.search-box input {
  flex: 1;
  padding: 0 16px;
  border: 1px solid #e5e7eb;
  border-radius: 18px 0 0 18px;
  outline: none;
  font-size: 14px;
}

.search-box input:focus {
  border-color: #fb7299;
}

.search-box button {
  padding: 0 20px;
  background-color: #fb7299;
  color: white;
  border: none;
  border-radius: 0 18px 18px 0;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.2s;
}

.search-box button:hover {
  background-color: #f56589;
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.auth-buttons {
  display: flex;
  gap: 12px;
}

.btn {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary {
  background-color: #fb7299;
  color: white;
  border: none;
}

.btn-primary:hover {
  background-color: #f56589;
}

.btn-secondary {
  background-color: white;
  color: #333;
  border: 1px solid #e5e7eb;
}

.btn-secondary:hover {
  border-color: #fb7299;
  color: #fb7299;
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 16px;
}

.upload-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background-color: #fb7299;
  color: white;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: background-color 0.2s;
}

.upload-btn:hover {
  background-color: #f56589;
}

.upload-btn .icon {
  font-size: 18px;
  line-height: 1;
}

.dropdown {
  position: relative;
  display: inline-block;
}

.user-avatar {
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
  cursor: pointer;
  transition: all 0.2s ease;
  border: 2px solid transparent;
}

.user-avatar:hover {
  transform: scale(1.1);
  border-color: rgba(251, 114, 153, 0.3);
  box-shadow: 0 2px 8px rgba(251, 114, 153, 0.3);
}

.dropdown-menu {
  position: absolute;
  right: 0;
  top: 100%;
  margin-top: 8px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  min-width: 200px;
  z-index: 1001;
  overflow: hidden;
  animation: dropdownFadeIn 0.2s ease-out forwards;
  transform-origin: top right;
  transform: scale(0.95) translateY(-5px);
  opacity: 0;
  visibility: hidden;
}

/* 添加下拉菜单的淡入动画 */
@keyframes dropdownFadeIn {
  0% {
    transform: scale(0.95) translateY(-5px);
    opacity: 0;
    visibility: hidden;
  }
  100% {
    transform: scale(1) translateY(0);
    opacity: 1;
    visibility: visible;
  }
}

.dropdown-menu {
  /* 移除之前的过渡效果，使用动画 */
}

.dropdown-item {
  padding: 12px 20px;
  font-size: 14px;
  color: #333;
  cursor: pointer;
  transition: all 0.2s ease;
  text-decoration: none;
  display: block;
  position: relative;
  overflow: hidden;
}

.dropdown-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  width: 3px;
  background-color: #fb7299;
  transform: scaleY(0);
  transition: transform 0.2s ease;
}

.dropdown-item:hover {
  background-color: #f8f9fa;
  padding-left: 24px;
}

.dropdown-item:hover::before {
  transform: scaleY(1);
}

.dropdown-item.logout {
  color: #f56c6c;
}

.dropdown-item.logout:hover {
  background-color: rgba(245, 108, 108, 0.1);
}

.dropdown-item.logout::before {
  background-color: #f56c6c;
}

.dropdown-divider {
  height: 1px;
  background-color: #e5e7eb;
  margin: 8px 0;
  transition: all 0.2s ease;
}

.admin-item {
  color: #67c23a;
}

.admin-item:hover {
  background-color: rgba(103, 194, 58, 0.1);
}

.admin-item::before {
  background-color: #67c23a;
}

.main-content {
  flex: 1;
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  width: 100%;
}

/* 管理页面内容样式 */
.main-content.admin-content {
  max-width: 100%;
  margin: 0;
  padding: 0;
  width: 100%;
}

/* 管理页面容器样式 */
.admin-content .app-container {
  background-color: #f5f7fa;
}

.footer {
  background-color: #fff;
  border-top: 1px solid #e5e7eb;
  padding: 20px 0;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  font-size: 14px;
  line-height: 1.5;
  color: #333;
  background-color: #f5f7fa;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
