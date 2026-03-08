package com.api.platform.controller;

import com.api.platform.common.Result;
import com.api.platform.constants.SessionConstants;
import com.api.platform.dto.ApiCreateDTO;
import com.api.platform.dto.ApiQueryDTO;
import com.api.platform.dto.ApiTypeQueryDTO;
import com.api.platform.vo.ApiTypeVO;
import com.api.platform.vo.ApiVO;
import com.api.platform.service.ApiInfoService;
import com.api.platform.service.ApiTypeService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private ApiInfoService apiInfoService;

    @Autowired
    private ApiTypeService apiTypeService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getPublicApiList(ApiQueryDTO queryDTO) {
        queryDTO.setStatus("approved");
        IPage<ApiVO> apiVOPage = apiInfoService.getApis(queryDTO);
        Map<String, Object> result = new HashMap<>();
        result.put("list", apiVOPage.getRecords());
        result.put("total", apiVOPage.getTotal());
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<ApiVO> getApiDetail(@PathVariable Long id) {
        ApiVO apiVO = apiInfoService.getApiDetailById(id);
        if (apiVO == null) {
            return Result.failed("API不存在");
        }
        return Result.success(apiVO);
    }

    @GetMapping("/getApis")
    public Result<Map<String, Object>> getMyApis(ApiQueryDTO queryDTO, HttpSession session) {
        Long userId = (Long) session.getAttribute(SessionConstants.USER_ID);
        if (userId == null) {
            return Result.failed("请先登录");
        }
        queryDTO.setUserId(userId);
        IPage<ApiVO> apiVOPage = apiInfoService.getApis(queryDTO);
        Map<String, Object> result = new HashMap<>();
        result.put("records", apiVOPage.getRecords());
        result.put("total", apiVOPage.getTotal());
        return Result.success(result);
    }

    @PostMapping("/create")
    public Result<ApiVO> createApi(@Validated @RequestBody ApiCreateDTO createDTO, HttpSession session) {
        Long userId = (Long) session.getAttribute(SessionConstants.USER_ID);
        if (userId == null) {
            return Result.failed("请先登录");
        }
        ApiVO apiVO = apiInfoService.createApi(userId, createDTO);
        return Result.success(apiVO);
    }

    @PutMapping("/update/{id}")
    public Result<ApiVO> updateApi(@PathVariable Long id, @Validated @RequestBody ApiCreateDTO updateDTO, HttpSession session) {
        Long userId = (Long) session.getAttribute(SessionConstants.USER_ID);
        if (userId == null) {
            return Result.failed("请先登录");
        }
        ApiVO apiVO = apiInfoService.updateApi(userId, id, updateDTO);
        return Result.success(apiVO);
    }

    @GetMapping("/api-types")
    public Result<Map<String, Object>> getApiTypes(ApiTypeQueryDTO queryDTO) {
        queryDTO.setStatus("active");
        IPage<ApiTypeVO> apiTypeVOPage = apiTypeService.pageApiTypes(queryDTO);
        Map<String, Object> result = new HashMap<>();
        result.put("list", apiTypeVOPage.getRecords());
        result.put("total", apiTypeVOPage.getTotal());
        return Result.success(result);
    }

}
