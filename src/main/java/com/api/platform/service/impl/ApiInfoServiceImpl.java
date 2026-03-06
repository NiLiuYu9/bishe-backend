package com.api.platform.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.api.platform.dto.ApiCreateDTO;
import com.api.platform.dto.ApiParamDTO;
import com.api.platform.dto.ApiQueryDTO;
import com.api.platform.entity.ApiInfo;
import com.api.platform.entity.ApiType;
import com.api.platform.entity.User;
import com.api.platform.vo.ApiVO;
import com.api.platform.mapper.ApiInfoMapper;
import com.api.platform.mapper.ApiTypeMapper;
import com.api.platform.mapper.UserMapper;
import com.api.platform.service.ApiInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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
    public IPage<ApiVO> getMyApis(Long userId, ApiQueryDTO queryDTO) {
        Page<ApiInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<ApiInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ApiInfo::getUserId, userId)
                .eq(StrUtil.isNotBlank(queryDTO.getStatus()), ApiInfo::getStatus, queryDTO.getStatus())
                .like(StrUtil.isNotBlank(queryDTO.getKeyword()), ApiInfo::getName, queryDTO.getKeyword())
                .eq(queryDTO.getTypeId() != null, ApiInfo::getTypeId, queryDTO.getTypeId())
                .orderByDesc(ApiInfo::getCreateTime);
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
        User user = userMapper.selectById(userId);
        String username = user != null ? user.getUsername() : "";
        Map<Long, String> finalTypeNameMap = typeNameMap;
        IPage<ApiVO> apiVOPage = new Page<>(apiInfoPage.getCurrent(), apiInfoPage.getSize(), apiInfoPage.getTotal());
        List<ApiVO> apiVOList = apiInfoPage.getRecords().stream().map(apiInfo -> {
            ApiVO apiVO = new ApiVO();
            BeanUtils.copyProperties(apiInfo, apiVO);
            apiVO.setTypeName(finalTypeNameMap.get(apiInfo.getTypeId()));
            apiVO.setUsername(username);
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

}
