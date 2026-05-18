package com.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class VerificationCodeService {
    
    private static final Logger log = LoggerFactory.getLogger(VerificationCodeService.class);
    private static final Map<String, VerificationCode> codeStore = new ConcurrentHashMap<>();
    private static final long CODE_EXPIRE_TIME = 5 * 60 * 1000; // 5分钟过期
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final Random random = new Random();
    
    public VerificationCodeService() {
        // 每分钟清理过期的验证码
        scheduler.scheduleAtFixedRate(this::cleanExpiredCodes, 1, 1, TimeUnit.MINUTES);
    }
    
    /**
     * 生成6位随机验证码并发送给指定手机号（模拟）
     */
    public String generateAndSendCode(String phone) {
        String code = generateCode();
        VerificationCode verificationCode = new VerificationCode(code, System.currentTimeMillis() + CODE_EXPIRE_TIME);
        codeStore.put(phone, verificationCode);
        
        // 在实际项目中，这里应该调用短信服务发送验证码
        // 例如：smsService.sendSms(phone, "您的验证码是：" + code + "，5分钟内有效");
        log.info("=== 验证码发送成功 === 手机号: {}, 验证码: {}, 有效期: 5分钟", phone, code);
        
        return code;
    }
    
    /**
     * 验证验证码是否正确
     */
    public boolean verifyCode(String phone, String inputCode) {
        if (phone == null || inputCode == null) {
            return false;
        }
        
        VerificationCode storedCode = codeStore.get(phone);
        if (storedCode == null) {
            return false;
        }
        
        if (System.currentTimeMillis() > storedCode.expireTime) {
            codeStore.remove(phone);
            return false;
        }
        
        if (storedCode.code.equals(inputCode)) {
            codeStore.remove(phone); // 验证成功后删除验证码，防止重复使用
            return true;
        }
        
        return false;
    }
    
    /**
     * 生成6位随机数字验证码
     */
    private String generateCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    /**
     * 清理过期的验证码
     */
    private void cleanExpiredCodes() {
        long currentTime = System.currentTimeMillis();
        codeStore.entrySet().removeIf(entry -> currentTime > entry.getValue().expireTime);
    }
    
    /**
     * 获取验证码剩余有效时间（秒）
     */
    public int getRemainingTime(String phone) {
        VerificationCode code = codeStore.get(phone);
        if (code == null) {
            return 0;
        }
        long remaining = code.expireTime - System.currentTimeMillis();
        return Math.max(0, (int) (remaining / 1000));
    }
    
    /**
     * 删除指定手机号的验证码
     */
    public void deleteCode(String phone) {
        codeStore.remove(phone);
    }
    
    /**
     * 验证码内部类
     */
    private static class VerificationCode {
        String code;
        long expireTime;
        
        VerificationCode(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }
    }
}
