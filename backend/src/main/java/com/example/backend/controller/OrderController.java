package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.request.CreateOrderRequest;
import com.example.backend.dto.response.CreateOrderResponse;
import com.example.backend.dto.response.OrderListResponse;
import com.example.backend.dto.response.OrderDetailResponse;
import com.example.backend.entity.*;
import com.example.backend.mapper.*;
import com.example.backend.utils.JwtUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrdersMapper ordersMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final GoodsMapper goodsMapper;
    private final UsersMapper usersMapper;
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    private Long getUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("未登录");
        }
        String token = authHeader.substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            throw new RuntimeException("Token无效");
        }
        return userId;
    }

    /**
     * 生成订单号
     * 格式：ORD + yyyyMMddHHmmss + 4位随机数
     */
    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) (Math.random() * 9000) + 1000;
        return "ORD" + time + random;
    }

    /**
     * 获取预下单信息（从购物车选中的商品生成预览）
     * GET /api/order/preview
     */
    @GetMapping("/preview")
    public Map<String, Object> preview(@RequestHeader("Authorization") String authHeader) {
        Long userId = getUserId(authHeader);

        // 1. 查询购物车中选中的商品
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getSelected, 1);
        List<Cart> carts = cartMapper.selectList(wrapper);

        if (carts.isEmpty()) {
            return Map.of("code", 400, "message", "请至少选择一件商品");
        }

        // 2. 组装预览数据
        List<CreateOrderResponse.OrderItemPreview> items = carts.stream().map(cart -> {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            CreateOrderResponse.OrderItemPreview item = new CreateOrderResponse.OrderItemPreview();
            item.setGoodsId(cart.getGoodsId());
            item.setQuantity(cart.getQuantity());
            if (goods != null && goods.getStatus() == 1) {
                item.setGoodsName(goods.getName());
                item.setPrice(goods.getPrice());
                item.setMainImage(goods.getMainImage());
                item.setTotalPrice(goods.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            } else {
                item.setGoodsName("商品已下架");
                item.setPrice(BigDecimal.ZERO);
                item.setMainImage(null);
                item.setTotalPrice(BigDecimal.ZERO);
            }
            return item;
        }).collect(Collectors.toList());

        // 3. 计算总价
        BigDecimal total = items.stream()
                .map(CreateOrderResponse.OrderItemPreview::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 4. 查询当前用户积分
        Users user = usersMapper.selectById(userId);
        int currentPoints = user != null ? user.getPoints() : 0;

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", Map.of(
                "items", items,
                "totalAmount", total,
                "currentPoints", currentPoints,
                "maxPointsDeductible", Math.min(currentPoints, total.intValue())
        ));
        return result;
    }

    /**
     * 创建订单
     * POST /api/order/create
     */
    @PostMapping("/create")
    public Map<String, Object> create(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody CreateOrderRequest request) {
        Long userId = getUserId(authHeader);

        // 1. 查询购物车中选中的商品
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getSelected, 1);
        List<Cart> carts = cartMapper.selectList(wrapper);

        if (carts.isEmpty()) {
            return Map.of("code", 400, "message", "请至少选择一件商品");
        }

        // 2. 组装订单明细并计算总价
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Cart cart : carts) {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods == null || goods.getStatus() != 1) {
                return Map.of("code", 400, "message", "商品已下架: " + (goods != null ? goods.getName() : "未知商品"));
            }

            OrderItem item = new OrderItem();
            item.setGoodsId(goods.getId());
            item.setGoodsName(goods.getName());
            item.setMainImage(goods.getMainImage());
            item.setPrice(goods.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setTotalPrice(goods.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            orderItems.add(item);
            totalAmount = totalAmount.add(item.getTotalPrice());
        }

        // 3. 积分处理
        Users user = usersMapper.selectById(userId);
        int currentPoints = user != null ? user.getPoints() : 0;
        int usePoints = Math.min(request.getUsePoints(), Math.min(currentPoints, totalAmount.intValue()));

        // 积分抵扣金额（假设 100 积分 = 1 元，实际可以调整）
        BigDecimal pointsDeductAmount = new BigDecimal(usePoints / 100);
        BigDecimal actualAmount = totalAmount.subtract(pointsDeductAmount);
        if (actualAmount.compareTo(BigDecimal.ZERO) < 0) {
            actualAmount = BigDecimal.ZERO;
        }

        // 4. 创建订单
        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setActualAmount(actualAmount);
        order.setPointsDeducted(usePoints);
        order.setPointsEarned(0);  // 后续支付后计算
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());
        order.setStatus(1);  // 待付款
        ordersMapper.insert(order);

        // 5. 保存订单明细
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 6. 清空购物车（选中的商品）
        cartMapper.delete(wrapper);

        // 7. 扣减积分
        if (usePoints > 0) {
            user.setPoints(currentPoints - usePoints);
            usersMapper.updateById(user);
        }

        // 8. 组装响应
        List<CreateOrderResponse.OrderItemPreview> itemPreviews = orderItems.stream().map(item -> {
            CreateOrderResponse.OrderItemPreview preview = new CreateOrderResponse.OrderItemPreview();
            preview.setGoodsId(item.getGoodsId());
            preview.setGoodsName(item.getGoodsName());
            preview.setPrice(item.getPrice());
            preview.setQuantity(item.getQuantity());
            preview.setTotalPrice(item.getTotalPrice());
            return preview;
        }).collect(Collectors.toList());

        CreateOrderResponse response = new CreateOrderResponse();
        response.setOrderId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setTotalAmount(order.getTotalAmount());
        response.setActualAmount(order.getActualAmount());
        response.setPointsDeducted(order.getPointsDeducted());
        response.setPointsEarned(order.getPointsEarned());
        response.setStatus(order.getStatus());
        response.setItems(itemPreviews);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "订单创建成功");
        result.put("data", response);
        return result;
    }
    /**
     * 获取当前用户的订单列表
     * GET /api/order/list
     * @param status 状态筛选（可选），1待付款 2待发货 3待收货 4已完成 5已取消
     * @param page 页码，默认1
     * @param size 每页大小，默认10
     * @return 分页订单列表
     */
    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        Long userId = getUserId(authHeader);

        // 1. 构建查询条件
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, userId);
        if (status != null && status > 0) {
            wrapper.eq(Orders::getStatus, status);
        }
        wrapper.orderByDesc(Orders::getCreateTime);  // 最新订单在前

        // 2. 分页查询
        Page<Orders> pageParam = new Page<>(page, size);
        IPage<Orders> orderPage = ordersMapper.selectPage(pageParam, wrapper);

        // 3. 组装响应数据
        List<OrderListResponse> list = orderPage.getRecords().stream().map(order -> {
            OrderListResponse resp = new OrderListResponse();
            resp.setId(order.getId());
            resp.setOrderNo(order.getOrderNo());
            resp.setTotalAmount(order.getTotalAmount());
            resp.setActualAmount(order.getActualAmount());
            resp.setStatus(order.getStatus());
            resp.setStatusText(getStatusText(order.getStatus()));
            resp.setCreateTime(order.getCreateTime());

            // 查询该订单的明细
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> items = orderItemMapper.selectList(itemWrapper);

            List<OrderListResponse.OrderItemBrief> itemBriefs = items.stream().map(item -> {
                OrderListResponse.OrderItemBrief brief = new OrderListResponse.OrderItemBrief();
                brief.setGoodsId(item.getGoodsId());
                brief.setGoodsName(item.getGoodsName());
                brief.setMainImage(item.getMainImage());
                brief.setPrice(item.getPrice());
                brief.setQuantity(item.getQuantity());
                return brief;
            }).collect(Collectors.toList());
            resp.setItems(itemBriefs);

            return resp;
        }).collect(Collectors.toList());

        // 4. 返回分页结果
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", orderPage.getTotal());
        data.put("pages", orderPage.getPages());
        data.put("current", orderPage.getCurrent());

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    /**
     * 获取订单状态文字描述
     */
    private String getStatusText(Integer status) {
        switch (status) {
            case 1: return "待付款";
            case 2: return "待发货";
            case 3: return "待收货";
            case 4: return "已完成";
            case 5: return "已取消";
            case 6: return "退款中";
            default: return "未知状态";
        }
    }
    /**
     * 获取订单详情
     * GET /api/order/detail/{orderId}
     */
    @GetMapping("/detail/{orderId}")
    public Map<String, Object> detail(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long orderId) {

        Long userId = getUserId(authHeader);

        // 1. 查询订单
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            return Map.of("code", 404, "message", "订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            return Map.of("code", 403, "message", "无权查看此订单");
        }

        // 2. 查询订单明细
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);

        // 3. 组装响应
        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(order.getId());
        response.setOrderNo(order.getOrderNo());
        response.setTotalAmount(order.getTotalAmount());
        response.setActualAmount(order.getActualAmount());
        response.setPointsDeducted(order.getPointsDeducted());
        response.setStatus(order.getStatus());
        response.setStatusText(getStatusText(order.getStatus()));
        response.setReceiverName(order.getReceiverName());
        response.setReceiverPhone(order.getReceiverPhone());
        response.setReceiverAddress(order.getReceiverAddress());
        response.setCreateTime(order.getCreateTime());
        response.setPayTime(order.getPayTime());
        response.setShipTime(order.getShipTime());
        response.setFinishTime(order.getFinishTime());

        List<OrderDetailResponse.OrderItemDetail> itemDetails = items.stream().map(item -> {
            OrderDetailResponse.OrderItemDetail d = new OrderDetailResponse.OrderItemDetail();
            d.setGoodsId(item.getGoodsId());
            d.setGoodsName(item.getGoodsName());
            d.setMainImage(item.getMainImage());
            d.setPrice(item.getPrice());
            d.setQuantity(item.getQuantity());
            d.setTotalPrice(item.getTotalPrice());
            return d;
        }).collect(Collectors.toList());
        response.setItems(itemDetails);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", response);
        return result;
    }
}