package com.api.platform.controller;

import com.api.platform.common.Result;
import com.api.platform.dto.ApiQueryDTO;
import com.api.platform.dto.ApiTypeDTO;
import com.api.platform.dto.ApiTypeQueryDTO;
import com.api.platform.dto.AuditApiDTO;
import com.api.platform.dto.FreezeUserDTO;
import com.api.platform.dto.UpdateStatusDTO;
import com.api.platform.dto.UserQueryDTO;
import com.api.platform.vo.ApiTypeVO;
import com.api.platform.vo.ApiVO;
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

import java.util.HashMap;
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

    @GetMapping("/api-types")
    public Result<Map<String, Object>> getApiTypes(ApiTypeQueryDTO queryDTO) {
        IPage<ApiTypeVO> apiTypeVOPage = apiTypeService.pageApiTypes(queryDTO);
        Map<String, Object> result = new HashMap<>();
        result.put("list", apiTypeVOPage.getRecords());
        result.put("total", apiTypeVOPage.getTotal());
        return Result.success(result);
    }

    @GetMapping("/api-types/all")
    public Result<List<ApiType>> getAllApiTypes() {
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

    @PostMapping("/updateApiTypeStatus/{id}")
    public Result<Void> updateApiTypeStatus(@PathVariable Long id, @RequestBody UpdateStatusDTO updateStatusDTO) {
        apiTypeService.updateStatus(id, updateStatusDTO.getStatus());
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

    @GetMapping("/apis")
    public Result<Map<String, Object>> getApis(ApiQueryDTO queryDTO) {
        IPage<ApiVO> apiVOPage = apiInfoService.getApis(queryDTO);
        Map<String, Object> result = new HashMap<>();
        result.put("list", apiVOPage.getRecords());
        result.put("total", apiVOPage.getTotal());
        return Result.success(result);
    }

    @PostMapping("/updateApiStatus/{id}")
    public Result<Void> updateApiStatus(@PathVariable Long id, @Validated @RequestBody AuditApiDTO auditApiDTO) {
        apiInfoService.auditApi(id, auditApiDTO);
        return Result.success();
    }

}
