package com.example.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.example.entity.Account;
import com.example.entity.User;
import com.example.exception.CustomException;
import com.example.mapper.UserMapper;
import com.example.utils.JwtTokenUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 用户业务处理
 **/
@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Resource
    private UserMapper userMapper;

    @Resource
    private HttpServletRequest request;

    @Resource
    private JwtTokenUtil jwtTokenUtil;

    @Resource
    private MessageService messageService;

    @Resource
    private VerificationCodeService verificationCodeService;

    @Resource
    private PasswordEncoder passwordEncoder;

    // 手机号正则表达式
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";
    // 邮箱正则表达式
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    private void assertUserLoginAllowed(User user) {
        if (Boolean.TRUE.equals(user.getIsDisabled())) {
            String reason = ObjectUtil.isEmpty(user.getBanReason()) ? "未填写原因" : user.getBanReason();
            throw new CustomException("该账号已被禁用，原因：" + reason);
        }
    }

    /**
     * 登录 - 支持账号、手机号、邮箱登录，支持密码登录和验证码登录
     */
    public Account login(Account account) {
        String loginAccount = account.getUsername();
        User dbUser = null;
        String loginType = "账号";
        String loginMethod = account.getLoginType(); // password 或 phone

        // 判断登录方式（账号/手机号/邮箱）
        if (Pattern.matches(PHONE_REGEX, loginAccount)) {
            // 手机号登录
            dbUser = userMapper.selectByPhone(loginAccount);
            loginType = "手机号";
        } else if (Pattern.matches(EMAIL_REGEX, loginAccount)) {
            // 邮箱登录
            dbUser = userMapper.selectByEmail(loginAccount);
            loginType = "邮箱";
        } else {
            // 账号登录
            dbUser = userMapper.selectByUsername(loginAccount);
        }

        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(loginType + "不存在");
        }
        assertUserLoginAllowed(dbUser);

        // 验证码登录不需要验证密码
        if (!"phone".equals(loginMethod)) {
            if (!passwordEncoder.matches(account.getPassword(), dbUser.getPassword())) {
                throw new CustomException("账号或密码错误");
            }
        }
        userMapper.updateLastLoginTime(dbUser.getId());

        // 生成token
        String token = jwtTokenUtil.generateToken(dbUser.getId(), dbUser.getUsername(), "USER");

        // 创建返回的Account对象
        Account result = new Account();
        result.setId(dbUser.getId());
        result.setUsername(dbUser.getUsername());
        result.setName(dbUser.getName());
        result.setPhone(dbUser.getPhone());
        result.setEmail(dbUser.getEmail());
        result.setRole("USER");
        result.setToken(token); // 设置token
        result.setAvatar(dbUser.getAvatar()); // 添加头像字段

        return result;
    }

    /**
     * 新增
     */
    public void add(User user) {
        validateUser(user);

        User dbUser = userMapper.selectByUsername(user.getUsername());
        if (ObjectUtil.isNotNull(dbUser)) {
            throw new CustomException("账号已存在");
        }

        User dbUserByName = userMapper.selectByName(user.getName());
        if (ObjectUtil.isNotNull(dbUserByName)) {
            throw new CustomException("名称已存在");
        }

        if (ObjectUtil.isEmpty(user.getPassword())) {
            user.setPassword(passwordEncoder.encode("123"));
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(user.getUsername());
        }
        user.setRole("USER");
        userMapper.insert(user);
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        userMapper.deleteById(id);
    }

    /**
     * 修改 - 智能部分更新，只更新非空字段，保留原有数据
     */
    public void updateById(User user) {
        log.debug("开始更新用户信息 - 用户ID: {}", user.getId());

        User dbUser = userMapper.selectById(user.getId());
        if (dbUser == null) {
            throw new CustomException("用户不存在");
        }

        // 智能判断：只有当前端明确传递了非空值才更新，否则保留原值
        if (ObjectUtil.isEmpty(user.getPassword())) {
            user.setPassword(dbUser.getPassword());
        }
        if (ObjectUtil.isEmpty(user.getUsername())) {
            user.setUsername(dbUser.getUsername());
        }
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(dbUser.getName());
        }
        if (ObjectUtil.isEmpty(user.getAvatar())) {
            user.setAvatar(dbUser.getAvatar());
        }
        // role字段特殊处理：即使为空也要保留原值，防止权限丢失
        if (ObjectUtil.isEmpty(user.getRole())) {
            log.debug("接收到的role为空，使用数据库原值: {}", dbUser.getRole());
            user.setRole(dbUser.getRole());
        } else {
            log.debug("使用传入的role: {}", user.getRole());
        }
        if (ObjectUtil.isEmpty(user.getSex())) {
            user.setSex(dbUser.getSex());
        }
        // phone和email：只有明确传值才更新
        if (ObjectUtil.isEmpty(user.getPhone())) {
            user.setPhone(dbUser.getPhone());
        } else {
            // 验证手机号格式
            if (!Pattern.matches(PHONE_REGEX, user.getPhone())) {
                throw new CustomException("手机号格式不正确，请输入11位有效手机号");
            }
            log.debug("更新phone为: {}", user.getPhone());
        }
        if (ObjectUtil.isEmpty(user.getEmail()) || user.getEmail().trim().isEmpty()) {
            user.setEmail(dbUser.getEmail());
        } else {
            // 验证邮箱格式
            if (!Pattern.matches(EMAIL_REGEX, user.getEmail())) {
                throw new CustomException("邮箱格式不正确");
            }
            log.debug("更新email为: {}", user.getEmail());
        }
        // bio字段保护
        if (ObjectUtil.isEmpty(user.getBio())) {
            user.setBio(dbUser.getBio());
        }
        // birthday字段保护
        if (ObjectUtil.isEmpty(user.getBirthday())) {
            user.setBirthday(dbUser.getBirthday());
        }
        // account字段保护
        if (ObjectUtil.isEmpty(user.getAccount())) {
            user.setAccount(dbUser.getAccount());
        }

        log.debug("最终要保存的数据 - id: {}, role: {}, phone: {}, email: {}",
                user.getId(), user.getRole(), user.getPhone(), user.getEmail());

        userMapper.updateById(user);

        log.debug("用户信息更新完成 - 用户ID: {}", user.getId());
    }

    /**
     * 根据ID查询
     */
    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<User> selectAll(User user) {
        return userMapper.selectAll(user);
    }

    /**
     * 分页查询
     */
    public PageInfo<User> selectPage(User user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> list = userMapper.selectAll(user);
        return PageInfo.of(list);
    }

    public void disableUser(Integer userId, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("用户不存在");
        }
        if (ObjectUtil.isEmpty(reason)) {
            throw new CustomException("请填写封禁原因");
        }
        userMapper.updateDisableStatus(userId, true, reason.trim());
    }

    public void enableUser(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new CustomException("用户不存在");
        }
        userMapper.updateDisableStatus(userId, false, null);
        // 解封成功后发送站内消息
        try {
            messageService.sendUnbanMessage(userId);
        } catch (Exception e) {
            log.warn("发送解封消息失败: {}", e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    public void updatePassword(Account account) {
        User dbUser = userMapper.selectByUsername(account.getUsername());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException("用户不存在");
        }
        if (!passwordEncoder.matches(account.getPassword(), dbUser.getPassword())) {
            throw new CustomException("原密码错误");
        }
        dbUser.setPassword(passwordEncoder.encode(account.getNewPassword()));
        userMapper.updateById(dbUser);
    }

    // 注册
    public void register(User user) {
        this.add(user);
    }

    /**
     * 根据openid查询用户
     */
    public User selectByOpenid(String openid) {
        return userMapper.selectByOpenid(openid);
    }

    /**
     * 微信登录
     */
    public Account wechatLogin(String openid, String nickname, String avatar) {
        // 检查用户是否已存在
        User dbUser = userMapper.selectByOpenid(openid);
        if (dbUser != null) {
            assertUserLoginAllowed(dbUser);
            userMapper.updateLastLoginTime(dbUser.getId());
            // 用户已存在，直接登录
            String token = jwtTokenUtil.generateToken(dbUser.getId(), dbUser.getUsername(), "USER");

            Account result = new Account();
            result.setId(dbUser.getId());
            result.setUsername(dbUser.getUsername());
            result.setName(dbUser.getName());
            result.setPhone(dbUser.getPhone());
            result.setEmail(dbUser.getEmail());
            result.setRole("USER");
            result.setToken(token);
            result.setAvatar(dbUser.getAvatar());

            return result;
        }

        // 用户不存在，创建新用户
        User user = new User();
        user.setOpenid(openid);
        // 使用完整的时间戳+随机数生成唯一用户名，避免重复
        user.setUsername("wechat_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 10000));
        // 如果nickname为空，使用默认昵称
        user.setName(nickname != null && !nickname.trim().isEmpty() ? nickname : "微信用户");
        user.setAvatar(avatar);
        user.setLoginType("wechat");
        user.setRole("USER");
        user.setPassword(passwordEncoder.encode("123"));

        userMapper.insert(user);

        // 重新查询获取完整的用户信息（包括自增ID）
        User newUser = userMapper.selectByOpenid(openid);
        if (newUser == null) {
            throw new CustomException("创建用户失败");
        }
        userMapper.updateLastLoginTime(newUser.getId());

        // 生成token
        String token = jwtTokenUtil.generateToken(newUser.getId(), newUser.getUsername(), "USER");

        Account result = new Account();
        result.setId(newUser.getId());
        result.setUsername(newUser.getUsername());
        result.setName(newUser.getName());
        result.setPhone(newUser.getPhone());
        result.setEmail(newUser.getEmail());
        result.setRole("USER");
        result.setToken(token);
        result.setAvatar(newUser.getAvatar());

        return result;
    }

    /**
     * 手机号登录（验证码登录）
     * 如果手机号已存在，则登录已有账号
     * 如果手机号不存在，则创建新账号
     */
    public Account phoneLogin(String phone, String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new CustomException("验证码不能为空");
        }

        if (!verificationCodeService.verifyCode(phone, code)) {
            throw new CustomException("验证码错误或已过期");
        }

        if (!Pattern.matches(PHONE_REGEX, phone)) {
            throw new CustomException("手机号格式不正确");
        }

        User dbUser = userMapper.selectByPhone(phone);

        if (dbUser != null) {
            assertUserLoginAllowed(dbUser);
            userMapper.updateLastLoginTime(dbUser.getId());
            // 手机号已存在，直接登录
            String token = jwtTokenUtil.generateToken(dbUser.getId(), dbUser.getUsername(), "USER");

            Account result = new Account();
            result.setId(dbUser.getId());
            result.setUsername(dbUser.getUsername());
            result.setName(dbUser.getName());
            result.setPhone(dbUser.getPhone());
            result.setEmail(dbUser.getEmail());
            result.setRole("USER");
            result.setToken(token);
            result.setAvatar(dbUser.getAvatar());

            return result;
        }

        // 3. 手机号不存在，创建新用户
        User newUser = new User();
        newUser.setPhone(phone);
        // 生成唯一用户名
        newUser.setUsername("phone_" + System.currentTimeMillis());
        // 设置默认昵称
        newUser.setName("手机用户");
        newUser.setRole("USER");
        newUser.setPassword(passwordEncoder.encode("123"));
        newUser.setLoginType("phone");

        userMapper.insert(newUser);

        // 4. 重新查询获取完整的用户信息（包括自增ID）
        User createdUser = userMapper.selectByPhone(phone);
        if (createdUser == null) {
            throw new CustomException("创建用户失败");
        }
        userMapper.updateLastLoginTime(createdUser.getId());

        // 5. 生成token
        String token = jwtTokenUtil.generateToken(createdUser.getId(), createdUser.getUsername(), "USER");

        Account result = new Account();
        result.setId(createdUser.getId());
        result.setUsername(createdUser.getUsername());
        result.setName(createdUser.getName());
        result.setPhone(createdUser.getPhone());
        result.setEmail(createdUser.getEmail());
        result.setRole("USER");
        result.setToken(token);
        result.setAvatar(createdUser.getAvatar());

        return result;
    }

    /**
     * 验证用户信息
     */
    private void validateUser(User user) {
        // 验证用户名
        if (ObjectUtil.isEmpty(user.getUsername())) {
            throw new CustomException("用户名不能为空");
        }

        // 如果姓名为空，自动设置为用户名
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(user.getUsername());
        }

        // 验证手机号
        if (ObjectUtil.isEmpty(user.getPhone())) {
            throw new CustomException("手机号不能为空");
        }
        if (!Pattern.matches(PHONE_REGEX, user.getPhone())) {
            throw new CustomException("手机号格式不正确，请输入11位有效手机号");
        }

        // 验证邮箱（如果邮箱不为空）
        if (ObjectUtil.isNotEmpty(user.getEmail()) && !user.getEmail().trim().isEmpty()) {
            if (!Pattern.matches(EMAIL_REGEX, user.getEmail())) {
                throw new CustomException("邮箱格式不正确");
            }
        }
    }

    /**
     * 重置密码（通过手机号和验证码）
     */
    public void resetPassword(String phone, String code, String newPassword) {
        if (code == null || code.trim().isEmpty()) {
            throw new CustomException("验证码不能为空");
        }

        if (!verificationCodeService.verifyCode(phone, code)) {
            throw new CustomException("验证码错误或已过期");
        }

        if (!Pattern.matches(PHONE_REGEX, phone)) {
            throw new CustomException("手机号格式不正确");
        }

        User dbUser = userMapper.selectByPhone(phone);
        if (dbUser == null) {
            throw new CustomException("手机号不存在");
        }

        if (passwordEncoder.matches(newPassword, dbUser.getPassword())) {
            throw new CustomException("新密码不能与旧密码相同");
        }

        dbUser.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(dbUser);
    }

    public void resetUserPassword(String username, String encodedPassword) {
        User dbUser = userMapper.selectByUsername(username);
        if (dbUser == null) {
            throw new CustomException("用户不存在: " + username);
        }
        dbUser.setPassword(encodedPassword);
        userMapper.updateById(dbUser);
    }

    public void resetAdminPassword(String username, String encodedPassword) {
        com.example.entity.Admin admin = userMapper.selectAdminByUsername(username);
        if (admin == null) {
            throw new CustomException("管理员不存在: " + username);
        }
        admin.setPassword(encodedPassword);
        userMapper.updateAdminById(admin);
    }

    public void resetMerchantPassword(String username, String encodedPassword) {
        com.example.entity.Merchant merchant = userMapper.selectMerchantByUsername(username);
        if (merchant == null) {
            merchant = userMapper.selectMerchantByPhone(username);
        }
        if (merchant == null) {
            throw new CustomException("商家不存在: " + username);
        }
        merchant.setPassword(encodedPassword);
        userMapper.updateMerchantById(merchant);
    }

    public int resetAllUserPasswords(String encodedPassword) {
        return userMapper.updateAllUserPasswords(encodedPassword);
    }

    public int resetAllMerchantPasswords(String encodedPassword) {
        return userMapper.updateAllMerchantPasswords(encodedPassword);
    }

    public int resetAllAdminPasswords(String encodedPassword) {
        return userMapper.updateAllAdminPasswords(encodedPassword);
    }

}
