package com.api.platform.controller;

import com.api.platform.common.Result;
import com.api.platform.dto.ApiTypeDTO;
import com.api.platform.dto.UserQueryDTO;
import com.api.platform.dto.UserVO;
import com.api.platform.entity.ApiType;
import com.api.platform.service.ApiInfoService;
import com.api.platform.service.ApiTypeService;
import com.api.platform.service.UserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class ManagerController {

    @Autowired
    private ApiTypeService apiTypeService;

    @Autowired
    private ApiInfoService apiInfoService;

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public Result<IPage<UserVO>> getUserList(UserQueryDTO userQueryDTO) {
        IPage<UserVO> userPage = userService.pageUserList(userQueryDTO);
        return Result.success(userPage);
    }

    @GetMapping("/APITypes")
    public Result<List<ApiType>> getApiTypes() {
        List<ApiType> apiTypes = apiTypeService.getAllTypes();
        return Result.success(apiTypes);
    }

//    @GetMapping("/APITypes/count")
//    public Result<Map<Long, Long>> getApiCountByType() {
//        Map<Long, Long> countMap = apiInfoService.countByType();
//        return Result.success(countMap);
//    }

    @PostMapping("/APITypes/create")
    public Result<ApiType> createApiType(@Validated @RequestBody ApiTypeDTO apiTypeDTO) {
        ApiType apiType = new ApiType();
        BeanUtils.copyProperties(apiTypeDTO, apiType);
        apiTypeService.createType(apiType);
        return Result.success(apiType);
    }

    @PostMapping("/APITypes/update")
    public Result<Void> updateApiType(@RequestParam Long id, @Validated @RequestBody ApiTypeDTO apiTypeDTO) {
        ApiType apiType = new ApiType();
        apiType.setId(id);
        BeanUtils.copyProperties(apiTypeDTO, apiType);
        apiTypeService.updateType(apiType);
        return Result.success();
    }

    @PostMapping("/APITypes/delete")
    public Result<Void> deleteApiType(@RequestParam Long id) {
        apiTypeService.deleteType(id);
        return Result.success();
    }

}
