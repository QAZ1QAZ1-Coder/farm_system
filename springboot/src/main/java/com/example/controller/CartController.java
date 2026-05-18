package com.example.controller;

import com.example.common.Result;
import com.example.entity.Cart;
import com.example.service.CartService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @PostMapping("/add")
    public Result add(@RequestBody Cart cart, @RequestAttribute("userId") Integer userId,
            @RequestAttribute("role") String role) {
        if (!"USER".equals(role)) {
            return Result.error("无权操作购物车，仅用户可操作");
        }
        cart.setUserId(userId);
        try {
            cartService.add(cart);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Cart cart = cartService.selectById(id);
        if (cart == null) {
            return Result.error("购物车项不存在");
        }

        if (!cart.getUserId().equals(currentUserId)) {
            return Result.error("无权删除他人购物车商品");
        }

        cartService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteByUser/{userId}")
    public Result deleteByUserId(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权清空他人购物车");
        }

        cartService.deleteByUserId(userId);
        return Result.success();
    }

    @DeleteMapping("/deleteSelected/{userId}")
    public Result deleteSelected(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权操作他人购物车");
        }

        cartService.deleteSelected(userId);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Cart cart, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Cart existCart = cartService.selectById(cart.getId());
        if (existCart == null) {
            return Result.error("购物车项不存在");
        }

        if (!existCart.getUserId().equals(currentUserId)) {
            return Result.error("无权修改他人购物车商品");
        }

        cartService.updateById(cart);
        return Result.success();
    }

    @PutMapping("/updateNum")
    public Result updateNum(@RequestBody Cart cart, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Cart existCart = cartService.selectById(cart.getId());
        if (existCart == null) {
            return Result.error("购物车项不存在");
        }

        if (!existCart.getUserId().equals(currentUserId)) {
            return Result.error("无权修改他人购物车商品");
        }

        cartService.updateNum(cart.getId(), cart.getNum());
        return Result.success();
    }

    @PutMapping("/updateSelected")
    public Result updateSelected(@RequestParam Integer id, @RequestParam Boolean selected, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Cart cart = cartService.selectById(id);
        if (cart == null) {
            return Result.error("购物车项不存在");
        }

        if (!cart.getUserId().equals(currentUserId)) {
            return Result.error("无权操作他人购物车");
        }

        cartService.updateSelected(id, selected);
        return Result.success();
    }

    @PutMapping("/updateAllSelected")
    public Result updateAllSelected(@RequestParam Integer userId, @RequestParam Boolean selected,
            HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权操作他人购物车");
        }

        cartService.updateAllSelected(userId, selected);
        return Result.success();
    }

    @PutMapping("/updateAddress")
    public Result updateAddress(@RequestParam Integer userId, @RequestParam Integer addressId,
            HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权操作他人购物车");
        }

        cartService.updateAddress(userId, addressId);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        Cart cart = cartService.selectById(id);
        if (cart == null) {
            return Result.error("购物车项不存在");
        }

        if (!cart.getUserId().equals(currentUserId)) {
            return Result.error("无权查看他人购物车");
        }

        return Result.success(cart);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权查看他人购物车");
        }

        List<Cart> list = cartService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/selectSelected/{userId}")
    public Result selectSelected(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权查看他人购物车");
        }

        List<Cart> list = cartService.selectSelectedByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/count/{userId}")
    public Result getCartCount(@PathVariable Integer userId, HttpServletRequest request) {
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (currentUserId == null) {
            return Result.error("请先登录");
        }

        if (!currentUserId.equals(userId)) {
            return Result.error("无权查看他人购物车");
        }

        int count = cartService.getCartCount(userId);
        return Result.success(count);
    }
}
