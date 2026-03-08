package com.api.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.api.platform.dto.ApiCreateDTO;
import com.api.platform.dto.ApiParamDTO;
import com.api.platform.dto.ApiQueryDTO;
import com.api.platform.dto.AuditApiDTO;
import com.api.platform.entity.ApiInfo;
import com.api.platform.entity.ApiType;
import com.api.platform.entity.User;
import com.api.platform.vo.ApiVO;
import com.api.platform.mapper.ApiInfoMapper;
import com.api.platform.mapper.ApiTypeMapper;
import com.api.platform.mapper.UserMapper;
import com.api.platform.service.ApiInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApiInfoServiceImpl extends ServiceImpl<ApiInfoMapper, ApiInfo> implements ApiInfoService {

    @Autowired
    private ApiTypeMapper apiTypeMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public IPage<ApiVO> getApis(ApiQueryDTO queryDTO) {
        Page<ApiInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<ApiInfo> queryWrapper = new LambdaQueryWrapper<>();
        
        final List<Long> matchedUserIds;
        if (StrUtil.isNotBlank(queryDTO.getKeyword())) {
            LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.like(User::getUsername, queryDTO.getKeyword());
            List<User> users = userMapper.selectList(userQueryWrapper);
            matchedUserIds = users.stream().map(User::getId).collect(Collectors.toList());
        } else {
            matchedUserIds = null;
        }
        
        final List<Long> authorUserIds;
        if (StrUtil.isNotBlank(queryDTO.getAuthorName())) {
            LambdaQueryWrapper<User> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.like(User::getUsername, queryDTO.getAuthorName());
            List<User> users = userMapper.selectList(userQueryWrapper);
            authorUserIds = users.stream().map(User::getId).collect(Collectors.toList());
            if (authorUserIds.isEmpty()) {
                IPage<ApiVO> emptyPage = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize(), 0);
                emptyPage.setRecords(Collections.emptyList());
                return emptyPage;
            }
        } else {
            authorUserIds = null;
        }
        
        queryWrapper.eq(queryDTO.getUserId() != null, ApiInfo::getUserId, queryDTO.getUserId())
                .and(StrUtil.isNotBlank(queryDTO.getKeyword()), wrapper -> {
                    wrapper.like(ApiInfo::getName, queryDTO.getKeyword())
                            .or()
                            .like(ApiInfo::getDescription, queryDTO.getKeyword());
                    if (matchedUserIds != null && !matchedUserIds.isEmpty()) {
                        wrapper.or().in(ApiInfo::getUserId, matchedUserIds);
                    }
                })
                .eq(queryDTO.getTypeId() != null, ApiInfo::getTypeId, queryDTO.getTypeId())
                .eq(StrUtil.isNotBlank(queryDTO.getStatus()), ApiInfo::getStatus, queryDTO.getStatus())
                .in(authorUserIds != null && !authorUserIds.isEmpty(), ApiInfo::getUserId, authorUserIds);
        
        if (StrUtil.isNotBlank(queryDTO.getSortBy())) {
            String sortBy = queryDTO.getSortBy();
            String sortOrder = StrUtil.isBlank(queryDTO.getSortOrder()) ? "asc" : queryDTO.getSortOrder();
            boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
            
            switch (sortBy) {
                case "price":
                    queryWrapper.orderBy(true, isAsc, ApiInfo::getPrice);
                    break;
                case "rating":
                    queryWrapper.orderBy(true, isAsc, ApiInfo::getRating);
                    break;
                case "invokeCount":
                    queryWrapper.orderBy(true, isAsc, ApiInfo::getInvokeCount);
                    break;
                default:
                    queryWrapper.orderByDesc(ApiInfo::getCreateTime);
            }
        } else {
            queryWrapper.orderByDesc(ApiInfo::getCreateTime);
        }
        
        IPage<ApiInfo> apiInfoPage = page(page, queryWrapper);
        List<Long> typeIds = apiInfoPage.getRecords().stream()
                .map(ApiInfo::getTypeId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> typeNameMap = Collections.emptyMap();
        if (!typeIds.isEmpty()) {
            List<ApiType> apiTypes = apiTypeMapper.selectBatchIds(typeIds);
            typeNameMap = apiTypes.stream()
                    .collect(Collectors.toMap(ApiType::getId, ApiType::getName));
        }
        List<Long> userIds = apiInfoPage.getRecords().stream()
                .map(ApiInfo::getUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, String> usernameMap = Collections.emptyMap();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            usernameMap = users.stream()
                    .collect(Collectors.toMap(User::getId, User::getUsername));
        }
        Map<Long, String> finalTypeNameMap = typeNameMap;
        Map<Long, String> finalUsernameMap = usernameMap;
        IPage<ApiVO> apiVOPage = new Page<>(apiInfoPage.getCurrent(), apiInfoPage.getSize(), apiInfoPage.getTotal());
        List<ApiVO> apiVOList = apiInfoPage.getRecords().stream().map(apiInfo -> {
            ApiVO apiVO = new ApiVO();
            BeanUtils.copyProperties(apiInfo, apiVO);
            apiVO.setTypeName(finalTypeNameMap.get(apiInfo.getTypeId()));
            apiVO.setUsername(finalUsernameMap.get(apiInfo.getUserId()));
            apiVO.setTypeId(apiInfo.getTypeId());
            if (StrUtil.isNotBlank(apiInfo.getRequestParams())) {
                apiVO.setRequestParams(JSONUtil.toList(apiInfo.getRequestParams(), ApiParamDTO.class));
            }
            if (StrUtil.isNotBlank(apiInfo.getResponseParams())) {
                apiVO.setResponseParams(JSONUtil.toList(apiInfo.getResponseParams(), ApiParamDTO.class));
            }
            return apiVO;
        }).collect(Collectors.toList());
        apiVOPage.setRecords(apiVOList);
        return apiVOPage;
    }

    @Override
    public ApiVO getApiDetailById(Long id) {
        ApiInfo apiInfo = getById(id);
        if (apiInfo == null) {
            return null;
        }
        ApiVO apiVO = new ApiVO();
        BeanUtils.copyProperties(apiInfo, apiVO);
        apiVO.setTypeId(apiInfo.getTypeId());
        ApiType apiType = apiTypeMapper.selectById(apiInfo.getTypeId());
        apiVO.setTypeName(apiType != null ? apiType.getName() : "");
        User user = userMapper.selectById(apiInfo.getUserId());
        apiVO.setUsername(user != null ? user.getUsername() : "");
        if (StrUtil.isNotBlank(apiInfo.getRequestParams())) {
            apiVO.setRequestParams(JSONUtil.toList(apiInfo.getRequestParams(), ApiParamDTO.class));
        }
        if (StrUtil.isNotBlank(apiInfo.getResponseParams())) {
            apiVO.setResponseParams(JSONUtil.toList(apiInfo.getResponseParams(), ApiParamDTO.class));
        }
        return apiVO;
    }

    @Override
    public ApiVO createApi(Long userId, ApiCreateDTO createDTO) {
        ApiInfo apiInfo = new ApiInfo();
        BeanUtils.copyProperties(createDTO, apiInfo);
        apiInfo.setUserId(userId);
        apiInfo.setTypeId(createDTO.getTypeId());
        apiInfo.setRequestParams(createDTO.getRequestParamsJson());
        apiInfo.setResponseParams(createDTO.getResponseParamsJson());
        apiInfo.setStatus("pending");
        apiInfo.setRating(BigDecimal.ZERO);
        apiInfo.setInvokeCount(0L);
        apiInfo.setSuccessCount(0L);
        apiInfo.setFailCount(0L);
        save(apiInfo);
        ApiVO apiVO = new ApiVO();
        BeanUtils.copyProperties(apiInfo, apiVO);
        apiVO.setTypeId(apiInfo.getTypeId());
        ApiType apiType = apiTypeMapper.selectById(apiInfo.getTypeId());
        apiVO.setTypeName(apiType != null ? apiType.getName() : "");
        User user = userMapper.selectById(userId);
        apiVO.setUsername(user != null ? user.getUsername() : "");
        if (StrUtil.isNotBlank(apiInfo.getRequestParams())) {
            apiVO.setRequestParams(JSONUtil.toList(apiInfo.getRequestParams(), ApiParamDTO.class));
        }
        if (StrUtil.isNotBlank(apiInfo.getResponseParams())) {
            apiVO.setResponseParams(JSONUtil.toList(apiInfo.getResponseParams(), ApiParamDTO.class));
        }
        return apiVO;
    }

    @Override
    public ApiVO updateApi(Long userId, Long apiId, ApiCreateDTO updateDTO) {
        ApiInfo apiInfo = getById(apiId);
        if (apiInfo == null) {
            throw new RuntimeException("API不存在");
        }
        if (!apiInfo.getUserId().equals(userId)) {
            throw new RuntimeException("无权限编辑该API");
        }
        BeanUtils.copyProperties(updateDTO, apiInfo);
        apiInfo.setTypeId(updateDTO.getTypeId());
        apiInfo.setRequestParams(updateDTO.getRequestParamsJson());
        apiInfo.setResponseParams(updateDTO.getResponseParamsJson());
        apiInfo.setStatus("pending");
        updateById(apiInfo);
        ApiVO apiVO = new ApiVO();
        BeanUtils.copyProperties(apiInfo, apiVO);
        apiVO.setTypeId(apiInfo.getTypeId());
        ApiType apiType = apiTypeMapper.selectById(apiInfo.getTypeId());
        apiVO.setTypeName(apiType != null ? apiType.getName() : "");
        User user = userMapper.selectById(userId);
        apiVO.setUsername(user != null ? user.getUsername() : "");
        if (StrUtil.isNotBlank(apiInfo.getRequestParams())) {
            apiVO.setRequestParams(JSONUtil.toList(apiInfo.getRequestParams(), ApiParamDTO.class));
        }
        if (StrUtil.isNotBlank(apiInfo.getResponseParams())) {
            apiVO.setResponseParams(JSONUtil.toList(apiInfo.getResponseParams(), ApiParamDTO.class));
        }
        return apiVO;
    }

    @Override
    public void auditApi(Long apiId, AuditApiDTO auditApiDTO) {
        ApiInfo apiInfo = getById(apiId);
        if (apiInfo == null) {
            throw new RuntimeException("API不存在");
        }
        String currentStatus = apiInfo.getStatus();
        String newStatus = auditApiDTO.getStatus();
        
        if ("pending".equals(currentStatus)) {
            if (!"approved".equals(newStatus) && !"rejected".equals(newStatus)) {
                throw new RuntimeException("待审核API只能变更为已通过或已拒绝");
            }
        } else if ("approved".equals(currentStatus)) {
            if (!"offline".equals(newStatus)) {
                throw new RuntimeException("已通过API只能变更为已下架");
            }
        } else if ("offline".equals(currentStatus)) {
            if (!"approved".equals(newStatus)) {
                throw new RuntimeException("已下架API只能变更为已通过");
            }
        } else {
            throw new RuntimeException("当前状态不允许变更");
        }
        
        LambdaUpdateWrapper<ApiInfo> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(ApiInfo::getId, apiId)
                .set(ApiInfo::getStatus, newStatus);
        update(updateWrapper);
    }

}
