package com.example.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * 图片压缩工具类
 * 支持自动压缩、裁剪和优化图片大小
 */
public class ImageCompressUtil {

    private static final Logger log = LoggerFactory.getLogger(ImageCompressUtil.class);

    private static final int DEFAULT_MAX_WIDTH = 800;
    private static final int DEFAULT_MAX_HEIGHT = 800;
    private static final float DEFAULT_QUALITY = 0.8f;

    /**
     * 压缩图片（智能缩放）
     * 
     * @param imageBytes 原始图片字节数组
     * @param maxWidth   最大宽度
     * @param maxHeight  最大高度
     * @param quality    压缩质量 (0.0 - 1.0)
     * @return 压缩后的图片字节数组
     */
    public static byte[] compressImage(byte[] imageBytes, int maxWidth, int maxHeight, float quality)
            throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));

        if (originalImage == null) {
            throw new IOException("无法读取图片文件");
        }

        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        log.debug("原始图片尺寸: {}x{}", originalWidth, originalHeight);

        if (originalWidth <= maxWidth && originalHeight <= maxHeight) {
            log.debug("图片尺寸合适，无需压缩");
            return optimizeImage(originalImage, quality);
        }

        double widthRatio = (double) maxWidth / originalWidth;
        double heightRatio = (double) maxHeight / originalHeight;
        double ratio = Math.min(widthRatio, heightRatio);

        int newWidth = (int) (originalWidth * ratio);
        int newHeight = (int) (originalHeight * ratio);

        log.debug("压缩后尺寸: {}x{}", newWidth, newHeight);

        BufferedImage resizedImage = resizeImage(originalImage, newWidth, newHeight);
        return optimizeImage(resizedImage, quality);
    }

    /**
     * 智能压缩图片（使用默认参数）
     * 
     * @param imageBytes 原始图片字节数组
     * @return 压缩后的图片字节数组
     */
    public static byte[] compressImage(byte[] imageBytes) throws IOException {
        return compressImage(imageBytes, DEFAULT_MAX_WIDTH, DEFAULT_MAX_HEIGHT, DEFAULT_QUALITY);
    }

    /**
     * 裁剪并压缩为正方形头像（类似微信/QQ头像）
     * 
     * @param imageBytes 原始图片字节数组
     * @param size       目标尺寸
     * @param quality    压缩质量
     * @return 裁剪压缩后的图片字节数组
     */
    public static byte[] cropToSquare(byte[] imageBytes, int size, float quality) throws IOException {
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(imageBytes));

        if (originalImage == null) {
            throw new IOException("无法读取图片文件");
        }

        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        int cropSize = Math.min(originalWidth, originalHeight);
        int x = (originalWidth - cropSize) / 2;
        int y = (originalHeight - cropSize) / 2;

        BufferedImage croppedImage = originalImage.getSubimage(x, y, cropSize, cropSize);
        BufferedImage resizedImage = resizeImage(croppedImage, size, size);

        return optimizeImage(resizedImage, quality);
    }

    /**
     * 缩放图片
     */
    private static BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = resizedImage.createGraphics();

        graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        graphics2D.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        graphics2D.dispose();

        return resizedImage;
    }

    /**
     * 优化图片质量和格式
     */
    private static byte[] optimizeImage(BufferedImage image, float quality) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        String formatName = "jpg";
        BufferedImage optimizedImage = convertToRGB(image);

        ImageIO.write(optimizedImage, formatName, outputStream);

        byte[] result = outputStream.toByteArray();
        log.debug("优化后图片大小: {} KB", result.length / 1024);

        outputStream.close();
        return result;
    }

    /**
     * 转换图片为RGB模式
     */
    private static BufferedImage convertToRGB(BufferedImage image) {
        if (image.getType() == BufferedImage.TYPE_INT_RGB) {
            return image;
        }

        BufferedImage rgbImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        Graphics2D g2d = rgbImage.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, rgbImage.getWidth(), rgbImage.getHeight());
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();

        return rgbImage;
    }

    /**
     * 获取图片信息
     */
    public static String getImageInfo(byte[] imageBytes) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if (image == null) {
            return "无效的图片文件";
        }

        StringBuilder info = new StringBuilder();
        info.append(String.format("尺寸: %dx%d", image.getWidth(), image.getHeight()));
        info.append(String.format(", 大小: %.2f KB", imageBytes.length / 1024.0));
        info.append(", 类型: ").append(image.getType());

        return info.toString();
    }
}
