package com.example.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserInfoResponse;
import com.example.backend.entity.Orders;
import com.example.backend.entity.Users;
import com.example.backend.mapper.OrdersMapper;
import com.example.backend.mapper.UsersMapper;
import com.example.backend.service.UsersService;
import com.example.backend.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UsersServiceImpl implements UsersService {

    private final UsersMapper usersMapper;
    private final JwtUtil jwtUtil;
    private final OrdersMapper ordersMapper;
    /**
     * BCrypt 密码编码器，用于加密和验证密码
     * 比 MD5 更安全，每次加密结果不同
     */
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public String login(LoginRequest request) {
        // 1. 根据用户名（手机号）查询用户
        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Users::getUsername, request.getUsername());
        Users user = usersMapper.selectOne(wrapper);

        // 2. 校验用户是否存在
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 3. 校验密码（BCrypt 匹配）
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }



        // 4. 生成并返回 JWT Token
        return jwtUtil.generateToken(user.getId());
    }

    @Override
    public void register(RegisterRequest request) {
        // 1. 检查手机号是否已注册
        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Users::getUsername, request.getPhone());
        if (usersMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("手机号已注册，请直接登录");
        }

        // 2. 构建新用户对象
        Users user = new Users();
        user.setUsername(request.getPhone());    // 登录名 = 手机号
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword())); // 加密存储

        // 3. 昵称处理：用户填了就用，没填自动生成
        if (request.getNickname() != null && !request.getNickname().isEmpty()) {
            user.setNickname(request.getNickname());
        } else {
            // 取手机号后4位作为默认昵称，避免重复
            String suffix = request.getPhone().substring(request.getPhone().length() - 4);
            user.setNickname("用户" + suffix);
        }

        // 4. 随机生成一个头像（使用 picsum.photos 占位图）
        user.setAvatar("https://picsum.photos/seed/" + request.getPhone() + "/200/200");

        // 5. 新用户赠送100积分（鼓励注册）
        user.setPoints(100);

        // 6. 默认状态为正常
        user.setStatus(1);

        // 7. 插入数据库
        usersMapper.insert(user);
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        // 1. 查询用户
        Users user = usersMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 组装响应数据
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setPoints(user.getPoints());

        // 3. 查询订单统计（按状态分组）
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, userId);
        List<Orders> orders = ordersMapper.selectList(wrapper);

        int pendingPay = 0;      // 待付款
        int pendingShip = 0;     // 待发货
        int pendingReceive = 0;  // 待收货
        int pendingReview = 0;   // 待评价（已完成但未评价，后续扩展）

        for (Orders order : orders) {
            if (order.getStatus() == 1) pendingPay++;
            else if (order.getStatus() == 2) pendingShip++;
            else if (order.getStatus() == 3) pendingReceive++;
            else if (order.getStatus() == 4) pendingReview++;  // 已完成
        }

        UserInfoResponse.OrderStatistics stats = new UserInfoResponse.OrderStatistics();
        stats.setPendingPay(pendingPay);
        stats.setPendingShip(pendingShip);
        stats.setPendingReceive(pendingReceive);
        stats.setPendingReview(pendingReview);
        response.setOrderStats(stats);

        // 4. 优惠券数量（后续对接优惠券模块）
        response.setCoupons(0);

        return response;
    }

    @Override
    public Users getById(Long userId) {
        return usersMapper.selectById(userId);
    }
}