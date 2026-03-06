package com.api.platform.service.impl;

import com.api.platform.common.ResultCode;
import com.api.platform.entity.ApiType;
import com.api.platform.exception.BusinessException;
import com.api.platform.mapper.ApiTypeMapper;
import com.api.platform.service.ApiTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApiTypeServiceImpl extends ServiceImpl<ApiTypeMapper, ApiType> implements ApiTypeService {

    @Override
    public List<ApiType> getAllTypes() {
        return list(new LambdaQueryWrapper<ApiType>()
                .orderByAsc(ApiType::getCreateTime));
    }

    @Override
    public void createType(ApiType apiType) {
        ApiType existType = getOne(new LambdaQueryWrapper<ApiType>()
                .eq(ApiType::getName, apiType.getName()));
        if (existType != null) {
            throw new BusinessException(ResultCode.API_TYPE_EXISTS);
        }
        save(apiType);
    }

    @Override
    public void updateType(ApiType apiType) {
        ApiType existType = getOne(new LambdaQueryWrapper<ApiType>()
                .eq(ApiType::getName, apiType.getName())
                .ne(ApiType::getId, apiType.getId()));
        if (existType != null) {
            throw new BusinessException(ResultCode.API_TYPE_EXISTS);
        }
        updateById(apiType);
    }

    @Override
    public void deleteType(Long id) {
        removeById(id);
    }

}
