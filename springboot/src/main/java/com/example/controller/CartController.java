package com.example.controller;

import com.example.common.Result;
import com.example.entity.Cart;
import com.example.service.CartService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Resource
    private CartService cartService;

    @PostMapping("/add")
    public Result add(@RequestBody Cart cart) {
        try {
            cartService.add(cart);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        cartService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/deleteByUser/{userId}")
    public Result deleteByUserId(@PathVariable Integer userId) {
        cartService.deleteByUserId(userId);
        return Result.success();
    }

    @DeleteMapping("/deleteSelected/{userId}")
    public Result deleteSelected(@PathVariable Integer userId) {
        cartService.deleteSelected(userId);
        return Result.success();
    }

    @PutMapping("/update")
    public Result updateById(@RequestBody Cart cart) {
        cartService.updateById(cart);
        return Result.success();
    }

    @PutMapping("/updateNum")
    public Result updateNum(@RequestBody Cart cart) {
        cartService.updateNum(cart.getId(), cart.getNum());
        return Result.success();
    }

    @PutMapping("/updateSelected")
    public Result updateSelected(@RequestParam Integer id, @RequestParam Boolean selected) {
        cartService.updateSelected(id, selected);
        return Result.success();
    }

    @PutMapping("/updateAllSelected")
    public Result updateAllSelected(@RequestParam Integer userId, @RequestParam Boolean selected) {
        cartService.updateAllSelected(userId, selected);
        return Result.success();
    }

    @PutMapping("/updateAddress")
    public Result updateAddress(@RequestParam Integer userId, @RequestParam Integer addressId) {
        cartService.updateAddress(userId, addressId);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Cart cart = cartService.selectById(id);
        return Result.success(cart);
    }

    @GetMapping("/selectByUserId/{userId}")
    public Result selectByUserId(@PathVariable Integer userId) {
        List<Cart> list = cartService.selectByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/selectSelected/{userId}")
    public Result selectSelected(@PathVariable Integer userId) {
        List<Cart> list = cartService.selectSelectedByUserId(userId);
        return Result.success(list);
    }

    @GetMapping("/count/{userId}")
    public Result getCartCount(@PathVariable Integer userId) {
        int count = cartService.getCartCount(userId);
        return Result.success(count);
    }
}
