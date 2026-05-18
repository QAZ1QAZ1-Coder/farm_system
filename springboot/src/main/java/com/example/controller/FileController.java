package com.example.controller;

import cn.hutool.core.io.FileUtil;
import com.example.common.Result;
import com.example.util.ImageCompressUtil;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件相关操作接口
 * 支持图片自动压缩和优化
 */
@RestController
@RequestMapping("/files")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Value("${file.upload.path}")
    private String filePath;

    @Value("${fileBaseUrl}")
    private String fileBaseUrl;

    /**
     * 文件上传（支持自动图片压缩）
     */
    @PostMapping("/upload")
    public Result upload(MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                log.warn("上传文件为空");
                return Result.error("无法读取上传文件，请重新选择");
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.trim().isEmpty()) {
                log.warn("文件名为空");
                return Result.error("无法读取上传文件，请重新选择");
            }

            log.debug("开始上传文件: {}, 大小: {} KB", originalFilename, file.getSize() / 1024);

            byte[] fileBytes = file.getBytes();
            boolean compressionSuccess = false;

            if (isImageFile(originalFilename)) {
                try {
                    log.debug("检测到图片文件，开始智能压缩...");
                    log.debug("图片信息: {}", ImageCompressUtil.getImageInfo(fileBytes));

                    fileBytes = ImageCompressUtil.compressImage(fileBytes, 800, 800, 0.85f);

                    log.debug("图片压缩完成");
                    originalFilename = generateCompressedFileName(originalFilename);
                    compressionSuccess = true;
                } catch (Exception e) {
                    log.warn("图片压缩失败，将保存原始图片: {}", e.getMessage());
                    // 压缩失败时继续使用原始图片
                }
            }

            String fileName = System.currentTimeMillis() + "-" + originalFilename;
            String realFilePath = filePath + fileName;

            if (!FileUtil.isDirectory(filePath)) {
                FileUtil.mkdir(filePath);
            }

            FileUtil.writeBytes(fileBytes, realFilePath);

            log.debug("文件保存成功: {}, 最终大小: {} KB, 压缩状态: {}",
                    fileName, fileBytes.length / 1024, compressionSuccess ? "成功" : "跳过");

            String url = "/api/files/preview/" + fileName;
            return Result.success(url);

        } catch (IOException e) {
            log.error("文件上传错误: {}", e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("文件处理异常: {}", e.getMessage(), e);
            return Result.error("文件处理异常: " + e.getMessage());
        }
    }

    /**
     * 判断是否为图片文件
     */
    private boolean isImageFile(String filename) {
        if (filename == null)
            return false;
        String lowerName = filename.toLowerCase();
        return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")
                || lowerName.endsWith(".png") || lowerName.endsWith(".gif")
                || lowerName.endsWith(".webp") || lowerName.endsWith(".bmp");
    }

    /**
     * 生成压缩后的文件名（统一转为jpg格式）
     */
    private String generateCompressedFileName(String originalFilename) {
        if (originalFilename == null)
            return "compressed.jpg";

        String nameWithoutExt = originalFilename.contains(".")
                ? originalFilename.substring(0, originalFilename.lastIndexOf('.'))
                : originalFilename;

        return nameWithoutExt + "_optimized.jpg";
    }

    private boolean isInvalidFileName(String fileName) {
        if (fileName == null)
            return true;
        if (fileName.contains(".."))
            return true;
        if (fileName.startsWith("/") || fileName.startsWith("\\"))
            return true;
        return false;
    }

    /**
     * 文件下载
     */
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) {
        if (isInvalidFileName(fileName)) {
            try {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("Invalid file name");
                response.getWriter().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        String realFilePath = filePath + fileName;

        if (!FileUtil.isFile(realFilePath)) {
            try {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("File not found");
                response.getWriter().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try {
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
            byte[] bytes = FileUtil.readBytes(realFilePath);
            ServletOutputStream os = response.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            log.error("文件下载错误: {}", e.getMessage(), e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("File download error");
                response.getWriter().close();
            } catch (IOException ex) {
                log.error("文件下载错误响应失败: {}", ex.getMessage(), ex);
            }
        }
    }

    /**
     * 图片预览（直接显示图片）
     */
    @GetMapping("/preview/{fileName}")
    public void preview(@PathVariable String fileName, HttpServletResponse response) {
        if (isInvalidFileName(fileName)) {
            try {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("Invalid file name");
                response.getWriter().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        String realFilePath = filePath + fileName;

        if (!FileUtil.isFile(realFilePath)) {
            try {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("Image not found");
                response.getWriter().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        try {
            response.setHeader("Content-Type", "image/jpeg;image/png;image/gif;image/webp");
            byte[] bytes = FileUtil.readBytes(realFilePath);
            ServletOutputStream os = response.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            log.error("图片预览错误: {}", e.getMessage(), e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("Image preview error");
                response.getWriter().close();
            } catch (IOException ex) {
                log.error("图片预览错误响应失败: {}", ex.getMessage(), ex);
            }
        }
    }

    /**
     * 图片预览（处理完整URL路径）
     */
    @GetMapping("/preview/**")
    public void previewFullPath(HttpServletRequest request, HttpServletResponse response) {
        String requestUri = request.getRequestURI();
        String fileName = requestUri.substring(requestUri.indexOf("/preview/") + "/preview/".length());

        log.info("收到图片预览请求: {}", requestUri);
        log.debug("原始文件名参数: {}", fileName);

        try {
            fileName = java.net.URLDecoder.decode(fileName, StandardCharsets.UTF_8.name());
            log.debug("URL解码后的文件名: {}", fileName);

            if (isInvalidFileName(fileName)) {
                log.warn("检测到路径遍历攻击尝试: {}", fileName);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Invalid file name\"}");
                response.getWriter().close();
                return;
            }

            fileName = fileName.replace("/", "\\");
            String realFilePath = filePath + fileName;

            log.info("完整文件路径: {}", realFilePath);
            log.debug("文件是否存在: {}", FileUtil.isFile(realFilePath));

            if (!FileUtil.isFile(realFilePath)) {
                log.warn("图片文件不存在: {}", realFilePath);
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\":\"Image not found\",\"path\":\"" + realFilePath + "\"}");
                response.getWriter().close();
                return;
            }

            log.info("成功加载图片: {}", realFilePath);
            response.setHeader("Content-Type", "image/jpeg;image/png;image/gif;image/webp");
            byte[] bytes = FileUtil.readBytes(realFilePath);
            ServletOutputStream os = response.getOutputStream();
            os.write(bytes);
            os.flush();
            os.close();
        } catch (IOException e) {
            log.error("图片预览错误: {}", e.getMessage(), e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter()
                        .write("{\"error\":\"Image preview error\",\"message\":\"" + e.getMessage() + "\"}");
                response.getWriter().close();
            } catch (IOException ex) {
                log.error("图片预览错误响应失败: {}", ex.getMessage(), ex);
            }
        }
    }

}
