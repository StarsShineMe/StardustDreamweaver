package com.stardust.modules.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stardust.common.api.Result;
import com.stardust.core.service.MinioService;
import com.stardust.modules.system.entity.SysFile;
import com.stardust.modules.system.mapper.SysFileMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "文件管理")
@RestController
@RequestMapping("/sys/file")
@RequiredArgsConstructor
public class SysFileController {

    private final MinioService minioService;
    private final SysFileMapper fileMapper;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "common") String folder,
            @RequestParam(required = false) String bizModule,
            @RequestParam(required = false) String bizId) throws Exception {
        String objectName = minioService.upload(file, folder);

        SysFile sysFile = new SysFile();
        sysFile.setFileName(file.getOriginalFilename());
        sysFile.setFilePath(objectName);
        sysFile.setFileSize(file.getSize());
        sysFile.setFileType(file.getContentType());
        sysFile.setBizModule(bizModule);
        sysFile.setBizId(bizId);
        fileMapper.insert(sysFile);

        Map<String, String> result = new HashMap<>();
        result.put("id", sysFile.getId());
        result.put("filePath", objectName);
        result.put("url", minioService.getPresignedUrl(objectName));
        return Result.ok(result);
    }

    @Operation(summary = "获取文件预签名URL")
    @GetMapping("/url")
    public Result<String> getUrl(@RequestParam String filePath) throws Exception {
        return Result.ok(minioService.getPresignedUrl(filePath));
    }

    @Operation(summary = "下载文件")
    @GetMapping("/download")
    public void download(@RequestParam String filePath, HttpServletResponse response) throws Exception {
        SysFile sysFile = fileMapper.selectOne(
                new LambdaQueryWrapper<SysFile>().eq(SysFile::getFilePath, filePath));
        String fileName = sysFile != null ? sysFile.getFileName() : "download";
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));

        try (InputStream is = minioService.download(filePath);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = is.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        }
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable String id) throws Exception {
        SysFile sysFile = fileMapper.selectById(id);
        if (sysFile != null) {
            minioService.delete(sysFile.getFilePath());
            fileMapper.deleteById(id);
        }
        return Result.ok("删除成功");
    }

    @Operation(summary = "分页查询文件列表")
    @GetMapping("/list")
    public Result<IPage<SysFile>> list(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        Page<SysFile> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysFile::getFileName, keyword);
        }
        wrapper.orderByDesc(SysFile::getCreateTime);
        return Result.ok(fileMapper.selectPage(page, wrapper));
    }

    // ========== MinIO 对象浏览器 API ==========

    @Operation(summary = "获取所有桶列表")
    @GetMapping("/minio/buckets")
    public Result<List<Map<String, Object>>> listBuckets() throws Exception {
        return Result.ok(minioService.listBuckets());
    }

    @Operation(summary = "创建桶")
    @PostMapping("/minio/bucket")
    public Result<?> createBucket(@RequestBody Map<String, String> params) throws Exception {
        minioService.createBucket(params.get("bucketName"));
        return Result.ok("桶创建成功");
    }

    @Operation(summary = "浏览桶内容（非递归，按前缀导航）")
    @GetMapping("/minio/browse")
    public Result<List<Map<String, Object>>> browse(
            @RequestParam String bucket,
            @RequestParam(defaultValue = "") String prefix) throws Exception {
        return Result.ok(minioService.listFiles(bucket, prefix, false));
    }

    @Operation(summary = "获取MinIO文件列表（按前缀，递归）")
    @GetMapping("/minio/list")
    public Result<List<Map<String, Object>>> minioList(
            @RequestParam(defaultValue = "") String prefix,
            @RequestParam(required = false) String bucket) throws Exception {
        if (StringUtils.hasText(bucket)) {
            return Result.ok(minioService.listFiles(bucket, prefix, true));
        }
        return Result.ok(minioService.listFiles(prefix));
    }

    @Operation(summary = "创建文件夹")
    @PostMapping("/minio/createFolder")
    public Result<?> createFolder(@RequestBody Map<String, String> params) throws Exception {
        minioService.createFolder(params.get("bucket"), params.get("folderPath"));
        return Result.ok("文件夹创建成功");
    }

    @Operation(summary = "上传文件到指定桶和路径")
    @PostMapping("/minio/upload")
    public Result<Map<String, String>> minioUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam String bucket,
            @RequestParam(defaultValue = "") String prefix) throws Exception {
        String objectPath = prefix + file.getOriginalFilename();
        // 关键修复：获取 MinioService 返回的实际路径（包含时间戳）
        String finalPath = minioService.uploadToBucket(file, bucket, objectPath);
        Map<String, String> result = new HashMap<>();
        result.put("objectName", finalPath);
        result.put("url", minioService.getPresignedUrl(bucket, finalPath));
        return Result.ok(result);
    }

    @Operation(summary = "下载桶内文件")
    @GetMapping("/minio/download")
    public void minioDownload(
            @RequestParam String bucket,
            @RequestParam String objectName,
            HttpServletResponse response) throws Exception {
        String fileName = objectName.contains("/")
                ? objectName.substring(objectName.lastIndexOf("/") + 1)
                : objectName;
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));

        try (InputStream is = minioService.download(bucket, objectName);
             OutputStream os = response.getOutputStream()) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = is.read(buffer)) != -1) {
                os.write(buffer, 0, len);
            }
            os.flush();
        }
    }

    @Operation(summary = "删除桶内文件")
    @DeleteMapping("/minio/object")
    public Result<?> deleteMinioObject(
            @RequestParam String bucket,
            @RequestParam String objectName) throws Exception {
        minioService.delete(bucket, objectName);
        return Result.ok("删除成功");
    }

    @Operation(summary = "获取桶内文件预签名URL")
    @GetMapping("/minio/url")
    public Result<String> getMinioUrl(
            @RequestParam String bucket,
            @RequestParam String objectName) throws Exception {
        return Result.ok(minioService.getPresignedUrl(bucket, objectName));
    }
}
