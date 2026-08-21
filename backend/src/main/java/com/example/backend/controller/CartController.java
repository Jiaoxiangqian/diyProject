package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.dto.request.AddCartRequest;
import com.example.backend.dto.request.UpdateCartRequest;
import com.example.backend.dto.response.CartListResponse;
import com.example.backend.entity.Cart;
import com.example.backend.entity.Goods;
import com.example.backend.mapper.CartMapper;
import com.example.backend.mapper.GoodsMapper;
import com.example.backend.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 购物车控制器
 * 所有接口需要携带 Token（通过 Header 传递）
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartMapper cartMapper;
    private final GoodsMapper goodsMapper;
    private final JwtUtil jwtUtil;

    /**
     * 从请求头中提取用户ID
     */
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
     * 获取购物车列表
     * GET /api/cart/list
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestHeader("Authorization") String authHeader) {
        Long userId = getUserId(authHeader);

        // 1. 查询购物车记录
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getUpdateTime);
        List<Cart> carts = cartMapper.selectList(wrapper);

        // 2. 查询关联的商品信息，组装响应
        List<CartListResponse> data = carts.stream().map(cart -> {
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            CartListResponse r = new CartListResponse();
            r.setId(cart.getId());
            r.setGoodsId(cart.getGoodsId());
            r.setQuantity(cart.getQuantity());
            r.setSelected(cart.getSelected());

            if (goods != null && goods.getStatus() == 1) {
                r.setGoodsName(goods.getName());
                r.setPrice(goods.getPrice());
                r.setMainImage(goods.getMainImage());
                r.setTotalPrice(goods.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            } else {
                // 商品已下架或不存在
                r.setGoodsName("商品已下架");
                r.setPrice(BigDecimal.ZERO);
                r.setMainImage(null);
                r.setTotalPrice(BigDecimal.ZERO);
            }
            return r;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    /**
     * 添加商品到购物车
     * POST /api/cart/add
     */
    @PostMapping("/add")
    public Map<String, Object> add(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody AddCartRequest request) {
        Long userId = getUserId(authHeader);

        // 1. 检查商品是否存在
        Goods goods = goodsMapper.selectById(request.getGoodsId());
        if (goods == null || goods.getStatus() != 1) {
            return Map.of("code", 400, "message", "商品不存在或已下架");
        }

        // 2. 查询是否已存在该商品
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getGoodsId, request.getGoodsId());
        Cart exist = cartMapper.selectOne(wrapper);

        if (exist != null) {
            // 已存在，增加数量
            exist.setQuantity(exist.getQuantity() + request.getQuantity());
            cartMapper.updateById(exist);
        } else {
            // 不存在，新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setGoodsId(request.getGoodsId());
            cart.setQuantity(request.getQuantity());
            cart.setSelected(1);  // 默认勾选
            cartMapper.insert(cart);
        }

        return Map.of("code", 200, "message", "添加成功");
    }

    /**
     * 更新数量
     * PUT /api/cart/update
     */
    @PutMapping("/update")
    public Map<String, Object> update(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody UpdateCartRequest request) {
        Long userId = getUserId(authHeader);

        // 1. 检查购物车项是否存在
        Cart cart = cartMapper.selectById(request.getCartId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            return Map.of("code", 400, "message", "购物车项不存在");
        }

        // 2. 更新数量
        cart.setQuantity(request.getQuantity());
        cartMapper.updateById(cart);

        return Map.of("code", 200, "message", "更新成功");
    }

    /**
     * 删除购物车项
     * DELETE /api/cart/remove/{cartId}
     */
    @DeleteMapping("/remove/{cartId}")
    public Map<String, Object> remove(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long cartId) {
        Long userId = getUserId(authHeader);

        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            return Map.of("code", 400, "message", "购物车项不存在");
        }

        cartMapper.deleteById(cartId);
        return Map.of("code", 200, "message", "删除成功");
    }

    /**
     * 勾选/取消勾选
     * PUT /api/cart/select
     */
    @PutMapping("/select")
    public Map<String, Object> select(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam Long cartId,
            @RequestParam Integer selected) {
        Long userId = getUserId(authHeader);

        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            return Map.of("code", 400, "message", "购物车项不存在");
        }

        cart.setSelected(selected);
        cartMapper.updateById(cart);
        return Map.of("code", 200, "message", "更新成功");
    }

    /**
     * 清空购物车（结算后调用）
     * DELETE /api/cart/clear
     */
    @DeleteMapping("/clear")
    public Map<String, Object> clear(@RequestHeader("Authorization") String authHeader) {
        Long userId = getUserId(authHeader);

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(wrapper);

        return Map.of("code", 200, "message", "已清空");
    }
    /**
     * 获取购物车商品总数量（所有商品数量之和，不区分勾选）
     * GET /api/cart/count
     */
    @GetMapping("/count")
    public Map<String, Object> count(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // 未登录返回 0
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Map.of("code", 200, "message", "success", "data", 0);
        }

        String token = authHeader.substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return Map.of("code", 200, "message", "success", "data", 0);
        }

        // 查询该用户所有购物车记录，累加数量
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId);
        List<Cart> carts = cartMapper.selectList(wrapper);

        int total = carts.stream().mapToInt(Cart::getQuantity).sum();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", total);
        return result;
    }
}