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
     * 鏂板
     */
    // @Transactional 淇濊瘉浜嗚鍗曞垱寤哄拰搴撳瓨鎵ｅ噺鐨勪竴鑷存€э紝闃叉鍑虹幇搴撳瓨鎵ｄ簡璁㈠崟娌″垱寤虹殑鏁版嵁涓嶄竴鑷撮棶棰樸€?
    // 绗笁姝ワ細鏍稿績涓氬姟閫昏緫澶勭悊
    @Transactional
    public void add(Orders orders) {
        // 2.1楠岃瘉鍦板潃鏄惁瀛樺湪
        if (orders.getAddressId() == null) {
            throw new CustomException("璇烽€夋嫨鏀惰揣鍦板潃");
        }
        Address address = addressMapper.selectById(orders.getAddressId());
        if (address == null) {
            throw new CustomException("鏀惰揣鍦板潃涓嶅瓨鍦?);
        }
        if (!address.getUserId().equals(orders.getUserId())) {
            throw new CustomException("鏀惰揣鍦板潃涓嶅睘浜庡綋鍓嶇敤鎴?);
        }
        // 2.2 鐢熸垚璁㈠崟鍩虹淇℃伅
        orders.setOrderNo(IdUtil.fastSimpleUUID());
        orders.setTime(DateUtil.now());
        orders.setStatus("寰呮敮浠?);
        orders.setExpireTime(LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES));
        // 2.3 搴撳瓨妫€鏌ヤ笌鎵ｅ噺
        Goods goods = goodsService.selectById(orders.getGoodsId());
        if (goods == null) {
            throw new CustomException("鍟嗗搧涓嶅瓨鍦?);
        }
        int store = goods.getStore() - orders.getNum();
        if (store < 0) {
            throw new CustomException("鍟嗗搧搴撳瓨涓嶈冻");
        }
        // 2.4 搴撳瓨鎵ｅ噺 + 璁㈠崟鍒涘缓
        goods.setStore(store);
        goodsService.updateById(goods);// 鏇存柊搴撳瓨
        ordersMapper.insert(orders);// 鍒涘缓璁㈠崟
    }

    @Transactional
    public void addFromCart(Orders orders) {
        if (orders.getAddressId() == null) {
            throw new CustomException("璇烽€夋嫨鏀惰揣鍦板潃");
        }

        Address address = addressMapper.selectById(orders.getAddressId());
        if (address == null) {
            throw new CustomException("鏀惰揣鍦板潃涓嶅瓨鍦?);
        }
        if (!address.getUserId().equals(orders.getUserId())) {
            throw new CustomException("鏀惰揣鍦板潃涓嶅睘浜庡綋鍓嶇敤鎴?);
        }

        if (orders.getOrderItemList() == null || orders.getOrderItemList().isEmpty()) {
            throw new CustomException("璐墿杞︿腑娌℃湁鍟嗗搧");
        }

        String orderNo = orders.getOrderNo() != null ? orders.getOrderNo() : generateOrderNo();
        String time = orders.getTime() != null ? orders.getTime() : DateUtil.now();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES);

        for (Orders item : orders.getOrderItemList()) {
            Goods goods = goodsService.selectById(item.getGoodsId());
            if (goods == null) {
                throw new CustomException("鍟嗗搧涓嶅瓨鍦? " + item.getGoodsId());
            }

            int store = goods.getStore() - item.getNum();
            if (store < 0) {
                throw new CustomException("鍟嗗搧搴撳瓨涓嶈冻: " + goods.getName());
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
            orderItem.setStatus("寰呭彂璐?);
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
            throw new CustomException("璇烽€夋嫨鏀惰揣鍦板潃");
        }

        Address address = addressMapper.selectById(orders.getAddressId());
        if (address == null) {
            throw new CustomException("鏀惰揣鍦板潃涓嶅瓨鍦?);
        }
        if (!address.getUserId().equals(orders.getUserId())) {
            throw new CustomException("鏀惰揣鍦板潃涓嶅睘浜庡綋鍓嶇敤鎴?);
        }

        if (orders.getOrderItemList() == null || orders.getOrderItemList().isEmpty()) {
            throw new CustomException("娌℃湁鍟嗗搧淇℃伅");
        }

        String orderNo = orders.getOrderNo() != null ? orders.getOrderNo() : generateOrderNo();
        String time = orders.getTime() != null ? orders.getTime() : DateUtil.now();
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(PAY_EXPIRE_MINUTES);

        Integer firstOrderId = null;

        for (Orders item : orders.getOrderItemList()) {
            Goods goods = goodsService.selectById(item.getGoodsId());
            if (goods == null) {
                throw new CustomException("鍟嗗搧涓嶅瓨鍦? " + item.getGoodsId());
            }

            int store = goods.getStore() - item.getNum();
            if (store < 0) {
                throw new CustomException("鍟嗗搧搴撳瓨涓嶈冻: " + goods.getName());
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
            orderItem.setStatus("寰呮敮浠?);
            orderItem.setExpireTime(expireTime);
            ordersMapper.insert(orderItem);

            if (firstOrderId == null) {
                firstOrderId = orderItem.getId();
            }
        }

        return firstOrderId;
    }

    // 绗笁姝ワ細鏍稿績涓氬姟閫昏緫澶勭悊
    // @Transactional
    // public void add(Orders orders) {
    // // 3.1锛氬湴鍧€楠岃瘉锛堝繀椤诲瓨鍦ㄤ笖灞炰簬鐢ㄦ埛锛?    // Address address = addressMapper.selectById(orders.getAddressId());
    // if (!address.getUserId().equals(orders.getUserId())) {
    // throw new CustomException("鏀惰揣鍦板潃涓嶅睘浜庡綋鍓嶇敤鎴?);
    // }
    // // 3.2锛氬簱瀛樻墸鍑忥紙鏍稿績涓氬姟锛?    // Goods goods = goodsService.selectById(orders.getGoodsId());
    // int store = goods.getStore() - orders.getNum();
    // if (store < 0){
    // throw new CustomException("鍟嗗搧搴撳瓨涓嶈冻");
    // }
    // // 3.3锛氬悓姝ユ搷浣滐紙搴撳瓨鏇存柊 + 璁㈠崟鍒涘缓锛?    // goods.setStore(store);
    // goodsService.updateById(goods);
    // ordersMapper.insert(orders);
    // }

    /**
     * 鍒犻櫎
     */
    public void deleteById(Integer id) {
        ordersMapper.deleteById(id);
    }

    /**
     * 淇敼
     */

    // 绗洓姝ワ細鏍稿績涓氬姟閫昏緫澶勭悊
    public void updateById(Orders orders) {
        // 4.1. 鏌ヨ鍘熻鍗曚俊鎭紙鑾峰彇褰撳墠鐘舵€侊級
        Orders dbOrder = ordersMapper.selectById(orders.getId());
        // 4.2. 澶勭悊鐘舵€佽浆鎹㈤€昏緫
        String oldStatus = dbOrder.getStatus(); // 鍘熺姸鎬侊細"寰呮敮浠?
        String newStatus = orders.getStatus(); // 鏂扮姸鎬侊細"寰呭彂璐?
        // 4.3. 鏀粯鎴愬姛澶勭悊锛堝緟鏀粯 鈫?寰呭彂璐э級
        if ("寰呮敮浠?.equals(oldStatus) &&
                "寰呭彂璐?.equals(newStatus)) {
        }

        // 4.4. 鍙栨秷璁㈠崟澶勭悊锛堝緟鏀粯 鈫?宸插彇娑堬級
        if ("寰呮敮浠?.equals(oldStatus) && "宸插彇娑?.equals(newStatus)) {
            // 杩旇繕搴撳瓨
            Goods goods = goodsService.selectById(orders.getGoodsId());
            if (goods != null) {
                goods.setStore(goods.getStore() + orders.getNum());
                goodsService.updateById(goods);
            }
        }

        // 鉁?5. 鏇存柊璁㈠崟鐘舵€佸埌鏁版嵁搴?        ordersMapper.updateById(orders);
    }

    /**
     * 鏍规嵁ID鏌ヨ
     */
    public Orders selectById(Integer id) {
        return ordersMapper.selectById(id);
    }

    /**
     * 鏌ヨ鎵€鏈?     */
    public List<Orders> selectAll(Orders orders) {
        return ordersMapper.selectAll(orders);
    }

    /**
     * 鍒嗛〉鏌ヨ
     */
    public PageInfo<Orders> selectPage(Orders orders, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Orders> list = ordersMapper.selectAll(orders);
        return PageInfo.of(list);
    }

    /**
     * 鏀粯鎴愬姛
     */
    @Transactional
    public void paySuccess(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }
        if (!"寰呮敮浠?.equals(order.getStatus())) {
            throw new CustomException("璁㈠崟鐘舵€佷笉姝ｇ‘");
        }

        order.setStatus("寰呭彂璐?);
        order.setPayTime(LocalDateTime.now());
        ordersMapper.updateById(order);
    }

    /**
     * 鏀粯璁㈠崟
     */
    @Transactional
    public void pay(Orders orders) {
        if (orders.getOrderId() != null) {
            Orders order = ordersMapper.selectById(orders.getOrderId());
            if (order == null) {
                throw new CustomException("璁㈠崟涓嶅瓨鍦?);
            }
            if (!"寰呮敮浠?.equals(order.getStatus())) {
                throw new CustomException("璁㈠崟鐘舵€佷笉姝ｇ‘");
            }

            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            for (Orders orderItem : ordersByNo) {
                if ("寰呮敮浠?.equals(orderItem.getStatus())) {
                    orderItem.setStatus("寰呭彂璐?);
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
                throw new CustomException("璁㈠崟涓嶅瓨鍦?);
            }

            for (Orders orderItem : ordersByNo) {
                if ("寰呮敮浠?.equals(orderItem.getStatus())) {
                    orderItem.setStatus("寰呭彂璐?);
                    orderItem.setPaymentMethod(orders.getPaymentMethod());
                    orderItem.setPayTime(LocalDateTime.now());
                    ordersMapper.updateById(orderItem);

                    goodsService.updateSold(orderItem.getGoodsId(), orderItem.getNum());
                }
            }
        }
    }

    /**
     * 鍙栨秷璁㈠崟骞舵仮澶嶅簱瀛?     */
    @Transactional
    public void cancelOrder(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }
        if (!"寰呮敮浠?.equals(order.getStatus())) {
            throw new CustomException("鍙兘鍙栨秷寰呮敮浠樼殑璁㈠崟");
        }

        String orderNo = order.getOrderNo();

        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);
        for (Orders orderItem : ordersByNo) {
            if ("寰呮敮浠?.equals(orderItem.getStatus())) {
                Goods goods = goodsService.selectById(orderItem.getGoodsId());
                if (goods != null) {
                    goods.setStore(goods.getStore() + orderItem.getNum());
                    goodsService.updateById(goods);
                }
                orderItem.setStatus("宸插彇娑?);
                ordersMapper.updateById(orderItem);
            }
        }
    }

    /**
     * 澶勭悊瓒呮椂璁㈠崟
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
            order.setStatus("宸插彇娑?);
            ordersMapper.updateById(order);
        }
    }

    /**
     * 鐢宠閫€娆?     */
    @Transactional
    public void applyRefund(Orders orders) {
        Orders order = ordersMapper.selectById(orders.getId());
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }

        String status = order.getStatus();
        if (!"寰呭彂璐?.equals(status) && !"宸插彂璐?.equals(status) && !"宸插畬鎴?.equals(status)) {
            throw new CustomException("褰撳墠璁㈠崟鐘舵€佷笉鏀寔閫€娆?);
        }

        if ("宸插彂璐?.equals(status) || "宸插畬鎴?.equals(status)) {
            if (orders.getRefundReason() == null || orders.getRefundReason().trim().isEmpty()) {
                throw new CustomException("璇峰～鍐欓€€娆惧師鍥?);
            }
        }

        order.setRefundReason(orders.getRefundReason());
        order.setRefundType(order.getPaymentMethod());
        order.setRefundTime(LocalDateTime.now());
        order.setRefundStatus("寰呭鏍?);
        ordersMapper.updateById(order);
    }

    /**
     * 鍙栨秷閫€娆剧敵璇?     */
    @Transactional
    public void cancelRefund(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }

        if (!"寰呭鏍?.equals(order.getRefundStatus())) {
            throw new CustomException("鍙兘鍙栨秷寰呭鏍哥殑閫€娆剧敵璇?);
        }

        order.setRefundStatus(null);
        order.setRefundReason(null);
        order.setRefundType(null);
        order.setRefundTime(null);
        ordersMapper.updateById(order);
    }

    /**
     * 绠＄悊鍛樺鏍搁€€娆?     */
    @Transactional
    public void auditRefund(Orders orders) {
        Orders order = ordersMapper.selectById(orders.getId());
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }

        if (!"寰呭鏍?.equals(order.getRefundStatus())) {
            throw new CustomException("璁㈠崟涓嶅湪寰呭鏍哥姸鎬?);
        }

        if ("宸插悓鎰?.equals(orders.getRefundStatus())) {
            String orderNo = order.getOrderNo();
            List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

            for (Orders orderItem : ordersByNo) {
                if ("寰呭鏍?.equals(orderItem.getRefundStatus())) {
                    Goods goods = goodsService.selectById(orderItem.getGoodsId());
                    if (goods != null) {
                        goods.setStore(goods.getStore() + orderItem.getNum());
                        goodsService.updateById(goods);
                    }

                    goodsService.updateSold(orderItem.getGoodsId(), -orderItem.getNum());

                    orderItem.setStatus("宸查€€娆?);
                    orderItem.setRefundStatus("宸插悓鎰?);
                    orderItem.setRefundType(orderItem.getPaymentMethod());
                    ordersMapper.updateById(orderItem);
                }
            }
        } else if ("宸叉嫆缁?.equals(orders.getRefundStatus())) {
            order.setRefundStatus("宸叉嫆缁?);
            order.setRefundRejectReason(orders.getRefundRejectReason());
            ordersMapper.updateById(order);
        }
    }

    /**
     * 纭鏀惰揣
     */
    @Transactional
    public void confirmReceipt(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }

        if (!"宸插彂璐?.equals(order.getStatus())) {
            throw new CustomException("鍙兘纭宸插彂璐х殑璁㈠崟");
        }

        order.setStatus("宸插畬鎴?);
        order.setCompleteTime(LocalDateTime.now());
        ordersMapper.updateById(order);
    }

    /**
     * 鍙戣揣
     */
    @Transactional
    public void deliver(Integer orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new CustomException("璁㈠崟涓嶅瓨鍦?);
        }

        if (!"寰呭彂璐?.equals(order.getStatus())) {
            throw new CustomException("鍙兘鍙戣揣寰呭彂璐х殑璁㈠崟");
        }

        String orderNo = order.getOrderNo();
        List<Orders> ordersByNo = ordersMapper.selectByOrderNo(orderNo);

        for (Orders orderItem : ordersByNo) {
            if ("寰呭彂璐?.equals(orderItem.getStatus())) {
                orderItem.setStatus("宸插彂璐?);
                orderItem.setDeliveryTime(LocalDateTime.now());
                ordersMapper.updateById(orderItem);
            }
        }
    }

    /**
     * 鏌ヨ寰呭鏍搁€€娆捐鍗?     */
    public List<Orders> selectRefundOrders() {
        return ordersMapper.selectRefundOrders();
    }
}
