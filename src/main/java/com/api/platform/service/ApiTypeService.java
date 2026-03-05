package com.api.platform.service;

import com.api.platform.entity.ApiType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ApiTypeService extends IService<ApiType> {

    List<ApiType> getAllTypes();

    void createType(ApiType apiType);

    void updateType(ApiType apiType);

    void deleteType(Long id);

}
