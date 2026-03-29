package com.example.controller;

import com.example.common.Result;
import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.service.UserService;
import com.example.utils.JwtTokenUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

import java.util.List;

/**
 * 用户前端操作接口
 **/
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;
    @Resource
    private UserMapper userMapper;
    @Resource
    private JwtTokenUtil jwtTokenUtil;

    /**
     * 新增
     */
    @PostMapping("/add")
    public Result add(@RequestBody User user) {
        userService.add(user);
        return Result.success();
    }

    /**
     * 删除
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        userService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody User user) {
        userService.updateById(user);
        return Result.success();
    }

    /**
     * 检查名称是否可用（不重复）
     */
    @PostMapping("/checkName")
    public Result checkName(@RequestBody User user) {
        String name = user.getName();
        Integer excludeId = user.getId();

        if (name == null || name.trim().isEmpty()) {
            return Result.error("名称不能为空");
        }

        User existingUser = userMapper.selectByName(name.trim());

        if (existingUser == null) {
            return Result.success(true);
        }

        if (excludeId != null && existingUser.getId().equals(excludeId)) {
            return Result.success(true);
        }

        return Result.success(false);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        User user = userService.selectById(id);
        return Result.success(user);
    }

    /**
     * 查询所有
     */
    @GetMapping("/selectAll")
    public Result selectAll(User user) {
        List<User> list = userService.selectAll(user);
        return Result.success(list);
    }

    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(User user,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<User> page = userService.selectPage(user, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取当前登录用户完整信息
     */
    /**
     * 获取当前登录用户完整信息
     */
    /**
     * 获取当前登录用户完整信息
     */
    /**
     * 获取当前登录用户完整信息 - 增强容错性
     */
    @GetMapping("/currentUser")
    public Result getCurrentUser(HttpServletRequest request) {
        try {
            // 1. 从Token获取用户名
            String token = request.getHeader("Authorization");
            if (token == null || !token.startsWith("Bearer ")) {
                return Result.error("用户未登录");
            }

            token = token.substring(7);
            String username = jwtTokenUtil.getUsernameFromToken(token);

            if (username == null) {
                return Result.error("用户未登录");
            }

            // 2. 使用selectById方法查询（更可靠）
            // 先通过username获取ID
            User tempUser = userMapper.selectByUsername(username);
            if (tempUser == null) {
                return Result.error("用户不存在");
            }

            // 3. 使用ID查询完整用户信息（包含所有字段）
            User user = userMapper.selectById(tempUser.getId());

            if (user == null) {
                return Result.error("用户不存在");
            }

            // 4. 确保敏感信息不返回
            user.setPassword(null);

            return Result.success(user);

        } catch (Exception e) {
            return Result.error("系统异常");
        }
    }

    /**
     * 上传头像 - 支持从指定基础目录上传
     */
    @PostMapping("/uploadAvatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        try {
            // 1. 验证Token
            String token = request.getHeader("Authorization");
            System.out.println("===== 收到头像上传请求 =====");
            System.out.println("Authorization Header: "
                    + (token != null ? token.substring(0, Math.min(30, token.length())) + "..." : "null"));

            if (token == null || !token.startsWith("Bearer ")) {
                System.out.println("错误: 用户未登录");
                return Result.error("用户未登录");
            }

            token = token.substring(7);
            String username = jwtTokenUtil.getUsernameFromToken(token);

            if (username == null) {
                System.out.println("错误: Token无效或已过期");
                return Result.error("Token无效或已过期");
            }

            // 2. 获取用户
            User user = userMapper.selectByUsername(username);
            if (user == null) {
                System.out.println("错误: 用户不存在, username=" + username);
                return Result.error("用户不存在");
            }
            System.out.println("用户: " + username + ", ID: " + user.getId());

            // 3. 验证文件
            if (file == null || file.isEmpty()) {
                System.out.println("错误: 文件为空");
                return Result.error("请选择图片文件");
            }
            System.out.println("文件名: " + file.getOriginalFilename());
            System.out.println("文件大小: " + file.getSize() + " bytes");

            // 4. 获取原始文件名并生成新文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                originalFilename = "avatar.jpg";
            }
            String suffix = originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String filename = UUID.randomUUID().toString() + suffix;

            // 5. 定义存储目录 - 使用绝对路径
            String uploadDir = "E:/javaEE 2025/farm_system/files/avatars";

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                System.out.println("创建目录: " + uploadDir + ", 结果: " + created);
            }
            System.out.println("存储目录: " + dir.getAbsolutePath());

            // 6. 保存文件
            File targetFile = new File(dir, filename);
            file.transferTo(targetFile);

            System.out.println("头像保存到: " + targetFile.getAbsolutePath());
            System.out.println("文件是否存在: " + targetFile.exists());

            // 7. 生成访问路径
            String avatarPath = "/files/avatars/" + filename;

            // 8. 更新用户头像
            user.setAvatar(avatarPath);
            userMapper.updateById(user);

            System.out.println("头像访问路径: " + avatarPath);
            System.out.println("===== 上传成功 =====");

            return Result.success(avatarPath);

        } catch (Exception e) {
            System.out.println("===== 上传异常 =====");
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }

}