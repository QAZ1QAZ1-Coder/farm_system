package com.example.service;

import com.example.entity.Cart;
import com.example.entity.Goods;
import com.example.mapper.CartMapper;
import com.example.mapper.GoodsMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Transactional
    public void add(Cart cart) {
        if (cart.getNum() == null || cart.getNum() <= 0) {
            cart.setNum(1);
        }

        Goods goods = goodsMapper.selectById(cart.getGoodsId());
        if (goods == null) {
            throw new RuntimeException("商品不存在");
        }

        if (goods.getStore() != null && goods.getStore() <= 0) {
            throw new RuntimeException("商品库存不足");
        }

        if (cart.getPrice() == null) {
            cart.setPrice(goods.getPrice());
        }

        BigDecimal total = cart.getPrice().multiply(new BigDecimal(cart.getNum()));
        cart.setTotal(total);

        if (cart.getSelected() == null) {
            cart.setSelected(true);
        }

        Cart existCart = cartMapper.selectByUserIdAndGoodsId(cart.getUserId(), cart.getGoodsId());
        if (existCart != null) {
            int newNum = existCart.getNum() + cart.getNum();
            if (goods.getStore() != null && newNum > goods.getStore()) {
                throw new RuntimeException("库存不足，当前库存：" + goods.getStore());
            }
            BigDecimal newTotal = existCart.getPrice().multiply(new BigDecimal(newNum));
            cartMapper.updateNumById(existCart.getId(), newNum, newTotal);

            goods.setStore(goods.getStore() - cart.getNum());
            goodsMapper.updateById(goods);
        } else {
            if (goods.getStore() != null && cart.getNum() > goods.getStore()) {
                throw new RuntimeException("库存不足，当前库存：" + goods.getStore());
            }
            cartMapper.insert(cart);

            goods.setStore(goods.getStore() - cart.getNum());
            goodsMapper.updateById(goods);
        }
    }

    @Transactional
    public void deleteById(Integer id) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null) {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() + cart.getNum());
                goodsMapper.updateById(goods);
            }
            cartMapper.deleteById(id);
        }
    }

    @Transactional
    public void deleteByUserId(Integer userId) {
        List<Cart> carts = cartMapper.selectByUserId(userId);
        for (Cart cart : carts) {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() + cart.getNum());
                goodsMapper.updateById(goods);
            }
        }
        cartMapper.deleteByUserId(userId);
    }

    public void updateById(Cart cart) {
        if (cart.getNum() != null && cart.getPrice() != null) {
            BigDecimal total = cart.getPrice().multiply(new BigDecimal(cart.getNum()));
            cart.setTotal(total);
        }
        cartMapper.updateById(cart);
    }

    @Transactional
    public void updateNum(Integer id, Integer num) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null && num > 0) {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods != null) {
                int diff = num - cart.getNum();
                int newStore = goods.getStore() - diff;
                if (newStore < 0) {
                    throw new RuntimeException("库存不足");
                }
                goods.setStore(newStore);
                goodsMapper.updateById(goods);
            }
            BigDecimal total = cart.getPrice().multiply(new BigDecimal(num));
            cartMapper.updateNumById(id, num, total);
        }
    }

    public void updateSelected(Integer id, Boolean selected) {
        cartMapper.updateSelectedById(id, selected);
    }

    public void updateAllSelected(Integer userId, Boolean selected) {
        cartMapper.updateAllSelected(userId, selected);
    }

    public void updateAddress(Integer userId, Integer addressId) {
        cartMapper.updateAddressByUserId(userId, addressId);
    }

    public Cart selectById(Integer id) {
        return cartMapper.selectById(id);
    }

    public List<Cart> selectByUserId(Integer userId) {
        return cartMapper.selectByUserId(userId);
    }

    public List<Cart> selectSelectedByUserId(Integer userId) {
        return cartMapper.selectSelectedByUserId(userId);
    }

    @Transactional
    public void deleteSelected(Integer userId) {
        List<Cart> selectedCarts = cartMapper.selectSelectedByUserId(userId);
        for (Cart cart : selectedCarts) {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() + cart.getNum());
                goodsMapper.updateById(goods);
            }
        }
        cartMapper.deleteSelectedByUserId(userId);
    }

    public int getCartCount(Integer userId) {
        List<Cart> carts = cartMapper.selectByUserId(userId);
        return carts != null ? carts.size() : 0;
    }
}
