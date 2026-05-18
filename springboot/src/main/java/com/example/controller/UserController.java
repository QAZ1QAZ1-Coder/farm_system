package com.example.controller;

import com.example.common.Result;
import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.example.service.UserService;
import com.example.utils.JwtTokenUtil;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Value("${file.upload.path}")
    private String fileUploadPath;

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

    @PutMapping("/ban")
    public Result banUser(@RequestBody java.util.Map<String, Object> request, HttpServletRequest httpRequest) {
        String role = (String) httpRequest.getAttribute("role");
        if (!"ADMIN".equals(role) && !"admin".equals(role)) {
            return Result.error("无权限操作");
        }

        Integer userId = request.get("id") == null ? null : Integer.parseInt(request.get("id").toString());
        String reason = request.get("reason") == null ? null : request.get("reason").toString();
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        userService.disableUser(userId, reason);
        return Result.success();
    }

    @PutMapping("/unban")
    public Result unbanUser(@RequestBody java.util.Map<String, Object> request, HttpServletRequest httpRequest) {
        String role = (String) httpRequest.getAttribute("role");
        if (!"ADMIN".equals(role) && !"admin".equals(role)) {
            return Result.error("无权限操作");
        }

        Integer userId = request.get("id") == null ? null : Integer.parseInt(request.get("id").toString());
        if (userId == null) {
            return Result.error("用户ID不能为空");
        }
        userService.enableUser(userId);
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
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String search) {
        // 如果有搜索关键词，设置到 name、username、phone 字段
        if (search != null && !search.trim().isEmpty()) {
            user.setName(search.trim());
            user.setUsername(search.trim());
            user.setPhone(search.trim());
        }
        PageInfo<User> page = userService.selectPage(user, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 检查用户名是否已存在
     */
    @GetMapping("/checkUsername/{username}")
    public Result checkUsername(@PathVariable String username) {
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }

        User existingUser = userMapper.selectByUsername(username.trim());
        // 创建包含exists字段的对象
        java.util.Map<String, Boolean> data = new java.util.HashMap<>();
        data.put("exists", existingUser != null);
        return Result.success(data);
    }

    /**
     * 检查手机号是否已存在
     */
    @GetMapping("/checkPhone/{phone}")
    public Result checkPhone(@PathVariable String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return Result.error("手机号不能为空");
        }

        User existingUser = userMapper.selectByPhone(phone.trim());
        // 创建包含exists字段的对象
        java.util.Map<String, Boolean> data = new java.util.HashMap<>();
        data.put("exists", existingUser != null);
        return Result.success(data);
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
            log.debug("收到头像上传请求 - Authorization: {}",
                    token != null ? token.substring(0, Math.min(30, token.length())) + "..." : "null");

            if (token == null || !token.startsWith("Bearer ")) {
                log.warn("头像上传失败 - 用户未登录");
                return Result.error("用户未登录");
            }

            token = token.substring(7);
            String username = jwtTokenUtil.getUsernameFromToken(token);

            if (username == null) {
                log.warn("头像上传失败 - Token无效或已过期");
                return Result.error("Token无效或已过期");
            }

            // 2. 获取用户
            User user = userMapper.selectByUsername(username);
            if (user == null) {
                log.error("头像上传失败 - 用户不存在, username={}", username);
                return Result.error("用户不存在");
            }
            log.debug("用户: {}, ID: {}", username, user.getId());

            // 3. 验证文件
            if (file == null || file.isEmpty()) {
                log.warn("头像上传失败 - 文件为空");
                return Result.error("请选择图片文件");
            }
            log.debug("文件名: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());

            // 4. 获取原始文件名并生成新文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                originalFilename = "avatar.jpg";
            }
            String suffix = originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String filename = UUID.randomUUID().toString() + suffix;

            String uploadDir = fileUploadPath + "avatars";

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                log.debug("创建目录: {}, 结果: {}", uploadDir, created);
            }
            log.debug("存储目录: {}", dir.getAbsolutePath());

            // 6. 保存文件
            File targetFile = new File(dir, filename);
            file.transferTo(targetFile);

            log.debug("头像保存到: {}, 文件是否存在: {}", targetFile.getAbsolutePath(), targetFile.exists());

            // 7. 生成访问路径
            String avatarPath = "/files/avatars/" + filename;

            // 8. 更新用户头像
            user.setAvatar(avatarPath);
            userMapper.updateById(user);

            log.info("头像上传成功 - 用户: {}, 路径: {}", username, avatarPath);

            return Result.success(avatarPath);

        } catch (Exception e) {
            log.error("头像上传异常: {}", e.getMessage(), e);
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取用户信息（用于评价中心）
     */
    @GetMapping("/info")
    public Result getUserInfo(@RequestParam Integer id) {
        try {
            User user = userService.selectById(id);
            if (user == null) {
                return Result.error("用户不存在");
            }
            // 确保敏感信息不返回
            user.setPassword(null);
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 通用登录接口（兼容微信小程序）
     */
    @PostMapping("/login")
    public Result login(@RequestBody java.util.Map<String, String> request) {
        try {
            String openid = request.get("openid");
            if (openid != null && !openid.trim().isEmpty()) {
                return wechatLogin(request);
            }
            String phone = request.get("phone");
            if (phone != null && !phone.trim().isEmpty()) {
                return phoneLogin(request);
            }
            return Result.error("请提供登录凭证");
        } catch (Exception e) {
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 微信登录
     */
    @PostMapping("/login/wechat")
    public Result wechatLogin(@RequestBody java.util.Map<String, String> request) {
        try {
            String openid = request.get("openid");
            String nickname = request.get("nickname");
            String avatar = request.get("avatar");

            if (openid == null || openid.trim().isEmpty()) {
                return Result.error("OpenID不能为空");
            }

            if (nickname == null || nickname.trim().isEmpty()) {
                nickname = "微信用户";
            }

            com.example.entity.Account account = userService.wechatLogin(openid, nickname, avatar);
            return Result.success(account);
        } catch (Exception e) {
            return Result.error("微信登录失败: " + e.getMessage());
        }
    }

    /**
     * 手机号登录（验证码登录）
     * 如果手机号已存在，则登录已有账号
     * 如果手机号不存在，则创建新账号
     */
    @PostMapping("/login/phone")
    public Result phoneLogin(@RequestBody java.util.Map<String, String> request) {
        try {
            String phone = request.get("phone");
            String code = request.get("code");

            if (phone == null || phone.trim().isEmpty()) {
                return Result.error("手机号不能为空");
            }

            if (code == null || code.trim().isEmpty()) {
                return Result.error("验证码不能为空");
            }

            // 验证手机号格式
            if (!phone.matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }

            // 调用Service层处理手机号登录
            com.example.entity.Account account = userService.phoneLogin(phone, code);
            return Result.success(account);
        } catch (Exception e) {
            return Result.error("登录失败: " + e.getMessage());
        }
    }

    /**
     * 重置密码（通过手机号和验证码）
     */
    @PostMapping("/reset/password")
    public Result resetPassword(@RequestBody java.util.Map<String, String> request) {
        try {
            String phone = request.get("phone");
            String code = request.get("code");
            String newPassword = request.get("newPassword");

            if (phone == null || phone.trim().isEmpty()) {
                return Result.error("手机号不能为空");
            }

            if (code == null || code.trim().isEmpty()) {
                return Result.error("验证码不能为空");
            }

            if (newPassword == null || newPassword.trim().isEmpty()) {
                return Result.error("新密码不能为空");
            }

            // 验证手机号格式
            if (!phone.matches("^1[3-9]\\d{9}$")) {
                return Result.error("手机号格式不正确");
            }

            // 调用Service层处理重置密码
            userService.resetPassword(phone, code, newPassword);
            return Result.success();
        } catch (Exception e) {
            return Result.error("密码重置失败: " + e.getMessage());
        }
    }

}