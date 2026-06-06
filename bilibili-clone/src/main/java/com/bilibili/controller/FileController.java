package com.bilibili.controller;

import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/file")
@CrossOrigin
public class FileController {

    @Autowired
    private MinioClient minioClient;
    
    @Value("${minio.endpoint}")
    private String minioEndpoint;
    
    @Value("${minio.bucket}")
    private String minioBucket;

    /**
     * 上传文件（视频或封面）
     * @param file 上传的文件
     * @return 文件URL
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(new HashMap<String, Object>() {{ 
                put("success", false); 
                put("message", "上传文件不能为空"); 
            }});
        }
        
        try {
            System.out.println("开始上传文件: " + file.getOriginalFilename());
            System.out.println("文件大小: " + file.getSize());
            System.out.println("文件类型: " + file.getContentType());
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFilename = UUID.randomUUID() + fileExtension;
            
            System.out.println("生成的文件名: " + uniqueFilename);
            System.out.println("MinIO桶: " + minioBucket);
            System.out.println("MinIO端点: " + minioEndpoint);
            
            // 检查桶是否存在
            boolean bucketExists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioBucket).build());
            System.out.println("桶存在: " + bucketExists);
            
            // 如果桶不存在，创建桶
            if (!bucketExists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioBucket).build());
                System.out.println("桶创建成功");
            }
            
            // 上传文件到MinIO
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioBucket)
                            .object(uniqueFilename)
                            .stream(file.getInputStream(), file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            
            System.out.println("文件上传到MinIO成功");
            
            // 构建文件URL，确保格式正确
            String baseUrl = minioEndpoint.endsWith("/") ? minioEndpoint : minioEndpoint + "/";
            String fileUrl = baseUrl + minioBucket + "/" + uniqueFilename;
            System.out.println("生成的文件URL: " + fileUrl);
            
            return ResponseEntity.ok().body(new HashMap<String, Object>() {{ 
                put("success", true); 
                put("url", fileUrl); 
            }});
        } catch (Exception ex) {
            System.err.println("文件上传失败，详细错误信息:");
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new HashMap<String, Object>() {{ 
                put("success", false); 
                put("message", "文件上传失败: " + ex.getMessage()); 
            }});
        }
    }

    /**
     * 获取文件的预签名URL（用于前端访问MinIO上的文件）
     * @param filename 文件名
     * @return 预签名URL
     */
    @GetMapping("/presigned/{filename}")
    public ResponseEntity<?> getPresignedUrl(@PathVariable String filename) {
        try {
            // 生成预签名URL，有效期为7天
            String presignedUrl = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioBucket)
                            .object(filename)
                            .expiry(7 * 24 * 60 * 60) // 7天
                            .build()
            );
            
            return ResponseEntity.ok("{\"url\": \"" + presignedUrl + "\"}");
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取文件URL失败");
        }
    }
}
