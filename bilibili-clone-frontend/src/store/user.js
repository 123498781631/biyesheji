import { defineStore } from 'pinia';
import axios from 'axios';

export const useUserStore = defineStore('user', {
  state: () => ({
    currentUser: null,
    isAuthenticated: false,
    isAdmin: false
  }),
  
  getters: {
    user: (state) => state.currentUser
  },
  
  actions: {
    // 用户登录
    async login(username, password) {
      try {
        const response = await axios.post('http://localhost:8081/api/user/login', null, {
          params: { username, password }
        });
        
        // 保存用户信息到localStorage
        localStorage.setItem('user', JSON.stringify(response.data));
        localStorage.setItem('token', 'dummy-token'); // 后端暂未实现JWT，使用dummy token
        // 根据后端定义，role=2是管理员
        localStorage.setItem('role', response.data.role === 2 ? 'ADMIN' : 'USER');
        
        // 更新状态
        this.currentUser = response.data;
        this.isAuthenticated = true;
        this.isAdmin = response.data.role === 2;
        
        return true;
      } catch (error) {
        console.error('登录失败:', error);
        return false;
      }
    },
    
    // 用户注册
    async register(userData) {
      try {
        const response = await axios.post('http://localhost:8081/api/user/register', userData);
        return response.data === '注册成功';
      } catch (error) {
        console.error('注册失败:', error);
        return false;
      }
    },
    
    // 退出登录
    logout() {
      localStorage.removeItem('user');
      localStorage.removeItem('token');
      localStorage.removeItem('role');
      
      this.currentUser = null;
      this.isAuthenticated = false;
      this.isAdmin = false;
    },
    
    // 获取用户信息
    async getUserInfo(userId) {
      try {
        const response = await axios.get(`http://localhost:8081/api/user/${userId}`);
        return response.data;
      } catch (error) {
        console.error('获取用户信息失败:', error);
        return null;
      }
    },
    
    // 初始化用户状态
    initUser() {
      const userStr = localStorage.getItem('user');
      if (userStr) {
        this.currentUser = JSON.parse(userStr);
        this.isAuthenticated = true;
        // 根据后端定义，role=2是管理员
        this.isAdmin = this.currentUser.role === 2;
      }
    },
    
    // 获取用户列表
    async fetchUsers(page = 1, size = 10) {
      try {
        const response = await axios.get('http://localhost:8081/api/admin/users', {
          params: { page, size }
        });
        return response.data;
      } catch (error) {
        console.error('获取用户列表失败:', error);
        return { records: [], total: 0 };
      }
    },
    
    // 更新用户状态
    async updateUserStatus(userId, status) {
      try {
        const response = await axios.put(`http://localhost:8081/api/admin/user/${userId}/status`, null, {
          params: { status }
        });
        return response.data === '用户状态更新成功';
      } catch (error) {
        console.error('更新用户状态失败:', error);
        return false;
      }
    },
    
    // 更新用户角色
    async updateUserRole(userId, role) {
      try {
        const response = await axios.put(`http://localhost:8081/api/admin/user/${userId}/role`, null, {
          params: { role }
        });
        return response.data === '用户角色更新成功';
      } catch (error) {
        console.error('更新用户角色失败:', error);
        return false;
      }
    },
    
    // 删除用户
    async deleteUser(userId) {
      try {
        const response = await axios.delete(`http://localhost:8081/api/admin/user/${userId}`);
        return response.data === '用户删除成功';
      } catch (error) {
        console.error('删除用户失败:', error);
        return false;
      }
    },
    
    // 更新用户信息
    async updateUser(userId, userData) {
      try {
        const response = await axios.put(`http://localhost:8081/api/admin/user/${userId}`, userData);
        return response.data === '用户信息更新成功';
      } catch (error) {
        console.error('更新用户信息失败:', error);
        return false;
      }
    },
    
    // 获取单个用户信息
    async fetchUserDetail(userId) {
      try {
        const response = await axios.get(`http://localhost:8081/api/admin/user/${userId}`);
        return response.data;
      } catch (error) {
        console.error('获取用户详情失败:', error);
        return null;
      }
    },
    
    // 关注用户
    async followUser(followerId, followeeId) {
      try {
        const response = await axios.post('http://localhost:8081/api/follow/follow', null, {
          params: { followerId, followeeId }
        });
        return response.data === '关注成功';
      } catch (error) {
        console.error('关注用户失败:', error);
        return false;
      }
    },
    
    // 取消关注
    async unfollowUser(followerId, followeeId) {
      try {
        const response = await axios.delete('http://localhost:8081/api/follow/unfollow', {
          params: { followerId, followeeId }
        });
        return response.data === '取消关注成功';
      } catch (error) {
        console.error('取消关注失败:', error);
        return false;
      }
    },
    
    // 检查是否已关注
    async checkFollowing(followerId, followeeId) {
      try {
        const response = await axios.get('http://localhost:8081/api/follow/check', {
          params: { followerId, followeeId }
        });
        return response.data.following;
      } catch (error) {
        console.error('检查关注状态失败:', error);
        return false;
      }
    }
  }
});
