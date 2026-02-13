package com.stardust.core.service;

import com.stardust.core.config.MinioConfig;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * MinIO 文件服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MinioService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    /**
     * 上传文件
     */
    public String upload(MultipartFile file, String folder) throws Exception {
        String bucketName = minioConfig.getBucketName();
        ensureBucket(bucketName);

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String objectName = folder + "/" + datePath + "/" + UUID.randomUUID().toString().replace("-", "") + ext;

        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );

        log.info("文件上传成功: {}", objectName);
        return objectName;
    }

    /**
     * 上传文件到指定桶和路径
     */
    public String uploadToBucket(MultipartFile file, String bucketName, String objectPath) throws Exception {
        ensureBucket(bucketName);
        objectPath=objectPath.split("\\.")[0]+'_'+System.currentTimeMillis()+"."+objectPath.split("\\.")[1];
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectPath)
                        .stream(file.getInputStream(), file.getSize(), -1)
                        .contentType(file.getContentType())
                        .build()
        );
        log.info("文件上传到桶 {} 路径 {}", bucketName, objectPath);
        return objectPath;
    }

    /**
     * 获取文件预签名URL
     */
    public String getPresignedUrl(String objectName) throws Exception {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(minioConfig.getBucketName())
                        .object(objectName)
                        .expiry(7200)
                        .build()
        );
    }

    /**
     * 获取指定桶的预签名URL
     */
    public String getPresignedUrl(String bucketName, String objectName) throws Exception {
        return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucketName)
                        .object(objectName)
                        .expiry(7200)
                        .build()
        );
    }

    /**
     * 下载文件
     */
    public InputStream download(String objectName) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(objectName)
                        .build()
        );
    }

    /**
     * 从指定桶下载
     */
    public InputStream download(String bucketName, String objectName) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
    }

    /**
     * 删除文件
     */
    public void delete(String objectName) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(minioConfig.getBucketName())
                        .object(objectName)
                        .build()
        );
        log.info("文件删除成功: {}", objectName);
    }

    /**
     * 从指定桶删除
     */
    public void delete(String bucketName, String objectName) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build()
        );
        log.info("从桶 {} 删除文件: {}", bucketName, objectName);
    }

    /**
     * 列出指定前缀的文件（递归）
     */
    public List<Map<String, Object>> listFiles(String prefix) throws Exception {
        return listFiles(minioConfig.getBucketName(), prefix, true);
    }

    /**
     * 列出指定桶和前缀的文件
     */
    public List<Map<String, Object>> listFiles(String bucketName, String prefix, boolean recursive) throws Exception {
        List<Map<String, Object>> files = new ArrayList<>();
        Iterable<io.minio.Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(bucketName)
                        .prefix(prefix != null ? prefix : "")
                        .recursive(recursive)
                        .build()
        );
        for (io.minio.Result<Item> result : results) {
            Item item = result.get();
            Map<String, Object> fileInfo = new HashMap<>();
            fileInfo.put("name", item.objectName());
            fileInfo.put("size", item.size());
            if(item.objectName().contains(".")){
                fileInfo.put("lastModified", item.lastModified()==null?"-":item.lastModified());
            }
            fileInfo.put("isDir", item.isDir());
            // 提取文件名（去掉路径前缀）
            String fullName = item.objectName();
            String displayName = fullName;
            if (prefix != null && !prefix.isEmpty() && fullName.startsWith(prefix)) {
                displayName = fullName.substring(prefix.length());
            }
            fileInfo.put("displayName", displayName);
            files.add(fileInfo);
        }
        return files;
    }

    /**
     * 获取所有桶列表
     */
    public List<Map<String, Object>> listBuckets() throws Exception {
        List<Bucket> buckets = minioClient.listBuckets();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Bucket bucket : buckets) {
            Map<String, Object> info = new HashMap<>();
            info.put("name", bucket.name());
            info.put("creationDate", bucket.creationDate());
            result.add(info);
        }
        return result;
    }

    /**
     * 创建桶
     */
    public void createBucket(String bucketName) throws Exception {
        ensureBucket(bucketName);
        log.info("桶创建成功: {}", bucketName);
    }

    /**
     * 创建虚拟文件夹（通过上传空对象实现）
     */
    public void createFolder(String bucketName, String folderPath) throws Exception {
        String path = folderPath.endsWith("/") ? folderPath : folderPath + "/";
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(path)
                        .stream(new ByteArrayInputStream(new byte[0]), 0, -1)
                        .build()
        );
        log.info("文件夹创建成功: {}/{}", bucketName, path);
    }

    /**
     * 确保 Bucket 存在
     */
    private void ensureBucket(String bucketName) throws Exception {
        boolean exists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
        );
        if (!exists) {
            minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
            );
        }
    }
}
