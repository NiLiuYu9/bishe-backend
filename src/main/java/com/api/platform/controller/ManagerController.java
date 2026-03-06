package com.api.platform.controller;

import com.api.platform.common.Result;
import com.api.platform.dto.ApiTypeDTO;
import com.api.platform.dto.FreezeUserDTO;
import com.api.platform.dto.UserQueryDTO;
import com.api.platform.vo.UserVO;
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

    @GetMapping("/api-types")
    public Result<List<ApiType>> getApiTypes() {
        List<ApiType> apiTypes = apiTypeService.getAllTypes();
        return Result.success(apiTypes);
    }

    @PostMapping("/api-types")
    public Result<ApiType> createApiType(@Validated @RequestBody ApiTypeDTO apiTypeDTO) {
        ApiType apiType = new ApiType();
        BeanUtils.copyProperties(apiTypeDTO, apiType);
        apiTypeService.createType(apiType);
        return Result.success(apiType);
    }

    @PutMapping("/api-types/{id}")
    public Result<Void> updateApiType(@PathVariable Long id, @Validated @RequestBody ApiTypeDTO apiTypeDTO) {
        ApiType apiType = new ApiType();
        apiType.setId(id);
        BeanUtils.copyProperties(apiTypeDTO, apiType);
        apiTypeService.updateType(apiType);
        return Result.success();
    }

    @DeleteMapping("/api-types/{id}")
    public Result<Void> deleteApiType(@PathVariable Long id) {
        apiTypeService.deleteType(id);
        return Result.success();
    }

    @PutMapping("/users/{id}/freeze")
    public Result<Void> freeze(@PathVariable Long id, @RequestBody FreezeUserDTO freezeUserDTO) {
        userService.freezeUser(id, freezeUserDTO);
        return Result.success();
    }

    @PutMapping("/users/{id}/unfreeze")
    public Result<Void> unfreeze(@PathVariable Long id) {
        userService.unfreezeUser(id);
        return Result.success();
    }

}
