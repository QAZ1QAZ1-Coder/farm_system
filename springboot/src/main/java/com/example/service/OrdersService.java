package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.example.entity.Address;
import com.example.entity.Cart;
import com.example.entity.Goods;
import com.example.entity.Orders;
import com.example.exception.CustomException;
import com.example.mapper.AddressMapper;
import com.example.mapper.CartMapper;
import com.example.mapper.OrdersMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrdersService {

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private GoodsService goodsService;
    @Resource
    private AddressMapper addressMapper;
    @Resource
    private CartMapper cartMapper;

    private static final int PAY_EXPIRE_MINUTES = 30;

    private String generateOrderNo() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String timestamp = String.format("%04d%02d%02d%02d%02d%02d",
                now.getYear(), now.getMonthValue(), now.getDayOfMonth(),
                now.getHour(), now.getMinute(), now.getSecond());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return timestamp + random;
    }

    /**
     * 新增
     */
    // @Transactional 保证了订单创建和库存扣减的一致性，防止出现库存扣了订单没创建的数据不一致问题。

    // 第三步：核心业务逻辑处理
    @Transactional
    public void add(Orders orders) {
        // 2.1验证地址是否存在
        if (orders.getAddressId() == null) {
            throw new CustomException("请选择收货地址");
        }
        Address address = addressMapper.selectById(orders.getAddressId());
        if (address == null) {
            throw new CustomException("收货地址不存在");
        }
        if (!address.getUserId().equals(orders.getUserId())) {
            throw new CustomException("收货地址不属于当前用户");
        }
        // 2.2 生成订单基础信息
        orders.setOrderNo(IdUtil.fastSimpleUUID());
        orders.setTime(DateUtil.now());
        orders.setStatus("待支付");
        orders.setExpireTime(LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES));
        // 2.3 库存检查与扣减
        Goods goods = goodsService.selectById(orders.getGoodsId());
        if (goods == null) {
            throw new CustomException("商品不存在");
        }
        int store = goods.getStore() - orders.getNum();
        if (store < 0) {
            throw new CustomException("商品库存不足");
        }
        // 2.4 库存扣减 + 订单创建
        goods.setStore(store);
        goodsService.updateById(goods);// 更新库存
        ordersMapper.insert(orders);// 创建订单
    }

    @Transactional
    public void addFromCart(Orders orders) {
        if (orders.getAddressId() == null) {
            throw new CustomException("请选择收货地址");
        }

        Address address = addressMapper.selectById(orders.getAddressId());
        if (address == null) {
            throw new CustomException("收货地址不存在");
        }
        if (!address.getUserId().equals(orders.getUserId())) {
            throw new CustomException("收货地址不属于当前用户");
        }

        if (orders.getOrderItemList() == null || orders.getOrderItemList().isEmpty()) {
            throw new CustomException("购物车中没有商品");
        }

        String orderNo = orders.getOrderNo() != null ? orders.getOrderNo() : generateOrderNo();
        String time = orders.getTime() != null ? orders.getTime() : DateUtil.now();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES);

        for (Orders item : orders.getOrderItemList()) {
            Goods goods = goodsService.selectById(item.getGoodsId());
            if (goods == null) {
                throw new CustomException("商品不存在: " + item.getGoodsId());
            }

            int store = goods.getStore() - item.getNum();
            if (store < 0) {
                throw new CustomException("商品库存不足: " + goods.getName());
            }

            goods.setStore(store);
            goodsService.updateById(goods);

            Orders orderItem = new Orders();
            orderItem.setOrderNo(orderNo);
            orderItem.setUserId(orders.getUserId());
            orderItem.setAddressId(orders.getAddressId());
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setNum(item.getNum());
            orderItem.setPrice(item.getPrice());
            orderItem.setTotal(item.getTotal());
            orderItem.setTime(time);
            orderItem.setStatus("待发货");
            orderItem.setPaymentMethod(orders.getPaymentMethod());
            orderItem.setPayTime(LocalDateTime.now());
            ordersMapper.insert(orderItem);
        }

        if (orders.getCartIds() != null && !orders.getCartIds().isEmpty()) {
            for (Integer cartId : orders.getCartIds()) {
                cartMapper.deleteById(cartId);
            }
        }
    }

    @Transactional
    public Integer addFromDirect(Orders orders) {
        if (orders.getAddressId() == null) {
            throw new CustomException("请选择收货地址");
        }

        Address address = addressMapper.selectById(orders.getAddressId());
        if (address == null) {
            throw new CustomException("收货地址不存在");
        }
        if (!address.getUserId().equals(orders.getUserId())) {
            throw new CustomException("收货地址不属于当前用户");
        }

        if (orders.getOrderItemList() == null || orders.getOrderItemList().isEmpty()) {
            throw new CustomException("没有商品信息");
        }

        String orderNo = orders.getOrderNo() != null ? orders.getOrderNo() : generateOrderNo();
        String time = orders.getTime() != null ? orders.getTime() : DateUtil.now();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES);

        Integer firstOrderId = null;

        for (Orders item : orders.getOrderItemList()) {
            Goods goods = goodsService.selectById(item.getGoodsId());
            if (goods == null) {
                throw new CustomException("商品不存在: " + item.getGoodsId());
            }

            int store = goods.getStore() - item.getNum();
            if (store < 0) {
                throw new CustomException("商品库存不足: " + goods.getName());
            }

            goods.setStore(store);
            goodsService.updateById(goods);

            Orders orderItem = new Orders();
            orderItem.setOrderNo(orderNo);
            orderItem.setUserId(orders.getUserId());
            orderItem.setAddressId(orders.getAddressId());
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setNum(item.getNum());
            orderItem.setPrice(item.getPrice());
            orderItem.setTotal(item.getTotal());
            orderItem.setTime(time);
            orderItem.setStatus("待支付");
            orderItem.setExpireTime(expireTime);
            ordersMapper.insert(orderItem);

            if (firstOrderId == null) {
                firstOrderId = orderItem.getId();
            }
        }

        return firstOrderId;
    }

    // 第三步：核心业务逻辑处理
    // @Transactional
    // public void add(Orders orders) {
    // // 3.1：地址验证（必须存在且属于用户）
    // Address address = addressMapper.selectById(orders.getAddressId());
    // if (!address.getUserId().equals(orders.getUserId())) {
    // throw new CustomException("收货地址不属于当前用户");
    // }
    // // 3.2：库存扣减（核心业务）
    // Goods goods = goodsService.selectById(orders.getGoodsId());
    // int store = goods.getStore() - orders.getNum();
    // if (store < 0){
    // throw new CustomException("商品库存不足");
    // }
    // // 3.3：同步操作（库存更新 + 订单创建）
    // goods.setStore(store);
    // goodsService.updateById(goods);
    // ordersMapper.insert(orders);
    // }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    /**
     * 修改
     */

    // 第四步：核心业务逻辑处理
    public void updateById(Orders orders) {
        // 4.1. 查询原订单信息（获取当前状态）
        Orders dbOrder = ordersMapper.selectById(orders.getId());
        // 4.2. 处理状态转换逻辑
        String oldStatus = dbOrder.getStatus(); // 原状态："待支付"
        String newStatus = orders.getStatus(); // 新状态："待发货"
        // 4.3. 支付成功处理（待支付 → 待发货）
        if ("待支付".equals(oldStatus) &&
                "待发货".equals(newStatus)) {
        }

        // 4.4. 取消订单处理（待支付 → 已取消）
        if ("待支付".equals(oldStatus) && "已取消".equals(newStatus)) {
            // 返还库存
            Goods goods = goodsService.selectById(orders.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() + orders.getNum());
                goodsService.updateById(goods);
            }
        }

        // ✅ 5. 更新订单状态到数据库
        ordersMapper.updateById(orders);
    }

    /**
     * 根据ID查询
     */
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    /**
     * 查询所有
     */
    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    /**
     * 分页查询
     */
    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);
        return PageInfo.of(list);
    }

    /**
     * 支付成功
     */
    @Transactional
    public void paySuccess(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }
        if (!"待支付".equals(order.getStatus())) {
            throw new CustomException("订单状态不正确");
        }

        order.setStatus("待发货");
        order.setPayTime(LocalDateTime.now());
        ordersMapper.updateById(order);
    }

    /**
     * 支付订单
     */
    @Transactional
    public void pay(Orders orders) {
        if (orders.getOrderId() != null) {
            Orders order = ordersMapper.selectById(orders.getOrderId());
            if (order == null) {
                throw new CustomException("订单不存在");
            }
            if (!"待支付".equals(order.getStatus())) {
                throw new CustomException("订单状态不正确");
            }

            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            for (Orders orderItem : ordersByNo) {
                if ("待支付".equals(orderItem.getStatus())) {
                    orderItem.setStatus("待发货");
                    orderItem.setPaymentMethod(orders.getPaymentMethod());
                    orderItem.setPayTime(LocalDateTime.now());
                    ordersMapper.updateById(orderItem);

                    goodsService.updateSold(orderItem.getGoodsId(), orderItem.getNum());
                }
            }
        } else if (orders.getOrderNo() != null) {
            String orderNo = orders.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            if (ordersByNo == null || ordersByNo.isEmpty()) {
                throw new CustomException("订单不存在");
            }

            for (Orders orderItem : ordersByNo) {
                if ("待支付".equals(orderItem.getStatus())) {
                    orderItem.setStatus("待发货");
                    orderItem.setPaymentMethod(orders.getPaymentMethod());
                    orderItem.setPayTime(LocalDateTime.now());
                    ordersMapper.updateById(orderItem);

                    goodsService.updateSold(orderItem.getGoodsId(), orderItem.getNum());
                }
            }
        }
    }

    /**
     * 取消订单并恢复库存
     */
    @Transactional
    public void cancelOrder(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }
        if (!"待支付".equals(order.getStatus())) {
            throw new CustomException("只能取消待支付的订单");
        }

        String orderNo = order.getOrderNo();

        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
        for (Orders orderItem : ordersByNo) {
            if ("待支付".equals(orderItem.getStatus())) {
                Goods goods = goodsService.selectById(orderItem.getGoodsId());
                if (goods != null) {
                    goods.setStore(goods.getStore() + orderItem.getNum());
                    goodsService.updateById(goods);
                }
                orderItem.setStatus("已取消");
                ordersMapper.updateById(orderItem);
            }
        }
    }

    /**
     * 处理超时订单
     */
    @Transactional
    public void processExpiredOrders() {
        List<Orders> expiredOrders = ordersMapper.selectExpiredOrders();
        for (Orders order : expiredOrders) {
            Goods goods = goodsService.selectById(order.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() + order.getNum());
                goodsService.updateById(goods);
            }
            order.setStatus("已取消");
            ordersMapper.updateById(order);
        }
    }

    /**
     * 申请退款
     */
    @Transactional
    public void applyRefund(Orders orders) {
        Orders order = ordersMapper.selectById(orders.getId());
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        String status = order.getStatus();
        if (!"待发货".equals(status) && !"已发货".equals(status) && !"已完成".equals(status)) {
            throw new CustomException("当前订单状态不支持退款");
        }

        if ("已发货".equals(status) || "已完成".equals(status)) {
            if (orders.getRefundReason() == null || orders.getRefundReason().trim().isEmpty()) {
                throw new CustomException("请填写退款原因");
            }
        }

        order.setRefundReason(orders.getRefundReason());
        order.setRefundType(order.getPaymentMethod());
        order.setRefundTime(LocalDateTime.now());
        order.setRefundStatus("待审核");
        ordersMapper.updateById(order);
    }

    /**
     * 取消退款申请
     */
    @Transactional
    public void cancelRefund(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待审核".equals(order.getRefundStatus())) {
            throw new CustomException("只能取消待审核的退款申请");
        }

        order.setRefundStatus(null);
        order.setRefundReason(null);
        order.setRefundType(null);
        order.setRefundTime(null);
        ordersMapper.updateById(order);
    }

    /**
     * 管理员审核退款
     */
    @Transactional
    public void auditRefund(Orders orders) {
        Orders order = ordersMapper.selectById(orders.getId());
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待审核".equals(order.getRefundStatus())) {
            throw new CustomException("订单不在待审核状态");
        }

        if ("已同意".equals(orders.getRefundStatus())) {
            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            for (Orders orderItem : ordersByNo) {
                if ("待审核".equals(orderItem.getRefundStatus())) {
                    Goods goods = goodsService.selectById(orderItem.getGoodsId());
                    if (goods != null) {
                        goods.setStore(goods.getStore() + orderItem.getNum());
                        goodsService.updateById(goods);
                    }

                    goodsService.updateSold(orderItem.getGoodsId(), -orderItem.getNum());

                    orderItem.setStatus("已退款");
                    orderItem.setRefundStatus("已同意");
                    orderItem.setRefundType(orderItem.getPaymentMethod());
                    ordersMapper.updateById(orderItem);
                }
            }
        } else if ("已拒绝".equals(orders.getRefundStatus())) {
            order.setRefundStatus("已拒绝");
            order.setRefundRejectReason(orders.getRefundRejectReason());
            ordersMapper.updateById(order);
        }
    }

    /**
     * 确认收货
     */
    @Transactional
    public void confirmReceipt(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"已发货".equals(order.getStatus())) {
            throw new CustomException("只能确认已发货的订单");
        }

        order.setStatus("已完成");
        order.setCompleteTime(LocalDateTime.now());
        ordersMapper.updateById(order);
    }

    /**
     * 发货
     */
    @Transactional
    public void deliver(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待发货".equals(order.getStatus())) {
            throw new CustomException("只能发货待发货的订单");
        }

        String orderNo = order.getOrderNo();
        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

        for (Orders orderItem : ordersByNo) {
            if ("待发货".equals(orderItem.getStatus())) {
                orderItem.setStatus("已发货");
                orderItem.setDeliveryTime(LocalDateTime.now());
                ordersMapper.updateById(orderItem);
            }
        }
    }

    /**
     * 查询待审核退款订单
     */
    public List<Orders> selectRefundOrders() {
        return ordersMapper.selectRefundOrders();
    }
}