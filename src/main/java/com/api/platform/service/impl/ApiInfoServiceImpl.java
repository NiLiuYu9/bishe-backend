package com.api.platform.service.impl;

import com.api.platform.entity.ApiInfo;
import com.api.platform.mapper.ApiInfoMapper;
import com.api.platform.service.ApiInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApiInfoServiceImpl extends ServiceImpl<ApiInfoMapper, ApiInfo> implements ApiInfoService {

//    @Override
//    public Map<Long, Long> countByType() {
//        List<ApiInfo> apiInfos = list(new LambdaQueryWrapper<ApiInfo>()
//                .eq(ApiInfo::getDeleted, 0)
//                .select(ApiInfo::getTypeId));
//        return apiInfos.stream()
//                .collect(Collectors.groupingBy(ApiInfo::getTypeId, Collectors.counting()));
//    }

}
