package com.api.platform.controller;

import com.api.platform.common.Result;
import com.api.platform.constants.SessionConstants;
import com.api.platform.dto.ApiCreateDTO;
import com.api.platform.dto.ApiQueryDTO;
import com.api.platform.vo.ApiVO;
import com.api.platform.service.ApiInfoService;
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

    @GetMapping("/my-apis")
    public Result<Map<String, Object>> getMyApis(ApiQueryDTO queryDTO, HttpSession session) {
        Long userId = (Long) session.getAttribute(SessionConstants.USER_ID);
        if (userId == null) {
            return Result.failed("请先登录");
        }
        IPage<ApiVO> apiVOPage = apiInfoService.getMyApis(userId, queryDTO);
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

}
