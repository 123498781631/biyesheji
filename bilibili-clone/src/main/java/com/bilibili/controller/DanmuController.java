package com.bilibili.controller;

import com.bilibili.entity.Danmu;
import com.bilibili.service.DanmuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 弹幕控制器
 */
@RestController
@RequestMapping("/api/danmu")
@CrossOrigin
public class DanmuController {
    
    @Autowired
    private DanmuService danmuService;
    
    /**
     * 发送弹幕
     * @param danmu 弹幕信息
     * @return 发送结果
     */
    @PostMapping("/send")
    public ResponseEntity<?> sendDanmu(@RequestBody Danmu danmu) {
        boolean result = danmuService.sendDanmu(danmu);
        if (result) {
            return ResponseEntity.ok("发送弹幕成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("发送弹幕失败");
        }
    }
    
    /**
     * 获取视频弹幕列表
     * @param videoId 视频ID
     * @param startTime 开始时间（秒）
     * @param endTime 结束时间（秒）
     * @return 弹幕列表
     */
    @GetMapping("/video/{videoId}")
    public ResponseEntity<?> getDanmusByVideoId(@PathVariable Long videoId, 
                                            @RequestParam(required = false) Float startTime, 
                                            @RequestParam(required = false) Float endTime) {
        List<Danmu> danmus = danmuService.getDanmusByVideoId(videoId, startTime, endTime);
        return ResponseEntity.ok(danmus);
    }
    
    /**
     * 审核弹幕
     * @param id 弹幕ID
     * @param status 审核结果（1:通过, 2:屏蔽）
     * @return 审核结果
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> auditDanmu(@PathVariable Long id, @RequestParam Integer status) {
        boolean result = danmuService.auditDanmu(id, status);
        if (result) {
            return ResponseEntity.ok("审核弹幕成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("审核弹幕失败");
        }
    }
    
    /**
     * 屏蔽弹幕
     * @param id 弹幕ID
     * @return 屏蔽结果
     */
    @PutMapping("/{id}/block")
    public ResponseEntity<?> blockDanmu(@PathVariable Long id) {
        boolean result = danmuService.blockDanmu(id);
        if (result) {
            return ResponseEntity.ok("屏蔽弹幕成功");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("屏蔽弹幕失败");
        }
    }
    
    /**
     * 根据状态获取弹幕列表
     * @param status 弹幕状态
     * @param page 页码
     * @param size 每页数量
     * @return 弹幕列表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getDanmusByStatus(@PathVariable Integer status, 
                                           @RequestParam(defaultValue = "1") int page, 
                                           @RequestParam(defaultValue = "10") int size) {
        List<Danmu> danmus = danmuService.getDanmusByStatus(status, page, size);
        return ResponseEntity.ok(danmus);
    }
    
    /**
     * 获取待审核弹幕数量
     * @return 待审核弹幕数量
     */
    @GetMapping("/pending-count")
    public ResponseEntity<?> getPendingCount() {
        Long count = danmuService.getPendingCount();
        return ResponseEntity.ok(count);
    }
}