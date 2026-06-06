<template>
  <div class="admin-container">
    <!-- 侧边导航栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <h2>管理中心</h2>
        <p>欢迎管理员</p>
      </div>
      
      <nav class="sidebar-nav">
        <el-menu :default-active="activeTab" class="el-menu-vertical-demo">
          <el-menu-item index="pending-videos" @click="activeTab = 'pending-videos'">
            <span>待审核视频</span>
          </el-menu-item>
          <el-menu-item index="all-videos" @click="activeTab = 'all-videos'">
            <span>所有视频</span>
          </el-menu-item>
          <el-menu-item index="users" @click="activeTab = 'users'">
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="danmus" @click="activeTab = 'danmus'">
            <span>弹幕管理</span>
          </el-menu-item>
        </el-menu>
      </nav>
    </aside>
    
    <!-- 主内容区 -->
    <main class="admin-main">
      <!-- 页面标题 -->
      <div class="main-header">
        <h1>{{ pageTitle }}</h1>
      </div>
      
      <!-- 内容区域 -->
      <div class="main-content">
        <!-- 待审核视频 -->
        <div v-if="activeTab === 'pending-videos'" class="content-section">
          <div v-if="isLoading" class="loading">
            <el-skeleton :rows="10" animated />
          </div>
          
          <div v-else-if="error" class="error-message">
            {{ error }}
          </div>
          
          <div v-else-if="pendingVideos.length > 0" class="video-list">
            <div v-for="video in pendingVideos" :key="video.id" class="admin-video-item">
              <div class="video-basic-info">
                <h3 class="video-title">{{ video.title }}</h3>
                <p class="video-meta">
                  <span class="meta-item">视频ID: {{ video.id }}</span>
                  <span class="meta-item">上传者ID: {{ video.userId }}</span>
                  <span class="meta-item">上传时间: {{ formatDate(video.createdAt) }}</span>
                </p>
              </div>
              
              <div class="video-actions">
                <el-button type="primary" @click="viewPendingVideo(video)">查看</el-button>
                <el-button type="success" @click="approveVideo(video.id)">通过</el-button>
                <el-button type="danger" @click="rejectVideo(video.id)">拒绝</el-button>
              </div>
            </div>
          </div>
          
          <div v-else class="empty-videos">
            <el-empty description="暂无待审核视频" />
          </div>
        </div>
        
        <!-- 所有视频 -->
        <div v-else-if="activeTab === 'all-videos'" class="content-section">
          <div class="content-header">
            <el-button type="primary" @click="showAddVideoDialog = true">新增视频</el-button>
          </div>
          
          <div v-if="isLoadingAllVideos" class="loading">
            <el-skeleton :rows="10" animated />
          </div>
          
          <div v-else-if="error" class="error-message">
            {{ error }}
          </div>
          
          <div v-else>
            <el-table :data="allVideos.records" border stripe style="width: 100%">
              <el-table-column prop="id" label="视频ID" width="80" />
              <el-table-column prop="title" label="视频标题" min-width="200" />
              <el-table-column prop="userId" label="上传者ID" width="100" />
              <el-table-column prop="viewCount" label="播放量" width="100" />
              <el-table-column prop="likeCount" label="点赞数" width="100" />
              <el-table-column prop="commentCount" label="评论数" width="100" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : scope.row.status === 2 ? 'danger' : 'warning'">
                    {{ scope.row.status === 1 ? '已通过' : scope.row.status === 2 ? '已拒绝' : '待审核' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180">
                <template #default="scope">
                  {{ formatDate(scope.row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="220" fixed="right">
                <template #default="scope">
                  <el-button-group size="small">
                      <el-button type="primary" @click="viewVideo(scope.row)">查看</el-button>
                      <el-button type="success" @click="showEditVideoDialog(scope.row)">编辑</el-button>
                      <el-button type="danger" @click="deleteVideo(scope.row.id)">删除</el-button>
                      <el-button type="warning" @click="takeDownVideo(scope.row.id)" v-if="scope.row.status === 1">下架</el-button>
                    </el-button-group>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div class="pagination">
              <el-pagination
                v-model:current-page="currentPage"
                v-model:page-size="pageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="allVideos.total"
                @size-change="handleSizeChange"
                @current-change="handleCurrentChange"
              />
            </div>
          </div>
          
          <!-- 视频详情弹窗 -->
          <el-dialog v-if="showVideoDetail" v-model="showVideoDetail" title="视频详情" width="900px" center destroy-on-close>
            <div v-if="currentVideo" class="video-detail">
              <!-- 视频播放区域 -->
              <div class="video-player-container">
                <video 
                  :src="currentVideo.videoUrl || 'https://sample-videos.com/video123/mp4/720/big_buck_bunny_720p_1mb.mp4'" 
                  controls 
                  width="100%" 
                  height="auto"
                  style="max-height: 450px; border-radius: 8px;"
                >
                  您的浏览器不支持HTML5视频播放。
                </video>
              </div>
              
              <!-- 视频信息区域 -->
              <div class="video-info-container">
                <h3 class="video-title">{{ currentVideo.title }}</h3>
                
                <div class="video-meta-info">
                  <el-row :gutter="20">
                    <el-col :span="8">
                      <p><strong>视频ID:</strong> {{ currentVideo.id }}</p>
                    </el-col>
                    <el-col :span="8">
                      <p><strong>上传者ID:</strong> {{ currentVideo.userId }}</p>
                    </el-col>
                    <el-col :span="8">
                      <p><strong>播放量:</strong> {{ currentVideo.viewCount }}</p>
                    </el-col>
                    <el-col :span="8">
                      <p><strong>点赞数:</strong> {{ currentVideo.likeCount }}</p>
                    </el-col>
                    <el-col :span="8">
                      <p><strong>评论数:</strong> {{ currentVideo.commentCount }}</p>
                    </el-col>
                    <el-col :span="8">
                      <p><strong>状态:</strong> 
                        <el-tag :type="currentVideo.status === 1 ? 'success' : currentVideo.status === 2 ? 'danger' : 'warning'">
                          {{ currentVideo.status === 1 ? '已通过' : currentVideo.status === 2 ? '已拒绝' : '待审核' }}
                        </el-tag>
                      </p>
                    </el-col>
                    <el-col :span="12">
                      <p><strong>创建时间:</strong> {{ formatDate(currentVideo.createdAt) }}</p>
                    </el-col>
                    <el-col :span="12">
                      <p><strong>分类ID:</strong> {{ currentVideo.categoryId || '未分类' }}</p>
                    </el-col>
                  </el-row>
                </div>
                
                <div class="video-description">
                  <strong>视频描述:</strong>
                  <p>{{ currentVideo.description || '暂无描述' }}</p>
                </div>
              </div>
            </div>
          </el-dialog>
          
          <!-- 新增/编辑视频弹窗 -->
          <el-dialog v-model="showAddVideoDialog" :title="editingVideo ? '编辑视频' : '新增视频'" width="600px">
            <el-form :model="videoForm" label-width="100px">
              <el-form-item label="视频标题" required>
                <el-input v-model="videoForm.title" placeholder="请输入视频标题" />
              </el-form-item>
              <el-form-item label="视频描述">
                <el-input v-model="videoForm.description" type="textarea" rows="4" placeholder="请输入视频描述" />
              </el-form-item>
              <el-form-item label="分类ID">
                <el-input v-model="videoForm.categoryId" type="number" placeholder="请输入分类ID" />
              </el-form-item>
              <el-form-item label="视频URL">
                <el-input v-model="videoForm.videoUrl" placeholder="请输入视频URL" />
              </el-form-item>
              <el-form-item label="封面URL">
                <el-input v-model="videoForm.coverUrl" placeholder="请输入封面URL" />
              </el-form-item>
              <el-form-item label="视频时长(秒)">
                <el-input v-model="videoForm.duration" type="number" placeholder="请输入视频时长" />
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="videoForm.status" placeholder="请选择状态">
                  <el-option label="待审核" value="0" />
                  <el-option label="已通过" value="1" />
                  <el-option label="已拒绝" value="2" />
                </el-select>
              </el-form-item>
            </el-form>
            
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="showAddVideoDialog = false">取消</el-button>
                <el-button type="primary" @click="submitVideoForm">确定</el-button>
              </span>
            </template>
          </el-dialog>
        </div>
        
        <!-- 用户管理 -->
        <div v-else-if="activeTab === 'users'" class="content-section">
          <div class="content-header">
            <h2>用户管理</h2>
          </div>
          
          <div v-if="isLoadingUsers" class="loading">
            <el-skeleton :rows="10" animated />
          </div>
          
          <div v-else-if="error" class="error-message">
            {{ error }}
          </div>
          
          <div v-else>
            <el-table :data="users.records" border stripe style="width: 100%">
              <el-table-column prop="id" label="用户ID" width="80" />
              <el-table-column prop="username" label="用户名" min-width="120" />
              <el-table-column prop="nickname" label="昵称" min-width="120" />
              <el-table-column prop="email" label="邮箱" min-width="150" />
              <el-table-column prop="phone" label="手机号" min-width="120" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : scope.row.status === 0 ? 'danger' : 'warning'">
                    {{ scope.row.status === 1 ? '正常' : scope.row.status === 0 ? '禁用' : '封禁' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="role" label="角色" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.role === 2 ? 'danger' : scope.row.role === 1 ? 'success' : 'info'">
                    {{ scope.row.role === 2 ? '管理员' : scope.row.role === 1 ? 'UP主' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180">
                <template #default="scope">
                  {{ formatDate(scope.row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="250" fixed="right">
                <template #default="scope">
                  <el-button-group size="small">
                    <el-button type="primary" @click="viewUser(scope.row)">查看</el-button>
                    <el-button type="success" @click="showEditUserDialog(scope.row)">编辑</el-button>
                    <el-button 
                      :type="scope.row.status === 1 ? 'danger' : 'warning'" 
                      @click="updateUserStatus(scope.row.id, scope.row.status === 1 ? 0 : 1)"
                    >
                      {{ scope.row.status === 1 ? '禁用' : '启用' }}
                    </el-button>
                    <el-button type="danger" @click="deleteUser(scope.row.id)">删除</el-button>
                  </el-button-group>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div class="pagination">
              <el-pagination
                v-model:current-page="currentUserPage"
                v-model:page-size="userPageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="users.total"
                @size-change="handleUserSizeChange"
                @current-change="handleUserCurrentChange"
              />
            </div>
          </div>
          
          <!-- 用户详情弹窗 -->
          <el-dialog v-if="showUserDetail" v-model="showUserDetail" title="用户详情" width="800px" center destroy-on-close>
            <div v-if="currentUserDetail" class="user-detail">
              <el-row :gutter="20">
                <el-col :span="8">
                  <p><strong>用户ID:</strong> {{ currentUserDetail.id }}</p>
                  <p><strong>用户名:</strong> {{ currentUserDetail.username }}</p>
                  <p><strong>昵称:</strong> {{ currentUserDetail.nickname || '未设置' }}</p>
                  <p><strong>邮箱:</strong> {{ currentUserDetail.email }}</p>
                  <p><strong>手机号:</strong> {{ currentUserDetail.phone || '未设置' }}</p>
                </el-col>
                <el-col :span="8">
                  <p><strong>性别:</strong> {{ currentUserDetail.gender === 1 ? '男' : currentUserDetail.gender === 2 ? '女' : '未知' }}</p>
                  <p><strong>生日:</strong> {{ currentUserDetail.birthdate ? formatDate(currentUserDetail.birthdate) : '未设置' }}</p>
                  <p><strong>状态:</strong> 
                    <el-tag :type="currentUserDetail.status === 1 ? 'success' : currentUserDetail.status === 0 ? 'danger' : 'warning'">
                      {{ currentUserDetail.status === 1 ? '正常' : currentUserDetail.status === 0 ? '禁用' : '封禁' }}
                    </el-tag>
                  </p>
                  <p><strong>角色:</strong> 
                    <el-tag :type="currentUserDetail.role === 2 ? 'danger' : currentUserDetail.role === 1 ? 'success' : 'info'">
                      {{ currentUserDetail.role === 2 ? '管理员' : currentUserDetail.role === 1 ? 'UP主' : '普通用户' }}
                    </el-tag>
                  </p>
                </el-col>
                <el-col :span="8">
                  <p><strong>创建时间:</strong> {{ formatDate(currentUserDetail.createdAt) }}</p>
                  <p><strong>更新时间:</strong> {{ formatDate(currentUserDetail.updatedAt) }}</p>
                </el-col>
              </el-row>
              <div class="user-bio" v-if="currentUserDetail.bio">
                <strong>个人简介:</strong>
                <p>{{ currentUserDetail.bio }}</p>
              </div>
            </div>
          </el-dialog>
          
          <!-- 编辑用户弹窗 -->
          <el-dialog v-model="showEditUserDialogVisible" :title="'编辑用户'" width="600px">
            <el-form :model="editUserForm" label-width="100px">
              <el-form-item label="用户名" required disabled>
                <el-input v-model="editUserForm.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="editUserForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="邮箱" required>
                <el-input v-model="editUserForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="editUserForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="性别">
                <el-select v-model="editUserForm.gender" placeholder="请选择性别">
                  <el-option label="未知" value="0" />
                  <el-option label="男" value="1" />
                  <el-option label="女" value="2" />
                </el-select>
              </el-form-item>
              <el-form-item label="生日">
                <el-date-picker 
                  v-model="editUserForm.birthdate" 
                  type="date" 
                  placeholder="选择生日" 
                  style="width: 100%"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
              <el-form-item label="个人简介">
                <el-input v-model="editUserForm.bio" type="textarea" rows="4" placeholder="请输入个人简介" />
              </el-form-item>
              <el-form-item label="状态" required>
                <el-select v-model="editUserForm.status" placeholder="请选择状态">
                  <el-option label="禁用" value="0" />
                  <el-option label="正常" value="1" />
                  <el-option label="封禁" value="2" />
                </el-select>
              </el-form-item>
              <el-form-item label="角色" required>
                <el-select v-model="editUserForm.role" placeholder="请选择角色">
                  <el-option label="普通用户" value="0" />
                  <el-option label="UP主" value="1" />
                  <el-option label="管理员" value="2" />
                </el-select>
              </el-form-item>
            </el-form>
            
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="showEditUserDialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitEditUserForm">确定</el-button>
              </span>
            </template>
          </el-dialog>
        </div>
        
        <!-- 弹幕管理 -->
        <div v-else-if="activeTab === 'danmus'" class="content-section">
          <div class="content-header">
            <h2>弹幕管理</h2>
            <el-button type="primary" @click="showAddDanmuDialog = true">
              新增弹幕
            </el-button>
          </div>
          
          <!-- 搜索和筛选 -->
          <div class="search-filter">
            <el-input
              v-model="danmuSearchKeyword"
              placeholder="搜索弹幕内容"
              style="width: 200px; margin-right: 10px"
              @keyup.enter="fetchDanmus"
            >
              <template #append>
                <el-button @click="fetchDanmus">
                  搜索
                </el-button>
              </template>
            </el-input>
            <el-select
              v-model="danmuStatusFilter"
              placeholder="筛选状态"
              style="width: 120px; margin-right: 10px"
              @change="fetchDanmus"
            >
              <el-option label="全部" value="" />
              <el-option label="正常" value="1" />
              <el-option label="屏蔽" value="2" />
            </el-select>
            <el-input
              v-model="danmuVideoIdFilter"
              type="number"
              placeholder="视频ID"
              style="width: 120px"
              @keyup.enter="fetchDanmus"
            >
              <template #append>
                <el-button @click="fetchDanmus">
                  筛选
                </el-button>
              </template>
            </el-input>
          </div>
          
          <div v-if="isLoadingDanmus" class="loading">
            <el-skeleton :rows="10" animated />
          </div>
          
          <div v-else-if="danmuError" class="error-message">
            {{ danmuError }}
          </div>
          
          <div v-else>
            <el-table :data="danmus.records" border stripe style="width: 100%">
              <el-table-column prop="id" label="弹幕ID" width="80" />
              <el-table-column prop="content" label="内容" min-width="200" />
              <el-table-column prop="videoId" label="视频ID" width="100" />
              <el-table-column prop="userId" label="用户ID" width="100" />
              <el-table-column prop="time" label="时间" width="100">
                <template #default="scope">
                  {{ scope.row.time }}秒
                </template>
              </el-table-column>
              <el-table-column prop="color" label="颜色" width="120">
                <template #default="scope">
                  <div style="display: flex; align-items: center;">
                    <span style="display: inline-block; width: 20px; height: 20px; border-radius: 50%; margin-right: 8px;" :style="{ backgroundColor: scope.row.color }"></span>
                    {{ scope.row.color }}
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="type" label="类型" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.type === 0 ? 'info' : scope.row.type === 1 ? 'success' : 'warning'">
                    {{ scope.row.type === 0 ? '滚动' : scope.row.type === 1 ? '顶部' : '底部' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                    {{ scope.row.status === 1 ? '正常' : '屏蔽' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180">
                <template #default="scope">
                  {{ formatDate(scope.row.createdAt) }}
                </template>
              </el-table-column>
              <el-table-column label="操作" width="300" fixed="right">
                <template #default="scope">
                  <el-button-group size="small">
                    <el-button type="primary" @click="viewDanmu(scope.row)">
                      查看
                    </el-button>
                    <el-button type="success" @click="showEditDanmuDialog(scope.row)">
                      编辑
                    </el-button>
                    <el-button 
                      :type="scope.row.status === 1 ? 'danger' : 'warning'" 
                      @click="updateDanmuStatus(scope.row.id, scope.row.status === 1 ? 2 : 1)"
                    >
                      {{ scope.row.status === 1 ? '屏蔽' : '恢复' }}
                    </el-button>
                    <el-button type="danger" @click="deleteDanmu(scope.row.id)">
                      删除
                    </el-button>
                  </el-button-group>
                </template>
              </el-table-column>
            </el-table>
            
            <!-- 分页 -->
            <div class="pagination">
              <el-pagination
                v-model:current-page="currentDanmuPage"
                v-model:page-size="danmuPageSize"
                :page-sizes="[10, 20, 50, 100]"
                layout="total, sizes, prev, pager, next, jumper"
                :total="danmus.total"
                @size-change="handleDanmuSizeChange"
                @current-change="handleDanmuCurrentChange"
              />
            </div>
          </div>
          
          <!-- 弹幕详情弹窗 -->
          <el-dialog v-if="showDanmuDetail" v-model="showDanmuDetail" title="弹幕详情" width="600px" center destroy-on-close>
            <div v-if="currentDanmuDetail" class="danmu-detail">
              <el-row :gutter="20">
                <el-col :span="8">
                  <p><strong>弹幕ID:</strong> {{ currentDanmuDetail.id }}</p>
                  <p><strong>内容:</strong> {{ currentDanmuDetail.content }}</p>
                  <p><strong>视频ID:</strong> {{ currentDanmuDetail.videoId }}</p>
                  <p><strong>用户ID:</strong> {{ currentDanmuDetail.userId }}</p>
                </el-col>
                <el-col :span="8">
                  <p><strong>时间:</strong> {{ currentDanmuDetail.time }}秒</p>
                  <p><strong>颜色:</strong> 
                    <span style="display: inline-block; width: 20px; height: 20px; border-radius: 50%; margin-right: 8px;" :style="{ backgroundColor: currentDanmuDetail.color }"></span>
                    {{ currentDanmuDetail.color }}
                  </p>
                  <p><strong>类型:</strong> 
                    <el-tag :type="currentDanmuDetail.type === 0 ? 'info' : currentDanmuDetail.type === 1 ? 'success' : 'warning'">
                      {{ currentDanmuDetail.type === 0 ? '滚动' : currentDanmuDetail.type === 1 ? '顶部' : '底部' }}
                    </el-tag>
                  </p>
                  <p><strong>状态:</strong> 
                    <el-tag :type="currentDanmuDetail.status === 1 ? 'success' : 'danger'">
                      {{ currentDanmuDetail.status === 1 ? '正常' : '屏蔽' }}
                    </el-tag>
                  </p>
                </el-col>
                <el-col :span="8">
                  <p><strong>创建时间:</strong> {{ formatDate(currentDanmuDetail.createdAt) }}</p>
                  <p><strong>更新时间:</strong> {{ formatDate(currentDanmuDetail.updatedAt) }}</p>
                </el-col>
              </el-row>
            </div>
          </el-dialog>
          
          <!-- 编辑弹幕弹窗 -->
          <el-dialog v-model="showAddDanmuDialog" :title="editingDanmu ? '编辑弹幕' : '新增弹幕'" width="600px">
            <el-form :model="danmuForm" label-width="100px">
              <el-form-item label="内容" required>
                <el-input v-model="danmuForm.content" placeholder="请输入弹幕内容" />
              </el-form-item>
              <el-form-item label="视频ID" required>
                <el-input v-model="danmuForm.videoId" type="number" placeholder="请输入视频ID" />
              </el-form-item>
              <el-form-item label="用户ID" required>
                <el-input v-model="danmuForm.userId" type="number" placeholder="请输入用户ID" />
              </el-form-item>
              <el-form-item label="时间" required>
                <el-input v-model="danmuForm.time" type="number" placeholder="请输入时间（秒）" />
              </el-form-item>
              <el-form-item label="颜色">
                <el-color-picker v-model="danmuForm.color" show-alpha />
              </el-form-item>
              <el-form-item label="类型" required>
                <el-select v-model="danmuForm.type" placeholder="请选择弹幕类型">
                  <el-option label="滚动弹幕" value="0" />
                  <el-option label="顶部弹幕" value="1" />
                  <el-option label="底部弹幕" value="2" />
                </el-select>
              </el-form-item>
              <el-form-item label="状态" required>
                <el-select v-model="danmuForm.status" placeholder="请选择状态">
                  <el-option label="正常" value="1" />
                  <el-option label="屏蔽" value="2" />
                </el-select>
              </el-form-item>
            </el-form>
            
            <template #footer>
              <span class="dialog-footer">
                <el-button @click="showAddDanmuDialog = false">取消</el-button>
                <el-button type="primary" @click="submitDanmuForm">确定</el-button>
              </span>
            </template>
          </el-dialog>
        </div>
      </div>
    </main>
    
    <!-- 待审核视频详情弹窗 -->
    <div v-if="showPendingVideoDetail" class="pending-video-dialog-overlay">
      <div class="pending-video-dialog">
        <div class="dialog-header">
            <h2 class="dialog-title">待审核视频详情</h2>
            <el-button type="text" class="dialog-close" @click="showPendingVideoDetail = false">关闭</el-button>
          </div>
        <div class="dialog-body">
          <div v-if="currentPendingVideo" class="video-detail">
            <!-- 视频播放区域 -->
            <div class="video-player-container">
              <video 
                :src="currentPendingVideo.videoUrl || 'https://sample-videos.com/video123/mp4/720/big_buck_bunny_720p_1mb.mp4'" 
                controls 
                width="100%" 
                height="auto"
                style="max-height: 450px; border-radius: 8px;"
              >
                您的浏览器不支持HTML5视频播放。
              </video>
            </div>
            
            <!-- 视频信息区域 -->
            <div class="video-info-container">
              <h3 class="video-title">{{ currentPendingVideo.title }}</h3>
              
              <div class="video-meta-info">
                <el-row :gutter="20">
                  <el-col :span="8">
                    <p><strong>视频ID:</strong> {{ currentPendingVideo.id }}</p>
                  </el-col>
                  <el-col :span="8">
                    <p><strong>上传者ID:</strong> {{ currentPendingVideo.userId }}</p>
                  </el-col>
                  <el-col :span="8">
                    <p><strong>播放量:</strong> {{ currentPendingVideo.viewCount }}</p>
                  </el-col>
                  <el-col :span="8">
                    <p><strong>点赞数:</strong> {{ currentPendingVideo.likeCount }}</p>
                  </el-col>
                  <el-col :span="8">
                    <p><strong>评论数:</strong> {{ currentPendingVideo.commentCount }}</p>
                  </el-col>
                  <el-col :span="8">
                    <p><strong>状态:</strong> 
                      <el-tag :type="'warning'">
                        待审核
                      </el-tag>
                    </p>
                  </el-col>
                  <el-col :span="12">
                    <p><strong>创建时间:</strong> {{ formatDate(currentPendingVideo.createdAt) }}</p>
                  </el-col>
                  <el-col :span="12">
                    <p><strong>分类ID:</strong> {{ currentPendingVideo.categoryId || '未分类' }}</p>
                  </el-col>
                </el-row>
              </div>
              
              <div class="video-description">
                <strong>视频描述:</strong>
                <p>{{ currentPendingVideo.description || '暂无描述' }}</p>
              </div>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <el-button @click="showPendingVideoDetail = false">取消</el-button>
          <el-button type="danger" @click="rejectVideoWithClose(currentPendingVideo.id)">拒绝</el-button>
          <el-button type="success" @click="approveVideoWithClose(currentPendingVideo.id)">通过</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { ElMenu, ElMenuItem, ElSkeleton, ElEmpty, ElButton, ElMessage, ElTable, ElTableColumn, ElPagination, ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElTag, ElRow, ElCol, ElDatePicker } from 'element-plus'

import { useVideoStore } from '../store/video'
import { useUserStore } from '../store/user'

const videoStore = useVideoStore()
const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('pending-videos')

// 待审核视频列表
const pendingVideos = ref([])
const isLoading = ref(false)
const error = ref(null)

// 待审核视频相关
const showPendingVideoDetail = ref(false)
const currentPendingVideo = ref(null)

// 所有视频相关
const allVideos = ref({ records: [], total: 0 })
const isLoadingAllVideos = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const showVideoDetail = ref(false)
const currentVideo = ref(null)
const showAddVideoDialog = ref(false)
const editingVideo = ref(false)
const videoForm = ref({
  title: '',
  description: '',
  categoryId: null,
  videoUrl: '',
  coverUrl: '',
  duration: 0,
  status: 0
})

// 用户管理相关
const users = ref({ records: [], total: 0 })
const isLoadingUsers = ref(false)
const currentUserPage = ref(1)
const userPageSize = ref(10)
const showUserDetail = ref(false)
const currentUserDetail = ref(null)
const showEditUserDialogVisible = ref(false)
const editUserForm = ref({
  id: null,
  username: '',
  nickname: '',
  email: '',
  phone: '',
  gender: 0,
  birthdate: null,
  bio: '',
  status: 1,
  role: 0
})

// 页面标题，根据当前激活的标签页动态变化
const pageTitle = computed(() => {
  const titles = {
    'pending-videos': '待审核视频',
    'all-videos': '所有视频',
    'users': '用户管理',
    'settings': '系统设置'
  }
  return titles[activeTab.value] || '管理中心'
})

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

// 审核通过视频
const approveVideo = async (videoId) => {
  try {
    const success = await videoStore.auditVideo(videoId, 1) // 1表示通过
    if (success) {
      ElMessage.success('视频审核通过')
      // 从列表中移除已审核的视频
      pendingVideos.value = pendingVideos.value.filter(v => v.id !== videoId)
    } else {
      ElMessage.error('视频审核失败')
    }
  } catch (err) {
    ElMessage.error('视频审核失败')
    console.error(err)
  }
}

// 拒绝视频
const rejectVideo = async (videoId) => {
  try {
    const success = await videoStore.auditVideo(videoId, 2) // 2表示拒绝
    if (success) {
      ElMessage.success('视频已拒绝')
      // 从列表中移除已审核的视频
      pendingVideos.value = pendingVideos.value.filter(v => v.id !== videoId)
    } else {
      ElMessage.error('视频审核失败')
    }
  } catch (err) {
    ElMessage.error('视频审核失败')
    console.error(err)
  }
}

// 拒绝视频并关闭弹窗
const rejectVideoWithClose = async (videoId) => {
  try {
    const success = await videoStore.auditVideo(videoId, 2) // 2表示拒绝
    if (success) {
      ElMessage.success('视频已拒绝')
      // 从列表中移除已审核的视频
      pendingVideos.value = pendingVideos.value.filter(v => v.id !== videoId)
      // 关闭弹窗
      showPendingVideoDetail.value = false
      currentPendingVideo.value = null
    } else {
      ElMessage.error('视频审核失败')
    }
  } catch (err) {
    ElMessage.error('视频审核失败')
    console.error(err)
  }
}

// 通过视频并关闭弹窗
const approveVideoWithClose = async (videoId) => {
  try {
    const success = await videoStore.auditVideo(videoId, 1) // 1表示通过
    if (success) {
      ElMessage.success('视频已通过')
      // 从列表中移除已审核的视频
      pendingVideos.value = pendingVideos.value.filter(v => v.id !== videoId)
      // 关闭弹窗
      showPendingVideoDetail.value = false
      currentPendingVideo.value = null
    } else {
      ElMessage.error('视频审核失败')
    }
  } catch (err) {
    ElMessage.error('视频审核失败')
    console.error(err)
  }
}

// 获取待审核视频
const fetchPendingVideos = async () => {
  isLoading.value = true
  error.value = null
  
  try {
    const videos = await videoStore.fetchPendingVideos()
    pendingVideos.value = videos
  } catch (err) {
    error.value = '获取待审核视频失败'
    console.error(err)
  } finally {
    isLoading.value = false
  }
}

// 获取所有视频列表
const fetchAllVideos = async () => {
  isLoadingAllVideos.value = true
  error.value = null
  try {
    const result = await videoStore.fetchAllVideos(currentPage.value, pageSize.value)
    allVideos.value = result
  } catch (err) {
    error.value = '获取所有视频失败'
    console.error(err)
  } finally {
    isLoadingAllVideos.value = false
  }
}

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  fetchAllVideos()
}

// 当前页变化
const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchAllVideos()
}

// 查看待审核视频详情
const viewPendingVideo = async (video) => {
  try {
    console.log('点击查看待审核视频:', video.id)
    
    // 直接设置当前视频并显示弹窗
    currentPendingVideo.value = video
    showPendingVideoDetail.value = true
    console.log('显示待审核视频详情弹窗:', showPendingVideoDetail.value)
  } catch (err) {
    ElMessage.error('获取视频详情失败')
    console.error(err)
  }
}

// 查看视频详情
const viewVideo = async (video) => {
  try {
    // 调用API获取完整的视频详情，确保包含videoUrl等必要信息
    const fullVideo = await videoStore.fetchVideoDetail(video.id)
    currentVideo.value = fullVideo
    showVideoDetail.value = true
  } catch (err) {
    ElMessage.error('获取视频详情失败')
    console.error(err)
  }
}

// 显示编辑视频弹窗
const showEditVideoDialog = async (video) => {
  editingVideo.value = true
  // 克隆视频对象，避免直接修改原数据
  videoForm.value = {
    ...video,
    categoryId: video.categoryId || null,
    duration: video.duration || 0,
    status: video.status || 0
  }
  showAddVideoDialog.value = true
}

// 提交视频表单（新增/编辑）
const submitVideoForm = async () => {
  try {
    let success
    if (editingVideo.value) {
      // 编辑视频
      success = await videoStore.updateVideo(videoForm.value.id, videoForm.value)
    } else {
      // 新增视频
      success = await videoStore.createVideo(videoForm.value)
    }
    
    if (success) {
      ElMessage.success(editingVideo.value ? '视频编辑成功' : '视频新增成功')
      showAddVideoDialog.value = false
      // 重置表单
      resetVideoForm()
      // 重新获取视频列表
      fetchAllVideos()
    } else {
      ElMessage.error(editingVideo.value ? '视频编辑失败' : '视频新增失败')
    }
  } catch (err) {
    ElMessage.error(editingVideo.value ? '视频编辑失败' : '视频新增失败')
    console.error(err)
  }
}

// 重置视频表单
const resetVideoForm = () => {
  videoForm.value = {
    title: '',
    description: '',
    categoryId: null,
    videoUrl: '',
    coverUrl: '',
    duration: 0,
    status: 0
  }
  editingVideo.value = false
}

// 删除视频
const deleteVideo = async (videoId) => {
  try {
    const success = await videoStore.deleteVideo(videoId)
    if (success) {
      ElMessage.success('视频删除成功')
      // 重新获取视频列表
      fetchAllVideos()
    } else {
      ElMessage.error('视频删除失败')
    }
  } catch (err) {
    ElMessage.error('视频删除失败')
    console.error(err)
  }
}

// 下架视频
const takeDownVideo = async (videoId) => {
  try {
    const success = await videoStore.takeDownVideo(videoId)
    if (success) {
      ElMessage.success('视频下架成功')
      // 重新获取视频列表
      fetchAllVideos()
    } else {
      ElMessage.error('视频下架失败')
    }
  } catch (err) {
    ElMessage.error('视频下架失败')
    console.error(err)
  }
}

// 获取用户列表
const fetchUsers = async () => {
  isLoadingUsers.value = true
  error.value = null
  try {
    const result = await userStore.fetchUsers(currentUserPage.value, userPageSize.value)
    users.value = result
  } catch (err) {
    error.value = '获取用户列表失败'
    console.error(err)
  } finally {
    isLoadingUsers.value = false
  }
}

// 查看用户详情
const viewUser = async (user) => {
  try {
    const fullUser = await userStore.fetchUserDetail(user.id)
    currentUserDetail.value = fullUser
    showUserDetail.value = true
  } catch (err) {
    ElMessage.error('获取用户详情失败')
    console.error(err)
  }
}

// 显示编辑用户弹窗
const showEditUserDialog = (user) => {
  editUserForm.value = {
    ...user,
    birthdate: user.birthdate ? new Date(user.birthdate).toISOString().split('T')[0] : null
  }
  showEditUserDialogVisible.value = true
}

// 更新用户状态
const updateUserStatus = async (userId, status) => {
  try {
    const success = await userStore.updateUserStatus(userId, status)
    if (success) {
      ElMessage.success(`用户已${status === 1 ? '启用' : '禁用'}`)
      fetchUsers()
    } else {
      ElMessage.error('更新用户状态失败')
    }
  } catch (err) {
    ElMessage.error('更新用户状态失败')
    console.error(err)
  }
}

// 删除用户
const deleteUser = async (userId) => {
  try {
    const success = await userStore.deleteUser(userId)
    if (success) {
      ElMessage.success('用户删除成功')
      fetchUsers()
    } else {
      ElMessage.error('用户删除失败')
    }
  } catch (err) {
    ElMessage.error('用户删除失败')
    console.error(err)
  }
}

// 提交编辑用户表单
const submitEditUserForm = async () => {
  try {
    const success = await userStore.updateUser(editUserForm.value.id, editUserForm.value)
    if (success) {
      ElMessage.success('用户信息更新成功')
      showEditUserDialogVisible.value = false
      fetchUsers()
    } else {
      ElMessage.error('用户信息更新失败')
    }
  } catch (err) {
    ElMessage.error('用户信息更新失败')
    console.error(err)
  }
}

// 用户分页大小变化
const handleUserSizeChange = (size) => {
  userPageSize.value = size
  fetchUsers()
}

// 用户当前页变化
const handleUserCurrentChange = (page) => {
  currentUserPage.value = page
  fetchUsers()
}

// 弹幕管理相关
const danmus = ref({ records: [], total: 0 })
const isLoadingDanmus = ref(false)
const danmuError = ref(null)
const currentDanmuPage = ref(1)
const danmuPageSize = ref(10)
const showDanmuDetail = ref(false)
const currentDanmuDetail = ref(null)
const showAddDanmuDialog = ref(false)
const editingDanmu = ref(false)
const danmuForm = ref({
  id: null,
  content: '',
  videoId: null,
  userId: null,
  time: 0,
  color: '#FFFFFF',
  type: 0,
  status: 1
})
const danmuSearchKeyword = ref('')
const danmuStatusFilter = ref('')
const danmuVideoIdFilter = ref('')

// 获取弹幕列表
const fetchDanmus = async () => {
  isLoadingDanmus.value = true
  danmuError.value = null
  try {
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', currentDanmuPage.value)
    params.append('size', danmuPageSize.value)
    
    if (danmuStatusFilter.value) {
      params.append('status', danmuStatusFilter.value)
    }
    
    if (danmuVideoIdFilter.value) {
      params.append('videoId', danmuVideoIdFilter.value)
    }
    
    if (danmuSearchKeyword.value) {
      params.append('keyword', danmuSearchKeyword.value)
    }
    
    const response = await fetch(`http://localhost:8081/api/admin/danmus?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    const result = await response.json()
    danmus.value = result
  } catch (err) {
    danmuError.value = '获取弹幕列表失败'
    console.error('获取弹幕列表失败:', err)
  } finally {
    isLoadingDanmus.value = false
  }
}

// 查看弹幕详情
const viewDanmu = (danmu) => {
  currentDanmuDetail.value = danmu
  showDanmuDetail.value = true
}

// 显示编辑弹幕弹窗
const showEditDanmuDialog = (danmu) => {
  danmuForm.value = { ...danmu }
  editingDanmu.value = true
  showAddDanmuDialog.value = true
}

// 更新弹幕状态
const updateDanmuStatus = async (danmuId, status) => {
  try {
    const response = await fetch(`http://localhost:8081/api/admin/danmu/${danmuId}/status?status=${status}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    const result = await response.text()
    if (result.includes('成功')) {
      ElMessage.success(`弹幕已${status === 1 ? '恢复' : '屏蔽'}`)
      fetchDanmus()
    } else {
      ElMessage.error('更新弹幕状态失败')
    }
  } catch (err) {
    ElMessage.error('更新弹幕状态失败')
    console.error(err)
  }
}

// 删除弹幕
const deleteDanmu = async (danmuId) => {
  try {
    const response = await fetch(`http://localhost:8081/api/admin/danmu/${danmuId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json'
      }
    })
    const result = await response.text()
    if (result.includes('成功')) {
      ElMessage.success('弹幕删除成功')
      fetchDanmus()
    } else {
      ElMessage.error('弹幕删除失败')
    }
  } catch (err) {
    ElMessage.error('弹幕删除失败')
    console.error(err)
  }
}

// 提交弹幕表单
const submitDanmuForm = async () => {
  try {
    const method = editingDanmu.value ? 'PUT' : 'POST'
    const url = editingDanmu.value 
      ? `http://localhost:8081/api/admin/danmu/${danmuForm.value.id}`
      : 'http://localhost:8081/api/admin/danmu'
    
    const response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(danmuForm.value)
    })
    
    const result = await response.text()
    if (result.includes('成功')) {
      ElMessage.success(editingDanmu.value ? '弹幕更新成功' : '弹幕添加成功')
      showAddDanmuDialog.value = false
      fetchDanmus()
      // 重置表单
      danmuForm.value = {
        id: null,
        content: '',
        videoId: null,
        userId: null,
        time: 0,
        color: '#FFFFFF',
        type: 0,
        status: 1
      }
      editingDanmu.value = false
    } else {
      ElMessage.error(editingDanmu.value ? '弹幕更新失败' : '弹幕添加失败')
    }
  } catch (err) {
    ElMessage.error(editingDanmu.value ? '弹幕更新失败' : '弹幕添加失败')
    console.error(err)
  }
}

// 弹幕分页大小变化
const handleDanmuSizeChange = (size) => {
  danmuPageSize.value = size
  fetchDanmus()
}

// 弹幕当前页变化
const handleDanmuCurrentChange = (page) => {
  currentDanmuPage.value = page
  fetchDanmus()
}

// 监听activeTab变化，当切换到"所有视频"、"用户管理"或"弹幕管理"标签页时，自动获取列表
watch(() => activeTab.value, (newTab) => {
  if (newTab === 'all-videos') {
    fetchAllVideos()
  } else if (newTab === 'users') {
    fetchUsers()
  } else if (newTab === 'danmus') {
    fetchDanmus()
  }
})

// 组件挂载时获取待审核视频
onMounted(() => {
  // 初始化用户状态
  userStore.initUser()
  // 检查是否已登录
  if (!userStore.isAuthenticated) {
    ElMessage.error('请登录后访问')
    // 这里可以添加跳转到登录页面的逻辑
  } else {
    fetchPendingVideos()
  }
})
</script>

<style scoped>
/* 全局样式 */
.admin-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  background-color: #f5f7fa;
  margin: 0 auto;
}

/* 侧边栏样式 */
.admin-sidebar {
  width: 240px;
  background-color: white;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  position: fixed;
  top: 60px;
  left: 0;
  bottom: 0;
  overflow-y: auto;
  z-index: 100;
}

.sidebar-header {
  padding: 24px;
  border-bottom: 1px solid #e5e7eb;
}

.sidebar-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.sidebar-header p {
  font-size: 14px;
  color: #909399;
}

.sidebar-nav {
  padding: 16px 0;
}

/* 主内容区样式 */
.admin-main {
  flex: 1;
  margin-left: 240px;
  padding: 24px;
  overflow-y: auto;
}

.main-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e7eb;
}

.main-header h1 {
  font-size: 28px;
  font-weight: 600;
  color: #333;
}

.main-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.content-section {
  padding: 24px;
}

/* 视频列表样式 */
.video-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.admin-video-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  transition: all 0.2s ease;
}

.admin-video-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.video-basic-info {
  flex: 1;
  min-width: 0;
}

.video-title {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.video-meta {
  font-size: 13px;
  color: #909399;
}

.video-meta .meta-item {
  margin-right: 16px;
}

.video-actions {
  display: flex;
  gap: 12px;
  margin-left: 20px;
}

/* 加载和错误状态 */
.loading {
  padding: 20px 0;
}

.error-message {
  color: #f56c6c;
  padding: 20px;
  text-align: center;
  background-color: #fef0f0;
  border-radius: 8px;
  margin-bottom: 16px;
}

/* 空状态 */
.empty-videos, .content-placeholder {
  padding: 60px 0;
  text-align: center;
}

/* 内容头部 */
.content-header {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: 20px;
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

/* 视频详情样式 */
.video-detail {
  padding: 20px 0;
}

.video-detail h3 {
  margin-bottom: 20px;
  color: #333;
}

.video-detail p {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.6;
}

/* 弹窗表单样式 */
.dialog-footer {
  text-align: right;
}

/* 表格操作按钮间距 */
.el-table .el-button + .el-button {
  margin-left: 8px;
}

/* 按钮组样式 */
.el-button-group {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

/* 视频详情弹窗样式 */
.video-player-container {
  margin-bottom: 20px;
  padding: 10px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  display: flex;
  justify-content: center;
  align-items: center;
}

.video-info-container {
  padding: 0 10px;
}

.video-info-container .video-title {
  margin-bottom: 16px;
  color: #333;
  font-size: 18px;
  font-weight: 600;
  line-height: 1.4;
}

.video-meta-info {
  margin-bottom: 16px;
}

.video-meta-info p {
  margin: 8px 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.video-meta-info strong {
  color: #333;
  margin-right: 8px;
}

.video-description {
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.video-description strong {
  color: #333;
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
}

.video-description p {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
  word-break: break-word;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .video-player-container {
    padding: 5px;
  }
  
  .video-info-container .video-title {
    font-size: 16px;
  }
  
  .video-meta-info p {
    font-size: 13px;
  }
}

/* 加载状态样式优化 */
.loading {
  padding: 30px 0;
  text-align: center;
}

/* 错误信息样式优化 */
.error-message {
  padding: 20px;
  text-align: center;
  background-color: #fef0f0;
  color: #f56c6c;
  border-radius: 8px;
  margin-bottom: 20px;
  border: 1px solid #fbc4ab;
}

/* 待审核视频详情弹窗样式 */
.pending-video-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.pending-video-dialog {
  width: 900px;
  max-width: 90%;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  max-height: 90vh;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid #e5e7eb;
  background-color: #fafafa;
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0;
  color: #333;
}

.dialog-close {
  padding: 0;
  font-size: 20px;
  line-height: 1;
  color: #909399;
}

.dialog-close:hover {
  color: #606266;
}

.dialog-body {
  padding: 24px;
  overflow-y: auto;
  flex: 1;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 16px 24px;
  border-top: 1px solid #e5e7eb;
  background-color: #fafafa;
  gap: 12px;
}

/* 确保CircleClose图标可以使用 */
.el-icon-circle-close {
  font-size: 18px;
}

/* 侧边栏菜单项样式 */
.el-menu {
  border-right: none;
}

.el-menu-vertical-demo {
  background-color: transparent;
}

.el-menu-item {
  font-size: 14px;
  padding: 12px 24px;
  margin: 4px 16px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.el-menu-item:hover {
  background-color: #f5f7fa;
  color: #fb7299;
}

.el-menu-item.is-active {
  background-color: rgba(251, 114, 153, 0.1);
  color: #fb7299;
  font-weight: 500;
}

.el-menu-item .el-icon {
  margin-right: 12px;
  font-size: 16px;
}

/* 用户详情样式 */
.user-detail {
  padding: 20px 0;
}

.user-detail p {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.6;
}

.user-detail strong {
  color: #333;
  margin-right: 8px;
}

.user-bio {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #e5e7eb;
}

.user-bio strong {
  color: #333;
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
}

.user-bio p {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin: 0;
  word-break: break-word;
}

/* 搜索筛选区域样式 */
.search-filter {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

/* 弹幕详情样式 */
.danmu-detail {
  padding: 20px 0;
}

.danmu-detail p {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.6;
}

.danmu-detail strong {
  color: #333;
  margin-right: 8px;
}
</style>