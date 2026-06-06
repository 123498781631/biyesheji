package com.bilibili.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bilibili.entity.Danmu;
import com.bilibili.entity.User;
import com.bilibili.entity.Video;
import com.bilibili.service.DanmuService;
import com.bilibili.service.UserService;
import com.bilibili.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {
    
    @Autowired
    private VideoService videoService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private DanmuService danmuService;
    
    /**
     * 获取待审核视频列表
     * @param page 页码
     * @param size 每页数量
     * @return 待审核视频分页结果
     */
    @GetMapping("/videos/pending")
    public ResponseEntity<?> getPendingVideos(@RequestParam(defaultValue = "1") int page, 
                                             @RequestParam(defaultValue = "10") int size) {
        Page<Video> result = videoService.getPendingVideos(page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 审核视频
     * @param id 视频ID
     * @param status 审核结果（1:通过, 2:拒绝）
     * @return 审核结果
     */
    @PutMapping("/video/{id}/status")
    public ResponseEntity<?> auditVideo(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = videoService.auditVideo(id, status);
        if (result) {
            return ResponseEntity.ok("视频审核成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("视频审核失败");
        }
    }
    
    /**
     * 获取所有视频列表（用于管理）
     * @param page 页码
     * @param size 每页数量
     * @return 视频分页结果
     */
    @GetMapping("/videos")
    public ResponseEntity<?> getAllVideos(@RequestParam(defaultValue = "1") int page, 
                                         @RequestParam(defaultValue = "10") int size) {
        Page<Video> result = videoService.getAllVideos(page, size);
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 下架视频
     * @param id 视频ID
     * @return 下架结果
     */
    @PutMapping("/video/{id}/take-down")
    public ResponseEntity<?> takeDownVideo(@PathVariable Long id) {
        boolean result = videoService.takeDownVideo(id);
        if (result) {
            return ResponseEntity.ok("视频下架成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("视频下架失败");
        }
    }
    
    /**
     * 获取用户列表
     * @param page 页码
     * @param size 每页数量
     * @return 用户分页结果
     */
    @GetMapping("/users")
    public ResponseEntity<?> getUsers(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size) {
        Page<User> result = userService.page(new Page<>(page, size));
        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态（0:禁用, 1:正常, 2:封禁）
     * @return 更新结果
     */
    @PutMapping("/user/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
        }
        user.setStatus(status);
        boolean result = userService.updateById(user);
        if (result) {
            return ResponseEntity.ok("用户状态更新成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户状态更新失败");
        }
    }
    
    /**
     * 更新用户角色
     * @param id 用户ID
     * @param role 角色（0:普通用户, 1:UP主, 2:管理员）
     * @return 更新结果
     */
    @PutMapping("/user/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestParam Integer role) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
        }
        user.setRole(role);
        boolean result = userService.updateById(user);
        if (result) {
            return ResponseEntity.ok("用户角色更新成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户角色更新失败");
        }
    }
    
    /**
     * 删除用户
     * @param id 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        boolean result = userService.removeById(id);
        if (result) {
            return ResponseEntity.ok("用户删除成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户删除失败");
        }
    }
    
    /**
     * 获取单个用户信息
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
        }
    }
    
    /**
     * 更新用户信息
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping("/user/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        boolean result = userService.updateById(user);
        if (result) {
            return ResponseEntity.ok("用户信息更新成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户信息更新失败");
        }
    }
    
    /**
     * 获取弹幕列表
     * @param page 页码
     * @param size 每页数量
     * @param status 弹幕状态（可选）
     * @param videoId 视频ID（可选）
     * @param keyword 搜索关键词（可选）
     * @return 弹幕分页结果
     */
    @GetMapping("/danmus")
    public ResponseEntity<?> getDanmus(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) Integer status,
                                     @RequestParam(required = false) Long videoId,
                                     @RequestParam(required = false) String keyword) {
        Page<Danmu> result = new Page<>(page, size);
        List<Danmu> danmus;
        
        if (status != null) {
            danmus = danmuService.getDanmusByStatus(status, page, size);
        } else if (videoId != null) {
            danmus = danmuService.getDanmusByVideoId(videoId, null, null);
        } else {
            // 获取所有弹幕
            danmus = danmuService.list();
        }
        
        // 搜索关键词过滤
        if (keyword != null && !keyword.isEmpty()) {
            danmus = danmus.stream()
                .filter(danmu -> danmu.getContent().contains(keyword))
                .collect(java.util.stream.Collectors.toList());
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("records", danmus);
        response.put("total", danmus.size());
        return ResponseEntity.ok(response);
    }
    
    /**
     * 添加弹幕
     * @param danmu 弹幕信息
     * @return 添加结果
     */
    @PostMapping("/danmu")
    public ResponseEntity<?> addDanmu(@RequestBody Danmu danmu) {
        boolean result = danmuService.save(danmu);
        if (result) {
            return ResponseEntity.ok("弹幕添加成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("弹幕添加失败");
        }
    }
    
    /**
     * 更新弹幕
     * @param id 弹幕ID
     * @param danmu 弹幕信息
     * @return 更新结果
     */
    @PutMapping("/danmu/{id}")
    public ResponseEntity<?> updateDanmu(@PathVariable Long id, @RequestBody Danmu danmu) {
        danmu.setId(id);
        boolean result = danmuService.updateById(danmu);
        if (result) {
            return ResponseEntity.ok("弹幕更新成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("弹幕更新失败");
        }
    }
    
    /**
     * 删除弹幕
     * @param id 弹幕ID
     * @return 删除结果
     */
    @DeleteMapping("/danmu/{id}")
    public ResponseEntity<?> deleteDanmu(@PathVariable Long id) {
        boolean result = danmuService.removeById(id);
        if (result) {
            return ResponseEntity.ok("弹幕删除成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("弹幕删除失败");
        }
    }
    
    /**
     * 获取单个弹幕信息
     * @param id 弹幕ID
     * @return 弹幕信息
     */
    @GetMapping("/danmu/{id}")
    public ResponseEntity<?> getDanmu(@PathVariable Long id) {
        Danmu danmu = danmuService.getById(id);
        if (danmu != null) {
            return ResponseEntity.ok(danmu);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("弹幕不存在");
        }
    }
    
    /**
     * 审核弹幕
     * @param id 弹幕ID
     * @param status 审核状态（1:通过, 2:屏蔽）
     * @return 审核结果
     */
    @PutMapping("/danmu/{id}/status")
    public ResponseEntity<?> auditDanmu(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = danmuService.auditDanmu(id, status);
        if (result) {
            return ResponseEntity.ok("弹幕审核成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("弹幕审核失败");
        }
    }
}
