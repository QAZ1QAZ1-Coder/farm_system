package com.example.controller;

import com.example.common.Result;
import com.example.service.VerificationCodeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/verification")
public class VerificationCodeController {

    @Resource
    private VerificationCodeService verificationCodeService;

    @Value("${verification.dev-mode:false}")
    private boolean devMode;

    @PostMapping("/send")
    public Result sendCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");

        if (phone == null || phone.trim().isEmpty()) {
            return Result.error("手机号不能为空");
        }

        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Result.error("手机号格式不正确");
        }

        String code = verificationCodeService.generateAndSendCode(phone);

        Map<String, Object> data = new HashMap<>();
        data.put("expireTime", 300);

        if (devMode) {
            data.put("code", code);
        }

        return Result.success(data);
    }

    @PostMapping("/verify")
    public Result verifyCode(@RequestBody Map<String, String> params) {
        String phone = params.get("phone");
        String code = params.get("code");

        if (phone == null || phone.trim().isEmpty()) {
            return Result.error("手机号不能为空");
        }

        if (code == null || code.trim().isEmpty()) {
            return Result.error("验证码不能为空");
        }

        boolean isValid = verificationCodeService.verifyCode(phone, code);

        if (isValid) {
            return Result.success("验证成功");
        } else {
            return Result.error("验证码错误或已过期");
        }
    }

    @GetMapping("/remainingTime")
    public Result getRemainingTime(@RequestParam String phone) {
        int remainingTime = verificationCodeService.getRemainingTime(phone);
        return Result.success(remainingTime);
    }
}
