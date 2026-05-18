package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.example.entity.Address;
import com.example.entity.Cart;
import com.example.entity.Goods;
import com.example.entity.Merchant;
import com.example.entity.MerchantTransaction;
import com.example.entity.Notice;
import com.example.entity.OrderItem;
import com.example.entity.Orders;
import com.example.event.MessageEventPublisher;
import com.example.event.MessageEventType;
import com.example.exception.CustomException;
import com.example.mapper.AddressMapper;
import com.example.mapper.CartMapper;
import com.example.mapper.GoodsMapper;
import com.example.mapper.MerchantMapper;
import com.example.mapper.OrderItemMapper;
import com.example.mapper.OrdersMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
public class OrdersService {

    private static final Logger log = LoggerFactory.getLogger(OrdersService.class);

    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private GoodsService goodsService;
    @Resource
    private AddressMapper addressMapper;
    @Resource
    private CartMapper cartMapper;
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private NoticeService noticeService;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private GoodsMapper goodsMapper;
    @Resource
    private MessageService messageService;
    @Resource
    private MessageEventPublisher messageEventPublisher;
    @Resource
    private MerchantTransactionService merchantTransactionService;

    private static final BigDecimal DEFAULT_COMMISSION_RATE = new BigDecimal("0.08");

    private void calculateCommission(Orders orderItem, Integer merchantId) {
        Merchant merchant = merchantMapper.findById(merchantId);
        BigDecimal rate = (merchant != null && merchant.getCommissionRate() != null)
                ? merchant.getCommissionRate()
                : DEFAULT_COMMISSION_RATE;
        BigDecimal totalAmount = orderItem.getTotalAmount() != null ? orderItem.getTotalAmount() : BigDecimal.ZERO;
        BigDecimal platformFee = totalAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sellerIncome = totalAmount.subtract(platformFee).setScale(2, RoundingMode.HALF_UP);
        orderItem.setPlatformFee(platformFee);
        orderItem.setSellerIncome(sellerIncome);
    }

    @jakarta.annotation.PostConstruct
    public void initOrderItems() {
        try {
            Orders query = new Orders();
            List<Orders> allOrders = ordersMapper.selectAll(query);
            int count = 0;
            for (Orders order : allOrders) {
                List<OrderItem> existing = orderItemMapper.selectByOrderId(order.getId());
                if (existing == null || existing.isEmpty()) {
                    if (order.getGoodsId() != null) {
                        Goods goods = goodsService.selectById(order.getGoodsId());
                        if (goods != null) {
                            OrderItem item = new OrderItem();
                            item.setOrderId(order.getId());
                            item.setOrderNo(order.getOrderNo());
                            item.setGoodsId(goods.getId());
                            item.setGoodsName(goods.getName());
                            item.setGoodsImg(goods.getImg());
                            item.setPrice(goods.getPrice() != null ? goods.getPrice() : java.math.BigDecimal.ZERO);
                            item.setNum(order.getNum());
                            java.math.BigDecimal total = (goods.getPrice() != null ? goods.getPrice()
                                    : java.math.BigDecimal.ZERO)
                                    .multiply(
                                            java.math.BigDecimal.valueOf(order.getNum() != null ? order.getNum() : 1));
                            item.setTotal(total);
                            orderItemMapper.insert(item);
                            count++;
                        }
                    }
                }
            }
            if (count > 0) {
                log.info("订单快照初始化完成，补充了 {} 条 order_item 记录", count);
            }
        } catch (Exception e) {
            log.error("订单快照初始化失败: {}", e.getMessage(), e);
        }
    }

    @PostConstruct
    public void fixRefundStatusData() {
        try {
            Orders query = new Orders();
            List<Orders> allOrders = ordersMapper.selectAll(query);
            int fixed = 0;
            for (Orders order : allOrders) {
                if ("已同意".equals(order.getRefundStatus()) && !"已退款".equals(order.getStatus())) {
                    order.setStatus("已退款");
                    ordersMapper.updateById(order);
                    fixed++;
                }
            }
            if (fixed > 0) {
                log.info("退款状态数据修正完成，修正了 {} 条订单 status→已退款", fixed);
            }
        } catch (Exception e) {
            log.error("退款状态数据修正失败: {}", e.getMessage(), e);
        }
    }

    private static final int PAY_EXPIRE_MINUTES = 15;

    private String generateOrderNo() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String timestamp = String.format("%04d%02d%02d%02d%02d%02d",
                now.getYear(), now.getMonthValue(), now.getDayOfMonth(),
                now.getHour(), now.getMinute(), now.getSecond());
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return timestamp + random;
    }

    private void saveOrderItem(Orders order, Goods goods) {
        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setOrderNo(order.getOrderNo());
        item.setGoodsId(goods.getId());
        item.setGoodsName(goods.getName());
        item.setGoodsImg(goods.getImg());
        item.setPrice(goods.getPrice() != null ? goods.getPrice() : java.math.BigDecimal.ZERO);
        item.setNum(order.getNum());
        java.math.BigDecimal total = (goods.getPrice() != null ? goods.getPrice() : java.math.BigDecimal.ZERO)
                .multiply(java.math.BigDecimal.valueOf(order.getNum() != null ? order.getNum() : 1));
        item.setTotal(total);
        orderItemMapper.insert(item);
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
        if (!java.util.Objects.equals(address.getUserId(), orders.getUserId())) {
            throw new CustomException("收货地址不属于当前用户");
        }
        // 2.2 生成订单基础信息
        orders.setOrderNo(IdUtil.fastSimpleUUID());
        orders.setTime(LocalDateTime.now());
        orders.setStatus("待支付");
        orders.setExpireTime(LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES));
        // 2.3 库存检查与原子扣减
        Goods goods = goodsService.selectById(orders.getGoodsId());
        if (goods == null) {
            throw new CustomException("商品不存在");
        }
        int affected = goodsMapper.decreaseStock(orders.getGoodsId(), orders.getNum());
        if (affected == 0) {
            throw new CustomException("商品库存不足");
        }

        // 检查库存预警并发送消息
        Goods updatedGoods = goodsService.selectById(orders.getGoodsId());
        if (updatedGoods != null && updatedGoods.getStore() != null) {
            checkAndSendInventoryWarning(updatedGoods);
        }

        // 2.4 设置商家ID和总金额
        orders.setMerchantId(goods.getMerchantId());
        BigDecimal shipFee = goods.getShipFee() != null ? goods.getShipFee() : BigDecimal.ZERO;
        BigDecimal totalAmount = goods.getPrice().multiply(BigDecimal.valueOf(orders.getNum()));
        orders.setTotalAmount(totalAmount);
        orders.setShipFee(shipFee);
        calculateCommission(orders, orders.getMerchantId());
        // 2.5 订单创建
        ordersMapper.insert(orders);
        saveOrderItem(orders, goods);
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
        if (!java.util.Objects.equals(address.getUserId(), orders.getUserId())) {
            throw new CustomException("收货地址不属于当前用户");
        }

        if (orders.getOrderItemList() == null || orders.getOrderItemList().isEmpty()) {
            throw new CustomException("购物车中没有商品");
        }

        String orderNo = orders.getOrderNo() != null ? orders.getOrderNo() : generateOrderNo();
        LocalDateTime time = orders.getTime() != null ? orders.getTime() : LocalDateTime.now();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES);

        for (Orders item : orders.getOrderItemList()) {
            Goods goods = goodsService.selectById(item.getGoodsId());
            if (goods == null) {
                throw new CustomException("商品不存在: " + item.getGoodsId());
            }

            int affected = goodsMapper.decreaseStock(item.getGoodsId(), item.getNum());
            if (affected == 0) {
                throw new CustomException("商品库存不足: " + goods.getName());
            }

            // 检查库存预警并发送消息
            Goods updatedGoods = goodsService.selectById(item.getGoodsId());
            if (updatedGoods != null && updatedGoods.getStore() != null) {
                checkAndSendInventoryWarning(updatedGoods);
            }

            Orders orderItem = new Orders();
            orderItem.setOrderNo(orderNo);
            orderItem.setUserId(orders.getUserId());
            orderItem.setMerchantId(goods.getMerchantId());
            orderItem.setAddressId(orders.getAddressId());
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setNum(item.getNum());
            orderItem.setPrice(item.getPrice());
            orderItem.setTotal(item.getTotal());
            BigDecimal shipFee = goods.getShipFee() != null ? goods.getShipFee() : BigDecimal.ZERO;
            BigDecimal totalAmount = item.getPrice().multiply(BigDecimal.valueOf(item.getNum()));
            orderItem.setTotalAmount(totalAmount);
            orderItem.setShipFee(shipFee);
            calculateCommission(orderItem, goods.getMerchantId());
            orderItem.setTime(time);
            orderItem.setStatus("待发货");
            orderItem.setPaymentMethod(orders.getPaymentMethod());
            orderItem.setPayTime(LocalDateTime.now());
            ordersMapper.insert(orderItem);
            saveOrderItem(orderItem, goods);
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
        if (!java.util.Objects.equals(address.getUserId(), orders.getUserId())) {
            throw new CustomException("收货地址不属于当前用户");
        }

        if (orders.getOrderItemList() == null || orders.getOrderItemList().isEmpty()) {
            throw new CustomException("没有商品信息");
        }

        String orderNo = orders.getOrderNo() != null ? orders.getOrderNo() : generateOrderNo();
        LocalDateTime time = orders.getTime() != null ? orders.getTime() : LocalDateTime.now();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES);

        Integer firstOrderId = null;

        for (Orders item : orders.getOrderItemList()) {
            Goods goods = goodsService.selectById(item.getGoodsId());
            if (goods == null) {
                throw new CustomException("商品不存在: " + item.getGoodsId());
            }

            int affected = goodsMapper.decreaseStock(item.getGoodsId(), item.getNum());
            if (affected == 0) {
                throw new CustomException("商品库存不足: " + goods.getName());
            }

            // 检查库存预警并发送消息
            Goods updatedGoods = goodsService.selectById(item.getGoodsId());
            if (updatedGoods != null && updatedGoods.getStore() != null) {
                checkAndSendInventoryWarning(updatedGoods);
            }

            Orders orderItem = new Orders();
            orderItem.setOrderNo(orderNo);
            orderItem.setUserId(orders.getUserId());
            orderItem.setMerchantId(goods.getMerchantId());
            orderItem.setAddressId(orders.getAddressId());
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setNum(item.getNum());
            orderItem.setPrice(item.getPrice());
            orderItem.setTotal(item.getTotal());
            BigDecimal shipFee = goods.getShipFee() != null ? goods.getShipFee() : BigDecimal.ZERO;
            BigDecimal totalAmount = item.getPrice().multiply(BigDecimal.valueOf(item.getNum()));
            orderItem.setTotalAmount(totalAmount);
            orderItem.setShipFee(shipFee);
            calculateCommission(orderItem, goods.getMerchantId());
            orderItem.setTime(time);
            orderItem.setStatus("待支付");
            orderItem.setPaymentMethod(orders.getPaymentMethod());
            orderItem.setExpireTime(expireTime);
            ordersMapper.insert(orderItem);
            saveOrderItem(orderItem, goods);

            if (firstOrderId == null) {
                firstOrderId = orderItem.getId();
            }
        }

        return firstOrderId;
    }

    /**
     * 删除
     */
    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    /**
     * 用户软删除：仅标记 user_deleted=1，数据仍保留，商家和管理员可见
     */
    public void userDeleteById(Integer id, Integer currentUserId, String currentRole) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new CustomException("订单不存在");
        }
        if (!"admin".equals(currentRole) && !"ADMIN".equals(currentRole)) {
            if (!java.util.Objects.equals(order.getUserId(), currentUserId)) {
                throw new CustomException("无权操作他人订单");
            }
        }
        order.setUserDeleted(1);
        ordersMapper.updateById(order);
    }

    /**
     * 修改
     */

    // 第四步：核心业务逻辑处理
    public void updateById(Orders orders) {
        // 4.1. 查询原订单信息（获取当前状态）
        Orders dbOrder = ordersMapper.selectById(orders.getId());
        if (dbOrder == null) {
            throw new CustomException("订单不存在");
        }
        // 4.2. 处理状态转换逻辑
        String oldStatus = dbOrder.getStatus();
        String newStatus = orders.getStatus();

        // 4.3. 取消订单处理（待支付 → 已取消）
        if ("待支付".equals(oldStatus) && "已取消".equals(newStatus)) {
            // 使用订单号查询所有订单项，返还库存
            String orderNo = dbOrder.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
            for (Orders orderItem : ordersByNo) {
                Goods goods = goodsService.selectById(orderItem.getGoodsId());
                if (goods != null) {
                    goodsMapper.increaseStock(orderItem.getGoodsId(), orderItem.getNum());
                }
                orderItem.setStatus("已取消");
                ordersMapper.updateById(orderItem);
            }
        }

        // 4.4. 更新订单状态到数据库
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
    public void paySuccess(Integer orderId, Integer currentUserId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }
        if (!"待支付".equals(order.getStatus())) {
            throw new CustomException("订单状态不正确");
        }
        if (currentUserId != null && !java.util.Objects.equals(order.getUserId(), currentUserId)) {
            throw new CustomException("无权操作他人订单");
        }

        // 使用订单号查询所有订单项，更新状态
        String orderNo = order.getOrderNo();
        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
        for (Orders orderItem : ordersByNo) {
            if ("待支付".equals(orderItem.getStatus())) {
                orderItem.setStatus("待发货");
                orderItem.setPayTime(LocalDateTime.now());
                ordersMapper.updateById(orderItem);
            }
        }
    }

    /**
     * 支付订单
     */
    @Transactional
    public void pay(Orders orders, Integer currentUserId) {
        if (orders.getOrderId() != null) {
            Orders order = ordersMapper.selectById(orders.getOrderId());
            if (order == null) {
                throw new CustomException("订单不存在");
            }
            if (!"待支付".equals(order.getStatus())) {
                throw new CustomException("订单状态不正确");
            }
            if (currentUserId != null && !java.util.Objects.equals(order.getUserId(), currentUserId)) {
                throw new CustomException("无权操作他人订单");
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
            // 发送下单成功消息（事件驱动）
            try {
                String goodsName = ordersByNo.stream()
                        .map(o -> {
                            Goods g = goodsService.selectById(o.getGoodsId());
                            return g != null ? g.getName() : "商品";
                        })
                        .distinct().reduce((a, b) -> a + "、" + b).orElse("商品");
                String amount = ordersByNo.stream()
                        .map(Orders::getTotalPrice).filter(p -> p != null)
                        .reduce(BigDecimal.ZERO, BigDecimal::add).toString();
                Integer merchantId = ordersByNo.get(0).getMerchantId();
                messageEventPublisher.publish(MessageEventType.ORDER_PAID, java.util.Map.of(
                        "userId", order.getUserId(),
                        "merchantId", merchantId != null ? merchantId : 0,
                        "orderNo", orderNo,
                        "goodsName", goodsName,
                        "amount", amount));
            } catch (Exception e) {
                log.warn("发送下单消息失败: {}", e.getMessage());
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
            // 发送下单成功消息（事件驱动）
            try {
                if (!ordersByNo.isEmpty()) {
                    String goodsName = ordersByNo.stream()
                            .map(o -> {
                                Goods g = goodsService.selectById(o.getGoodsId());
                                return g != null ? g.getName() : "商品";
                            })
                            .distinct().reduce((a, b) -> a + "、" + b).orElse("商品");
                    String amount = ordersByNo.stream()
                            .map(Orders::getTotalPrice).filter(p -> p != null)
                            .reduce(BigDecimal.ZERO, BigDecimal::add).toString();
                    Integer merchantId = ordersByNo.get(0).getMerchantId();
                    messageEventPublisher.publish(MessageEventType.ORDER_PAID, java.util.Map.of(
                            "userId", ordersByNo.get(0).getUserId(),
                            "merchantId", merchantId != null ? merchantId : 0,
                            "orderNo", orderNo,
                            "goodsName", goodsName,
                            "amount", amount));
                }
            } catch (Exception e) {
                log.warn("发送下单消息失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 取消订单并恢复库存
     */
    @Transactional
    public void cancelOrder(Integer orderId, Integer currentUserId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }
        if (!"待支付".equals(order.getStatus())) {
            throw new CustomException("只能取消待支付的订单");
        }
        if (currentUserId != null && !java.util.Objects.equals(order.getUserId(), currentUserId)) {
            throw new CustomException("无权操作他人订单");
        }

        String orderNo = order.getOrderNo();

        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
        for (Orders orderItem : ordersByNo) {
            if ("待支付".equals(orderItem.getStatus())) {
                Goods goods = goodsService.selectById(orderItem.getGoodsId());
                if (goods != null) {
                    goodsMapper.increaseStock(orderItem.getGoodsId(), orderItem.getNum());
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
            // 使用订单号查询所有订单项，返还库存
            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
            for (Orders orderItem : ordersByNo) {
                if ("待支付".equals(orderItem.getStatus())) {
                    Goods goods = goodsService.selectById(orderItem.getGoodsId());
                    if (goods != null) {
                        goodsMapper.increaseStock(orderItem.getGoodsId(), orderItem.getNum());
                    }
                    orderItem.setStatus("已取消");
                    ordersMapper.updateById(orderItem);
                }
            }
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

        // 待发货状态下申请退款直接成功，无需审核
        if ("待发货".equals(status)) {
            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            for (Orders orderItem : ordersByNo) {
                if ("待发货".equals(orderItem.getStatus())) {
                    Goods goods = goodsService.selectById(orderItem.getGoodsId());
                    if (goods != null) {
                        goodsMapper.increaseStock(orderItem.getGoodsId(), orderItem.getNum());
                        goodsService.decreaseSold(orderItem.getGoodsId(), orderItem.getNum());
                    }

                    orderItem.setStatus("已退款");
                    orderItem.setRefundStatus("已同意");
                    orderItem.setRefundType(orderItem.getPaymentMethod());
                    ordersMapper.updateById(orderItem);
                }
            }

            // 发送退款消息通知（自动退款）
            Orders firstOrder = ordersByNo.get(0);
            Goods firstGoods = goodsService.selectById(firstOrder.getGoodsId());
            String goodsName = firstGoods != null ? firstGoods.getName() : "商品";
            String amount = String.valueOf(firstOrder.getTotalAmount());

            // 发送给用户：退款成功
            messageService.sendRefundSuccessToUser(order.getUserId(), orderNo, goodsName, amount);

            // 发送给商家：退款自动处理通知
            messageService.sendRefundApplyToMerchant(firstOrder.getMerchantId(), orderNo, goodsName,
                    order.getRefundReason(), true);
        } else {
            // 已发货或已完成状态下需要审核
            order.setRefundStatus("待审核");
            ordersMapper.updateById(order);

            // 发送退款申请消息给商家（需审核）
            Goods refundGoods = goodsService.selectById(order.getGoodsId());
            String refundGoodsName = refundGoods != null ? refundGoods.getName() : "商品";
            messageService.sendRefundApplyToMerchant(order.getMerchantId(), order.getOrderNo(), refundGoodsName,
                    order.getRefundReason(), false);
        }
    }

    /**
     * 取消退款申请
     */
    @Transactional
    public void cancelRefund(Integer orderId, Integer currentUserId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待审核".equals(order.getRefundStatus())) {
            throw new CustomException("只能取消待审核的退款申请");
        }

        if (currentUserId != null && !java.util.Objects.equals(order.getUserId(), currentUserId)) {
            throw new CustomException("无权操作他人订单");
        }

        order.setRefundStatus(null);
        order.setRefundReason(null);
        order.setRefundType(null);
        order.setRefundTime(null);
        ordersMapper.updateById(order);
    }

    /**
     * 审核退款（支持管理员和商家）
     * @param orders 订单信息
     * @param operatorId 操作者ID（管理员ID或商家ID）
     * @param isAdmin 是否为管理员
     */
    @Transactional
    public void auditRefund(Orders orders, Integer operatorId, boolean isAdmin) {
        Orders order = ordersMapper.selectById(orders.getId());
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待审核".equals(order.getRefundStatus())) {
            throw new CustomException("订单不在待审核状态");
        }

        // 如果不是管理员，验证是否是自己的订单
        if (!isAdmin && operatorId != null && !java.util.Objects.equals(order.getMerchantId(), operatorId)) {
            throw new CustomException("无权操作其他商家的订单");
        }

        if ("已同意".equals(orders.getRefundStatus())) {
            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            for (Orders orderItem : ordersByNo) {
                if ("待审核".equals(orderItem.getRefundStatus())) {
                    Goods goods = goodsService.selectById(orderItem.getGoodsId());
                    if (goods != null) {
                        goodsMapper.increaseStock(orderItem.getGoodsId(), orderItem.getNum());
                        goodsService.decreaseSold(orderItem.getGoodsId(), orderItem.getNum());
                    }

                    orderItem.setStatus("已退款");
                    orderItem.setRefundStatus("已同意");
                    orderItem.setRefundType(orderItem.getPaymentMethod());
                    orderItem.setRefundTime(LocalDateTime.now());
                    ordersMapper.updateById(orderItem);
                }
            }
        } else if ("已拒绝".equals(orders.getRefundStatus())) {
            order.setRefundStatus("已拒绝");
            if (orders.getRejectReason() != null && !orders.getRejectReason().isEmpty()) {
                order.setRefundRejectReason(orders.getRejectReason());
            }
            if (orders.getRejectRemark() != null && !orders.getRejectRemark().isEmpty()) {
                order.setRefundRejectReason(order.getRefundRejectReason() != null
                        ? order.getRefundRejectReason() + " | " + orders.getRejectRemark()
                        : orders.getRejectRemark());
            }
            ordersMapper.updateById(order);
        }
    }


    /**
     * 确认收货
     */
    @Transactional
    public void confirmReceipt(Integer orderId, Integer currentUserId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"已发货".equals(order.getStatus())) {
            throw new CustomException("只能确认已发货的订单");
        }

        if (currentUserId != null && !java.util.Objects.equals(order.getUserId(), currentUserId)) {
            throw new CustomException("无权操作他人订单");
        }

        // 使用订单号查询所有订单项，更新状态
        String orderNo = order.getOrderNo();
        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
        for (Orders orderItem : ordersByNo) {
            if ("已发货".equals(orderItem.getStatus())) {
                orderItem.setStatus("已完成");
                orderItem.setCompleteTime(LocalDateTime.now());
                ordersMapper.updateById(orderItem);

                // 为每个订单项创建交易记录
                if (orderItem.getMerchantId() != null) {
                    createTransactionForOrder(orderItem);
                }
            }
        }

        try {
            messageEventPublisher.publish(MessageEventType.ORDER_COMPLETED, java.util.Map.of(
                    "merchantId", order.getMerchantId() != null ? order.getMerchantId() : 0,
                    "orderNo", orderNo));
        } catch (Exception e) {
            log.warn("发送订单完成消息失败: {}", e.getMessage());
        }
    }

    private void createTransactionForOrder(Orders order) {
        try {
            MerchantTransaction transaction = new MerchantTransaction();
            transaction.setMerchantId(order.getMerchantId());
            transaction.setType("income");

            BigDecimal incomeAmount = order.getSellerIncome();
            if (incomeAmount == null) {
                BigDecimal orderTotal = order.getTotal() != null ? order.getTotal() : BigDecimal.ZERO;
                BigDecimal platformFee = order.getPlatformFee() != null ? order.getPlatformFee() : BigDecimal.ZERO;
                incomeAmount = orderTotal.subtract(platformFee).setScale(2, RoundingMode.HALF_UP);
            }
            transaction.setAmount(incomeAmount);
            transaction.setStatus("success");

            Goods goods = goodsMapper.selectById(order.getGoodsId());
            String goodsName = goods != null ? goods.getName() : "商品";
            String goodsImg = goods != null ? goods.getImg() : null;
            transaction.setTitle("订单收入");
            transaction.setSubtitle(goodsName + " x" + (order.getNum() != null ? order.getNum() : 1));
            transaction.setGoodsImg(goodsImg);
            transaction.setOrderId(order.getId());
            transaction.setTransactionTime(new Date());
            transaction.setCreateTime(new Date());

            merchantTransactionService.create(transaction);
            log.debug("已创建交易记录: merchantId={}, amount={}", order.getMerchantId(), incomeAmount);

            try {
                messageEventPublisher.publish(MessageEventType.SETTLEMENT_COMPLETED, java.util.Map.of(
                        "merchantId", order.getMerchantId(),
                        "orderNo", order.getOrderNo(),
                        "amount", incomeAmount.toString(),
                        "goodsName", goodsName));
            } catch (Exception e) {
                log.warn("发送结算通知失败: {}", e.getMessage());
            }
        } catch (Exception e) {
            log.error("创建交易记录失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 发货
     */
    @Transactional
    public void deliver(Integer orderId, Integer currentUserId, String currentRole) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待发货".equals(order.getStatus())) {
            throw new CustomException("只能发货待发货的订单");
        }

        if ("MERCHANT".equals(currentRole) || "merchant".equals(currentRole)) {
            if (currentUserId != null && !java.util.Objects.equals(order.getMerchantId(), currentUserId)) {
                throw new CustomException("无权操作其他商家的订单");
            }
        }

        String orderNo = order.getOrderNo();
        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

        for (Orders orderItem : ordersByNo) {
            if ("待发货".equals(orderItem.getStatus())) {
                orderItem.setStatus("已发货");
                orderItem.setDeliveryTime(LocalDateTime.now());
                ordersMapper.updateById(orderItem);
                // 发送发货通知给用户（事件驱动）
                try {
                    Goods g = goodsService.selectById(orderItem.getGoodsId());
                    String goodsName = g != null ? g.getName() : "商品";
                    messageEventPublisher.publish(MessageEventType.ORDER_SHIPPED, java.util.Map.of(
                            "userId", orderItem.getUserId(),
                            "orderNo", orderNo,
                            "goodsName", goodsName));
                } catch (Exception e) {
                    log.warn("发送发货消息失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 根据订单号查询订单
     */
    public List<Orders> selectByOrderNo(String orderNo) {
        return ordersMapper.selectByOrderNo(orderNo);
    }

    /**
     * 统计各状态订单数量
     */
    public java.util.Map<String, Integer> getOrderStatistics(Integer userId) {
        return ordersMapper.countByStatus(userId);
    }

    /**
     * 统计商家各状态订单数量
     */
    public java.util.Map<String, Object> getMerchantOrderStatistics(Integer merchantId) {
        return ordersMapper.countByMerchantId(merchantId);
    }

    /**
     * 查询用户进行中的退换货订单
     */
    public List<Orders> selectRefundOrdersByUserId(Integer userId) {
        return ordersMapper.selectRefundOrdersByUserId(userId);
    }

    /**
     * 修改订单收货地址（待支付和待发货状态）
     */
    @Transactional
    public void updateAddress(Orders orders, Integer currentUserId) {
        Orders existingOrder = ordersMapper.selectById(orders.getId());

        if (existingOrder == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待支付".equals(existingOrder.getStatus()) && !"待发货".equals(existingOrder.getStatus())) {
            throw new CustomException("只能修改待支付或待发货状态的订单地址");
        }

        if (currentUserId != null && !java.util.Objects.equals(existingOrder.getUserId(), currentUserId)) {
            throw new CustomException("无权操作他人订单");
        }

        if (existingOrder.getAddressId() == null) {
            throw new CustomException("该订单没有关联的地址信息");
        }

        Address address = new Address();
        address.setId(existingOrder.getAddressId());
        address.setConsignee(orders.getConsignee());
        address.setPhone(orders.getPhone());
        address.setProvince(orders.getProvince());
        address.setCity(orders.getCity());
        address.setDistrict(orders.getDistrict());
        address.setDetail(orders.getAddressDetail());

        int result = addressMapper.updateById(address);
        if (result == 0) {
            throw new CustomException("地址更新失败");
        }
    }

    @Transactional
    public void updateAddressForMerchant(Orders orders) {
        Orders existingOrder = ordersMapper.selectById(orders.getId());

        if (existingOrder == null) {
            throw new CustomException("订单不存在");
        }

        if (!"待支付".equals(existingOrder.getStatus()) && !"待发货".equals(existingOrder.getStatus())) {
            throw new CustomException("只能修改待支付或待发货状态的订单地址");
        }

        if (existingOrder.getAddressId() == null) {
            throw new CustomException("该订单没有关联的地址信息");
        }

        Address address = new Address();
        address.setId(existingOrder.getAddressId());
        address.setConsignee(orders.getConsignee());
        address.setPhone(orders.getPhone());
        address.setProvince(orders.getProvince());
        address.setCity(orders.getCity());
        address.setDistrict(orders.getDistrict());
        address.setDetail(orders.getAddressDetail());

        int result = addressMapper.updateById(address);
        if (result == 0) {
            throw new CustomException("地址更新失败");
        }
    }

    /**
     * 修复现有订单的merchantId（从关联商品中获取）
     */
    @Transactional
    public void fixMissingMerchantIds() {
        List<Orders> allOrders = ordersMapper.selectAll(new Orders());
        int fixedCount = 0;

        for (Orders order : allOrders) {
            if (order.getMerchantId() == null && order.getGoodsId() != null) {
                Goods goods = goodsService.selectById(order.getGoodsId());
                if (goods != null && goods.getMerchantId() != null) {
                    order.setMerchantId(goods.getMerchantId());
                    ordersMapper.updateById(order);
                    fixedCount++;
                }
            }
        }

        log.info("✅ 已修复 {} 条订单的merchantId", fixedCount);
    }

    /**
     * 检查库存是否低于预警阈值，如果是则发送预警消息给商家
     */
    private void checkAndSendInventoryWarning(Goods goods) {
        if (goods.getMerchantId() == null || goods.getStore() == null || goods.getCategoryId() == null) {
            return;
        }

        // 根据分类获取预警阈值
        int threshold = getStockThresholdByCategory(goods.getCategoryName());

        // 如果当前库存低于阈值，发送预警消息
        if (goods.getStore() <= threshold) {
            try {
                messageEventPublisher.publish(MessageEventType.INVENTORY_WARNING, java.util.Map.of(
                        "merchantId", goods.getMerchantId(),
                        "goodsId", goods.getId(),
                        "goodsName", goods.getName(),
                        "currentStock", goods.getStore(),
                        "threshold", threshold));
                log.info("✅ 已发送库存预警消息: {}, 当前库存: {}, 阈值: {}", goods.getName(), goods.getStore(), threshold);
            } catch (Exception e) {
                log.warn("发送库存预警消息失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 根据分类名称获取库存预警阈值
     */
    private int getStockThresholdByCategory(String categoryName) {
        if (categoryName == null) {
            return 30;
        }
        switch (categoryName) {
            case "蔬菜":
                return 48;
            case "水果":
                return 36;
            case "肉类":
                return 30;
            case "禽蛋类":
                return 30;
            case "乳制品":
                return 24;
            case "豆制品":
                return 24;
            case "粮食":
                return 120;
            case "调料":
                return 18;
            case "叶菜类":
                return 30;
            case "菌菇类":
                return 30;
            case "菌菇":
                return 30;
            case "根茎类":
                return 42;
            case "瓜果类":
                return 36;
            case "水产品":
                return 21;
            case "水产":
                return 21;
            case "农副产品":
                return 30;
            default:
                return 30;
        }
    }
}
