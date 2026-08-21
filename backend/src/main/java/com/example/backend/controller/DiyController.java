package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.backend.dto.request.SaveDiyRequest;
import com.example.backend.dto.response.DiyDetailResponse;
import com.example.backend.dto.response.DiyListResponse;
import com.example.backend.entity.*;
import com.example.backend.mapper.*;
import com.example.backend.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DIY 控制器
 * 提供设计保存、列表、广场、详情、删除、切换公开状态等功能
 */
@RestController
@RequestMapping("/api/diy")
@RequiredArgsConstructor
public class DiyController {

    // 注入所有需要的 Mapper
    private final DiyDesignMapper diyDesignMapper;
    private final DiyDesignBeadMapper diyDesignBeadMapper;
    private final BeadSpecMapper beadSpecMapper;
    private final BeadMaterialMapper beadMaterialMapper;
    private final UsersMapper usersMapper;
    private final JwtUtil jwtUtil;
    private final BeadCategoryMapper beadCategoryMapper;

    /**
     * 从请求头中提取用户ID
     * @param authHeader Authorization 请求头（格式：Bearer token）
     * @return 用户ID
     * @throws RuntimeException 如果 token 无效或未登录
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
     * 保存DIY设计
     * POST /api/diy/save
     *
     * @param authHeader 用户认证头
     * @param request 保存请求（包含名称、手围、珠子列表等）
     * @return 保存结果，包含设计ID
     */
    @PostMapping("/save")
    @Transactional
    public Map<String, Object> save(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody SaveDiyRequest request) {

        Long userId = getUserId(authHeader);

        // ===== 1. 验证珠子规格是否存在并计算总价 =====
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (SaveDiyRequest.BeadItem beadItem : request.getBeads()) {
            BeadSpec spec = beadSpecMapper.selectById(beadItem.getSpecId());
            if (spec == null || spec.getStatus() != 1) {
                return Map.of("code", 400, "message", "珠子规格不存在或已下架: " + beadItem.getSpecId());
            }
            totalPrice = totalPrice.add(spec.getPrice());
        }

        // ===== 2. 创建设计记录 =====
        DiyDesign design = new DiyDesign();
        design.setUserId(userId);
        design.setName(request.getName());
        design.setWristSize(request.getWristSize());
        design.setCoverImage(request.getCoverImage());
        design.setTotalPrice(totalPrice);
        design.setTotalBeads(request.getBeads().size());
        design.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : 0);
        design.setViewCount(0);
        design.setLikeCount(0);
        design.setStatus(1);
        diyDesignMapper.insert(design);

        // ===== 3. 保存珠子关联（快照） =====
        for (SaveDiyRequest.BeadItem beadItem : request.getBeads()) {
            BeadSpec spec = beadSpecMapper.selectById(beadItem.getSpecId());
            BeadMaterial material = beadMaterialMapper.selectById(spec.getMaterialId());

            DiyDesignBead designBead = new DiyDesignBead();
            designBead.setDesignId(design.getId());
            designBead.setSpecId(beadItem.getSpecId());
            designBead.setPosition(beadItem.getPosition());
            // 保存快照：当前价格、尺寸、材质名称
            designBead.setPriceSnapshot(spec.getPrice());
            designBead.setSizeSnapshot(spec.getSize());
            designBead.setMaterialNameSnapshot(material != null ? material.getName() : "未知材质");
            diyDesignBeadMapper.insert(designBead);
        }

        // ===== 4. 返回结果 =====
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "保存成功");
        result.put("data", Map.of("id", design.getId()));
        return result;
    }

    /**
     * 获取我的设计列表（分页）
     * GET /api/diy/my-list?page=1&size=10
     *
     * @param authHeader 用户认证头
     * @param page 页码
     * @param size 每页大小
     * @return 设计列表
     */
    @GetMapping("/my-list")
    public Map<String, Object> myList(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        Long userId = getUserId(authHeader);

        // 构建查询条件：只查当前用户的设计，按创建时间降序
        LambdaQueryWrapper<DiyDesign> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DiyDesign::getUserId, userId)
                .orderByDesc(DiyDesign::getCreateTime);

        // 分页查询
        Page<DiyDesign> pageParam = new Page<>(page, size);
        Page<DiyDesign> result = diyDesignMapper.selectPage(pageParam, wrapper);

        // 转换为响应DTO
        List<DiyListResponse> list = result.getRecords().stream().map(d -> {
            DiyListResponse r = new DiyListResponse();
            r.setId(d.getId());
            r.setName(d.getName());
            r.setCoverImage(d.getCoverImage());
            r.setIsPublic(d.getIsPublic());
            r.setViewCount(d.getViewCount());
            r.setLikeCount(d.getLikeCount());
            r.setTotalPrice(d.getTotalPrice());
            r.setTotalBeads(d.getTotalBeads());
            r.setCreateTime(d.getCreateTime());
            return r;
        }).collect(Collectors.toList());

        // 封装分页数据
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", data);
        return response;
    }

    /**
     * 获取设计广场列表（公开设计）
     * GET /api/diy/square?page=1&size=10
     *
     * @param page 页码
     * @param size 每页大小
     * @return 公开设计列表（按点赞数降序）
     */
    @GetMapping("/square")
    public Map<String, Object> square(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {

        // 只查询公开的设计，按点赞数降序，再按创建时间降序
        LambdaQueryWrapper<DiyDesign> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DiyDesign::getIsPublic, 1)
                .eq(DiyDesign::getStatus, 1)
                .orderByDesc(DiyDesign::getLikeCount)
                .orderByDesc(DiyDesign::getCreateTime);

        Page<DiyDesign> pageParam = new Page<>(page, size);
        Page<DiyDesign> result = diyDesignMapper.selectPage(pageParam, wrapper);

        List<DiyListResponse> list = result.getRecords().stream().map(d -> {
            DiyListResponse r = new DiyListResponse();
            r.setId(d.getId());
            r.setName(d.getName());
            r.setCoverImage(d.getCoverImage());
            r.setIsPublic(d.getIsPublic());
            r.setViewCount(d.getViewCount());
            r.setLikeCount(d.getLikeCount());
            r.setTotalPrice(d.getTotalPrice());
            r.setTotalBeads(d.getTotalBeads());
            r.setCreateTime(d.getCreateTime());
            return r;
        }).collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", data);
        return response;
    }

    /**
     * 获取设计详情
     * GET /api/diy/detail/{id}
     *
     * @param id 设计ID
     * @return 设计详情，包含所有珠子信息
     */
    @GetMapping("/detail/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        // 1. 查询设计
        DiyDesign design = diyDesignMapper.selectById(id);
        if (design == null || design.getStatus() == 0) {
            return Map.of("code", 404, "message", "设计不存在");
        }

        // 2. 增加浏览量（无论是否公开，都增加）
        design.setViewCount(design.getViewCount() + 1);
        diyDesignMapper.updateById(design);

        // 3. 查询作者信息
        Users user = usersMapper.selectById(design.getUserId());

        // 4. 查询设计中的所有珠子（按位置排序）
        LambdaQueryWrapper<DiyDesignBead> beadWrapper = new LambdaQueryWrapper<>();
        beadWrapper.eq(DiyDesignBead::getDesignId, design.getId())
                .orderByAsc(DiyDesignBead::getPosition);
        List<DiyDesignBead> designBeads = diyDesignBeadMapper.selectList(beadWrapper);

        // 5. 组装珠子详情（查询规格和材质）
        List<DiyDetailResponse.BeadDetail> beadDetails = designBeads.stream().map(db -> {
            BeadSpec spec = beadSpecMapper.selectById(db.getSpecId());
            BeadMaterial material = (spec != null) ? beadMaterialMapper.selectById(spec.getMaterialId()) : null;

            DiyDetailResponse.BeadDetail detail = new DiyDetailResponse.BeadDetail();
            detail.setSpecId(db.getSpecId());
            detail.setSize(db.getSizeSnapshot());
            detail.setPrice(db.getPriceSnapshot());
            detail.setPosition(db.getPosition());
            detail.setMaterialName(db.getMaterialNameSnapshot());
            if (material != null) {
                detail.setImage(material.getImage());
            }
            return detail;
        }).collect(Collectors.toList());

        // 6. 组装响应
        DiyDetailResponse response = new DiyDetailResponse();
        response.setId(design.getId());
        response.setUserId(design.getUserId());
        response.setUserName(user != null ? user.getNickname() : "未知用户");
        response.setUserAvatar(user != null ? user.getAvatar() : null);
        response.setName(design.getName());
        response.setCoverImage(design.getCoverImage());
        response.setIsPublic(design.getIsPublic());
        response.setViewCount(design.getViewCount());
        response.setLikeCount(design.getLikeCount());
        response.setTotalPrice(design.getTotalPrice());
        response.setTotalBeads(design.getTotalBeads());
        response.setWristSize(design.getWristSize());
        response.setCreateTime(design.getCreateTime());
        response.setUpdateTime(design.getUpdateTime());
        response.setBeads(beadDetails);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", response);
        return result;
    }

    /**
     * 删除设计（逻辑删除）
     * DELETE /api/diy/delete/{id}
     *
     * @param authHeader 用户认证头
     * @param id 设计ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {

        Long userId = getUserId(authHeader);

        // 验证设计是否存在且属于当前用户
        DiyDesign design = diyDesignMapper.selectById(id);
        if (design == null) {
            return Map.of("code", 404, "message", "设计不存在");
        }
        if (!design.getUserId().equals(userId)) {
            return Map.of("code", 403, "message", "无权删除");
        }

        // 逻辑删除（MyBatis-Plus 会自动将 status 置为 0）
        diyDesignMapper.deleteById(id);
        // 同时可以物理删除关联的珠子记录（或者保留，但为了数据一致，建议一起删除）
        LambdaQueryWrapper<DiyDesignBead> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DiyDesignBead::getDesignId, id);
        diyDesignBeadMapper.delete(wrapper);

        return Map.of("code", 200, "message", "删除成功");
    }

    /**
     * 切换公开状态
     * PUT /api/diy/toggle-public/{id}
     *
     * @param authHeader 用户认证头
     * @param id 设计ID
     * @return 操作结果，返回新的公开状态
     */
    @PutMapping("/toggle-public/{id}")
    public Map<String, Object> togglePublic(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long id) {

        Long userId = getUserId(authHeader);

        DiyDesign design = diyDesignMapper.selectById(id);
        if (design == null) {
            return Map.of("code", 404, "message", "设计不存在");
        }
        if (!design.getUserId().equals(userId)) {
            return Map.of("code", 403, "message", "无权操作");
        }

        // 切换公开状态：1↔0
        design.setIsPublic(design.getIsPublic() == 1 ? 0 : 1);
        diyDesignMapper.updateById(design);

        return Map.of("code", 200, "message", "切换成功", "data", Map.of("isPublic", design.getIsPublic()));
    }
    /**
     * 获取所有珠子数据（按分类分组）
     * GET /api/diy/beads
     *
     */
    @GetMapping("/beads")
    public Map<String, Object> getBeads() {
        // 1. 查询所有启用分类（按 sort 升序）
        LambdaQueryWrapper<BeadCategory> catWrapper = new LambdaQueryWrapper<>();
        catWrapper.eq(BeadCategory::getStatus, 1)
                .orderByAsc(BeadCategory::getSort);
        List<BeadCategory> categories = beadCategoryMapper.selectList(catWrapper);

        // 2. 查询所有启用素材（按 sort 升序）
        LambdaQueryWrapper<BeadMaterial> matWrapper = new LambdaQueryWrapper<>();
        matWrapper.eq(BeadMaterial::getStatus, 1)
                .orderByAsc(BeadMaterial::getSort);
        List<BeadMaterial> materials = beadMaterialMapper.selectList(matWrapper);

        // 3. 查询所有启用规格（按 size 升序）
        LambdaQueryWrapper<BeadSpec> specWrapper = new LambdaQueryWrapper<>();
        specWrapper.eq(BeadSpec::getStatus, 1)
                .orderByAsc(BeadSpec::getSize);
        List<BeadSpec> specs = beadSpecMapper.selectList(specWrapper);

        // 4. 按 materialId 分组 specs
        Map<Long, List<BeadSpec>> specMap = specs.stream()
                .collect(Collectors.groupingBy(BeadSpec::getMaterialId));

        // 5. 按 categoryId 分组 materials
        Map<Long, List<BeadMaterial>> materialMap = materials.stream()
                .collect(Collectors.groupingBy(BeadMaterial::getCategoryId));

        // 6. 组装响应
        List<Map<String, Object>> result = new ArrayList<>();
        for (BeadCategory category : categories) {
            Map<String, Object> catItem = new HashMap<>();
            catItem.put("categoryId", category.getId());
            catItem.put("categoryName", category.getName());

            List<Map<String, Object>> materialList = new ArrayList<>();
            List<BeadMaterial> catMaterials = materialMap.getOrDefault(category.getId(), new ArrayList<>());
            for (BeadMaterial material : catMaterials) {
                List<BeadSpec> materialSpecs = specMap.getOrDefault(material.getId(), new ArrayList<>());
                if (materialSpecs.isEmpty()) continue; // 没有规格的素材不返回

                Map<String, Object> matItem = new HashMap<>();
                matItem.put("materialId", material.getId());
                matItem.put("materialName", material.getName());
                matItem.put("quality", material.getQuality());
                matItem.put("image", material.getImage());

                List<Map<String, Object>> specList = materialSpecs.stream().map(spec -> {
                    Map<String, Object> specItem = new HashMap<>();
                    specItem.put("specId", spec.getId());
                    specItem.put("size", spec.getSize());
                    specItem.put("price", spec.getPrice());
                    specItem.put("pointsDeductible", spec.getPointsDeductible());
                    specItem.put("stock", spec.getStock());
                    return specItem;
                }).collect(Collectors.toList());
                matItem.put("specs", specList);
                materialList.add(matItem);
            }
            catItem.put("materials", materialList);
            result.add(catItem);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", result);
        return response;
    }
}