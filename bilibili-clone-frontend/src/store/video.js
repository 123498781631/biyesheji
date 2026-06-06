import { defineStore } from 'pinia';
import axios from 'axios';

export const useVideoStore = defineStore('video', {
  state: () => ({
    videos: [],
    currentVideo: null,
    recommendedVideos: [],
    isLoading: false,
    error: null
  }),
  
  getters: {
    getVideoById: (state) => (id) => {
      return state.videos.find(video => video.id === id) || state.currentVideo;
    }
  },
  
  actions: {
    // 获取推荐视频
    async fetchRecommendedVideos(page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get('http://localhost:8081/api/video/recommend', {
          params: { page, size }
        });
        this.recommendedVideos = response.data.records;
        return response.data;
      } catch (error) {
        this.error = '获取推荐视频失败';
        console.error(this.error, error);
        return { records: [], total: 0 };
      } finally {
        this.isLoading = false;
      }
    },
    
    // 根据分类ID获取视频
    async fetchVideosByCategory(categoryId, page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get(`http://localhost:8081/api/video/category/${categoryId}`, {
          params: { page, size }
        });
        this.recommendedVideos = response.data.records;
        return response.data;
      } catch (error) {
        this.error = '获取分类视频失败';
        console.error(this.error, error);
        return { records: [], total: 0 };
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取视频评论
    async fetchVideoComments(videoId, page = 1, size = 20) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get(`http://localhost:8081/api/comment/video/${videoId}`, {
          params: { page, size }
        });
        return response.data;
      } catch (error) {
        this.error = '获取视频评论失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 添加评论
    async addComment(comment) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.post('http://localhost:8081/api/comment', comment);
        return response.data;
      } catch (error) {
        this.error = '添加评论失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取评论回复列表
    async fetchCommentReplies(parentId, page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get(`http://localhost:8081/api/comment/reply/${parentId}`, {
          params: { page, size }
        });
        return response.data;
      } catch (error) {
        this.error = '获取评论回复失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取视频详情
    async fetchVideoDetail(id) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get(`http://localhost:8081/api/video/${id}`);
        this.currentVideo = response.data;
        return response.data;
      } catch (error) {
        this.error = '获取视频详情失败';
        console.error(this.error, error);
        return null;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 搜索视频
    async searchVideos(keyword, page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get('http://localhost:8081/api/video/search', {
          params: { keyword, page, size }
        });
        this.videos = response.data.records;
        return response.data.records;
      } catch (error) {
        this.error = '搜索视频失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 上传视频
    async uploadVideo(videoData) {
      this.isLoading = true;
      this.error = null;
      try {
        // 确保categoryId是数字类型
        const formattedData = {
          ...videoData,
          categoryId: videoData.categoryId ? Number(videoData.categoryId) : null
        };
        const response = await axios.post('http://localhost:8081/api/video/upload', formattedData);
        return response.data === '视频上传成功，正在审核中';
      } catch (error) {
        this.error = '上传视频失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取所有视频列表（管理员）
    async fetchAllVideos(page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get('http://localhost:8081/api/admin/videos', {
          params: { page, size }
        });
        return response.data;
      } catch (error) {
        this.error = '获取所有视频失败';
        console.error(this.error, error);
        return { records: [], total: 0 };
      } finally {
        this.isLoading = false;
      }
    },
    
    // 新增视频（管理员）
    async createVideo(videoData) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.post('http://localhost:8081/api/video', videoData);
        return response.data;
      } catch (error) {
        this.error = '新增视频失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 更新视频（管理员）
    async updateVideo(videoId, videoData) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.put(`http://localhost:8081/api/video/${videoId}`, videoData);
        return response.data === '视频更新成功';
      } catch (error) {
        this.error = '更新视频失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 删除视频（管理员）
    async deleteVideo(videoId) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.delete(`http://localhost:8081/api/video/${videoId}`);
        return response.data === '视频删除成功';
      } catch (error) {
        this.error = '删除视频失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 下架视频（管理员）
    async takeDownVideo(videoId) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.put(`http://localhost:8081/api/admin/video/${videoId}/take-down`);
        return response.data === '视频下架成功';
      } catch (error) {
        this.error = '下架视频失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取待审核视频列表（管理员）
    async fetchPendingVideos(page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get('http://localhost:8081/api/admin/videos/pending', {
          params: { page, size }
        });
        return response.data.records || [];
      } catch (error) {
        this.error = '获取待审核视频失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 审核视频（管理员）
    async auditVideo(videoId, status) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.put(`http://localhost:8081/api/admin/video/${videoId}/status`, null, {
          params: { status }
        });
        return response.data === '视频审核成功';
      } catch (error) {
        this.error = '审核视频失败';
        console.error(this.error, error);
        return false;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取用户发布的视频列表
    async fetchUserVideos(userId, page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        const response = await axios.get(`http://localhost:8081/api/video/user/${userId}`, {
          params: { page, size }
        });
        return response.data.records || [];
      } catch (error) {
        this.error = '获取用户视频失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取用户收藏的视频列表
    async fetchFavoritedVideos(userId, page = 1, size = 10) {
      this.isLoading = true;
      this.error = null;
      try {
        // 首先获取用户收藏的视频ID列表
        const response = await axios.get(`http://localhost:8081/api/favorite/user/${userId}`, {
          params: { page, size }
        });
        const videoIds = response.data;
        
        if (videoIds.length === 0) {
          return [];
        }
        
        // 根据视频ID列表获取视频详情
        // 注意：这里需要后端提供批量获取视频的API，目前只能逐个获取
        // 后续可以优化为批量获取
        const videos = [];
        for (const videoId of videoIds) {
          const videoResponse = await axios.get(`http://localhost:8081/api/video/${videoId}`);
          videos.push(videoResponse.data);
        }
        
        return videos;
      } catch (error) {
        this.error = '获取收藏视频失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 获取用户观看历史记录
    async fetchWatchHistory(userId, page = 1, size = 10, startTime = '', endTime = '') {
      this.isLoading = true;
      this.error = null;
      try {
        // 获取用户观看历史记录
        const response = await axios.get(`http://localhost:8081/api/history/user/${userId}`, {
          params: { page, size, startTime, endTime }
        });
        const watchHistory = response.data;
        
        if (watchHistory.length === 0) {
          return [];
        }
        
        // 根据视频ID列表获取视频详情
        // 注意：这里需要后端提供批量获取视频的API，目前只能逐个获取
        // 后续可以优化为批量获取
        for (const historyItem of watchHistory) {
          const videoResponse = await axios.get(`http://localhost:8081/api/video/${historyItem.videoId}`);
          historyItem.video = videoResponse.data;
        }
        
        return watchHistory;
      } catch (error) {
        this.error = '获取观看历史失败';
        console.error(this.error, error);
        return [];
      } finally {
        this.isLoading = false;
      }
    },
    
    // 记录观看历史
    async recordWatchHistory(userId, videoId, watchProgress) {
      console.log('videoStore.recordWatchHistory called:', userId, videoId, watchProgress);
      try {
        // 调用后端API记录观看历史
        console.log('调用后端API记录观看历史:', `http://localhost:8081/api/video/view`, { params: { userId, videoId, watchProgress } });
        const response = await axios.post(`http://localhost:8081/api/video/view`, null, {
          params: { userId, videoId, watchProgress }
        });
        console.log('后端API返回结果:', response.data);
      } catch (error) {
        console.error('记录观看历史失败:', error);
        console.error('错误详情:', error.response ? error.response.data : error.message);
        // 记录失败不影响用户体验，所以不显示错误信息
      }
    }
  }
});