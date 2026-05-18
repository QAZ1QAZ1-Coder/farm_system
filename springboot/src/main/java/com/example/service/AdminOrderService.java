package com.example.service;

import com.example.entity.*;
import com.example.exception.CustomException;
import com.example.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class AdminOrderService {

    @Resource
    private AdminOrderMapper adminOrderMapper;
    @Resource
    private OrdersMapper ordersMapper;
    @Resource
    private AdminOrderNoteMapper adminOrderNoteMapper;
    @Resource
    private OperateLogMapper operateLogMapper;
    @Resource
    private OrderItemMapper orderItemMapper;
    @Resource
    private GoodsService goodsService;
    @Resource
    private AddressMapper addressMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private MerchantMapper merchantMapper;
    @Resource
    private GoodsMapper goodsMapper;

    public PageInfo<AdminOrderListVO> selectOrderList(String status, String shopName, String startTime,
            String endTime, String orderNo, String buyerName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Map<String, Object> params = new HashMap<>();
        params.put("status", status);
        params.put("shopName", shopName);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        params.put("orderNo", orderNo);
        params.put("buyerName", buyerName);

        List<AdminOrderListVO> list = adminOrderMapper.selectOrderList(params);
        return new PageInfo<>(list);
    }

    public AdminOrderDetailVO selectOrderDetail(Integer id) {
        Orders order = adminOrderMapper.selectOrderDetailById(id);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        AdminOrderDetailVO vo = new AdminOrderDetailVO();
        vo.setOrder(order);

        List<OrderItem> orderItems = orderItemMapper.selectByOrderId(id);
        if (orderItems == null || orderItems.isEmpty()) {
            orderItems = new ArrayList<>();
            OrderItem item = new OrderItem();
            item.setGoodsId(order.getGoodsId());
            item.setGoodsName(order.getGoodsName());
            item.setGoodsImg(order.getGoodsImg());
            item.setPrice(order.getPrice());
            item.setNum(order.getNum());
            item.setTotal(order.getTotalAmount() != null ? order.getTotalAmount()
                    : (order.getTotal() != null ? order.getTotal() : null));
            orderItems.add(item);
        }
        vo.setOrderItems(orderItems);

        if (order.getAddressId() != null) {
            Address address = addressMapper.selectById(order.getAddressId());
            vo.setAddress(address);
        }

        if (order.getUserId() != null) {
            User buyer = userMapper.selectById(order.getUserId());
            vo.setBuyer(buyer);
        }

        if (order.getMerchantId() != null) {
            Merchant merchant = merchantMapper.findById(order.getMerchantId());
            vo.setMerchant(merchant);
        }

        List<AdminOrderNote> notes = adminOrderNoteMapper.selectByOrderId(id);
        vo.setNotes(notes);

        List<AdminOrderDetailVO.StatusTimeline> timeline = buildStatusTimeline(order);
        vo.setStatusTimeline(timeline);

        return vo;
    }

    private List<AdminOrderDetailVO.StatusTimeline> buildStatusTimeline(Orders order) {
        List<AdminOrderDetailVO.StatusTimeline> timeline = new ArrayList<>();

        if (order.getTime() != null) {
            AdminOrderDetailVO.StatusTimeline t = new AdminOrderDetailVO.StatusTimeline();
            t.setStatus("CREATED");
            t.setStatusName("下单");
            t.setDescription("订单创建成功");
            t.setTime(order.getTime());
            timeline.add(t);
        }

        if (order.getPayTime() != null) {
            AdminOrderDetailVO.StatusTimeline t = new AdminOrderDetailVO.StatusTimeline();
            t.setStatus("PAID");
            t.setStatusName("付款");
            t.setTime(order.getPayTime());
            t.setDescription("订单支付成功");
            timeline.add(t);
        }

        if (order.getDeliveryTime() != null) {
            AdminOrderDetailVO.StatusTimeline t = new AdminOrderDetailVO.StatusTimeline();
            t.setStatus("DELIVERED");
            t.setStatusName("发货");
            t.setTime(order.getDeliveryTime());
            t.setDescription("商家已发货");
            timeline.add(t);
        }

        if (order.getCompleteTime() != null) {
            AdminOrderDetailVO.StatusTimeline t = new AdminOrderDetailVO.StatusTimeline();
            t.setStatus("COMPLETED");
            t.setStatusName("完成");
            t.setTime(order.getCompleteTime());
            t.setDescription("订单已完成");
            timeline.add(t);
        }

        return timeline;
    }

    @Transactional
    public void refundOrder(Integer orderId, Integer adminId, String adminName) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        String status = order.getStatus();
        if (!"待发货".equals(status) && !"已发货".equals(status) && !"已完成".equals(status)) {
            throw new CustomException("当前订单状态不允许退款");
        }

        rollbackStock(order);

        Map<String, Object> params = new HashMap<>();
        params.put("id", orderId);
        params.put("status", "已退款");
        params.put("refundTime", LocalDateTime.now());
        adminOrderMapper.updateOrderStatus(params);

        OperateLog log = new OperateLog();
        log.setAdminId(adminId);
        log.setAdminName(adminName);
        log.setOrderId(orderId);
        log.setOrderNo(order.getOrderNo());
        log.setActionType("REFUND");
        log.setDescription("管理员强制退款，原状态：" + status);
        operateLogMapper.insert(log);
    }

    @Transactional
    public void cancelOrder(Integer orderId, Integer adminId, String adminName) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("订单不存在");
        }

        String status = order.getStatus();
        if ("已完成".equals(status) || "已取消".equals(status)) {
            throw new CustomException("当前订单状态不允许取消");
        }

        rollbackStock(order);

        Map<String, Object> params = new HashMap<>();
        params.put("id", orderId);
        params.put("status", "已取消");
        adminOrderMapper.updateOrderStatus(params);

        adminOrderMapper.updateOrderCancelType(orderId, "ADMIN");

        OperateLog log = new OperateLog();
        log.setAdminId(adminId);
        log.setAdminName(adminName);
        log.setOrderId(orderId);
        log.setOrderNo(order.getOrderNo());
        log.setActionType("CANCEL");
        log.setDescription("管理员强制取消订单，原状态：" + status);
        operateLogMapper.insert(log);
    }

    private void rollbackStock(Orders order) {
        List<OrderItem> items = orderItemMapper.selectByOrderId(order.getId());

        if (items != null && !items.isEmpty()) {
            for (OrderItem item : items) {
                goodsMapper.increaseStock(item.getGoodsId(), item.getNum());
            }
        } else if (order.getGoodsId() != null && order.getNum() != null) {
            goodsMapper.increaseStock(order.getGoodsId(), order.getNum());
        }
    }

    public void addNote(Integer orderId, Integer adminId, String content) {
        AdminOrderNote note = new AdminOrderNote();
        note.setOrderId(orderId);
        note.setAdminId(adminId);
        note.setContent(content);
        note.setCreateTime(LocalDateTime.now());
        adminOrderNoteMapper.insert(note);
    }

    public List<AdminOrderNote> getNotes(Integer orderId) {
        return adminOrderNoteMapper.selectByOrderId(orderId);
    }

    public void deleteNote(Integer noteId) {
        AdminOrderNote note = adminOrderNoteMapper.selectById(noteId);
        if (note == null) {
            throw new CustomException("备注不存在");
        }
        adminOrderNoteMapper.deleteById(noteId);
    }
}
