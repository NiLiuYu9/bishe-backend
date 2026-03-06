package com.api.platform.service;

import com.api.platform.dto.ApiCreateDTO;
import com.api.platform.dto.ApiQueryDTO;
import com.api.platform.entity.ApiInfo;
import com.api.platform.vo.ApiVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ApiInfoService extends IService<ApiInfo> {

    IPage<ApiVO> getMyApis(Long userId, ApiQueryDTO queryDTO);

    ApiVO createApi(Long userId, ApiCreateDTO createDTO);

    ApiVO updateApi(Long userId, Long apiId, ApiCreateDTO updateDTO);

}
