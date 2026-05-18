package com.example.controller;

import com.example.common.Result;
import com.example.entity.Address;
import com.example.service.AddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/address")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    /**
     * 新增地址
     */
    @PostMapping("/add")
    public Result add(@RequestBody Address address, @RequestAttribute("userId") Integer userId) {
        address.setUserId(userId);
        addressService.add(address);
        return Result.success();
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, @RequestAttribute("userId") Integer userId) {
        Address address = addressService.selectById(id);
        if (address == null) {
            return Result.error("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            return Result.error("无权删除他人地址");
        }
        addressService.deleteById(id);
        return Result.success();
    }

    /**
     * 修改地址
     */
    @PutMapping("/update")
    public Result updateById(@RequestBody Address address, @RequestAttribute("userId") Integer userId) {
        Address existing = addressService.selectById(address.getId());
        if (existing == null) {
            return Result.error("地址不存在");
        }
        if (!existing.getUserId().equals(userId)) {
            return Result.error("无权修改他人地址");
        }
        address.setUserId(userId);
        addressService.updateById(address);
        return Result.success();
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id, @RequestAttribute("userId") Integer userId) {
        Address address = addressService.selectById(id);
        if (address == null) {
            return Result.error("地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            return Result.error("无权查看他人地址");
        }
        return Result.success(address);
    }

    /**
     * 查询用户的所有地址
     */
    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权查看他人地址");
        }

        List<Address> list = addressService.selectByUserId(userId);
        return Result.success(list);
    }

    /**
     * 查询用户的默认地址
     */
    @GetMapping("/selectDefaultByUserId/{userId}")
    public Result selectDefaultByUserId(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权查看他人地址");
        }

        Address address = addressService.selectDefaultByUserId(userId);
        return Result.success(address);
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/setDefault/{id}")
    public Result setDefault(@PathVariable Integer id, @RequestParam Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        String role = (String) request.getAttribute("role");

        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId) && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无权操作他人地址");
        }

        addressService.setDefault(id, userId);
        return Result.success();
    }

    /**
     * 管理员获取所有地址（包含用户信息）
     */
    @GetMapping("/admin/all")
    public Result getAllAddressesWithUser(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无管理员权限");
        }
        List<Address> list = addressService.selectAllWithUser();
        return Result.success(list);
    }

    /**
     * 管理员删除地址
     */
    @DeleteMapping("/admin/delete/{id}")
    public Result adminDelete(@PathVariable Integer id, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return Result.error("无管理员权限");
        }
        addressService.deleteById(id);
        return Result.success();
    }
}