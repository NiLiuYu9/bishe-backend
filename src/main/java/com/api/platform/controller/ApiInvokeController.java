package com.api.platform.controller;

import com.api.platform.common.Result;
import com.api.platform.dto.ApiInvokeDTO;
import com.api.platform.entity.ApiInfo;
import com.api.platform.entity.User;
import com.api.platform.entity.UserApiQuota;
import com.api.platform.exception.BusinessException;
import com.api.platform.mapper.ApiInfoMapper;
import com.api.platform.service.AccessKeyService;
import com.api.platform.service.UserApiQuotaService;
import com.api.platform.vo.ApiInvokeResultVO;
import com.api.platform.vo.QuotaCheckVO;
import com.api.platform.vo.UserQuotaVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/invoke")
public class ApiInvokeController {

    @Autowired
    private AccessKeyService accessKeyService;

    @Autowired
    private UserApiQuotaService userApiQuotaService;

    @Autowired
    private ApiInfoMapper apiInfoMapper;

    @PostMapping("/call")
    public Result<ApiInvokeResultVO> invokeApi(@RequestBody ApiInvokeDTO invokeDTO) {
        User user = accessKeyService.validateAccessKey(invokeDTO.getAccessKey(), invokeDTO.getSecretKey());
        ApiInfo apiInfo = apiInfoMapper.selectById(invokeDTO.getApiId());
        if (apiInfo == null) {
            throw new BusinessException(404, "API不存在");
        }
        if (!"approved".equals(apiInfo.getStatus())) {
            throw new BusinessException(403, "API未审核通过或已下架");
        }
        userApiQuotaService.deductQuota(user.getId(), invokeDTO.getApiId());
        ApiInvokeResultVO vo = new ApiInvokeResultVO();
        vo.setSuccess(true);
        vo.setMessage("API调用成功");
        vo.setApiName(apiInfo.getName());
        vo.setEndpoint(apiInfo.getEndpoint());
        vo.setMethod(apiInfo.getMethod());
        vo.setRequestParams(invokeDTO.getParams());
        return Result.success(vo);
    }

    @GetMapping("/quota/list")
    public Result<List<UserQuotaVO>> getUserQuotas(
            @RequestParam String accessKey,
            @RequestParam String secretKey) {
        User user = accessKeyService.validateAccessKey(accessKey, secretKey);
        List<UserApiQuota> quotas = userApiQuotaService.getUserQuotas(user.getId());
        List<UserQuotaVO> voList = quotas.stream().map(quota -> {
            UserQuotaVO vo = new UserQuotaVO();
            vo.setId(quota.getId());
            vo.setApiId(quota.getApiId());
            vo.setTotalCount(quota.getTotalCount());
            vo.setUsedCount(quota.getUsedCount());
            vo.setRemainingCount(quota.getRemainingCount());
            vo.setCreateTime(quota.getCreateTime());
            vo.setUpdateTime(quota.getUpdateTime());
            ApiInfo apiInfo = apiInfoMapper.selectById(quota.getApiId());
            if (apiInfo != null) {
                vo.setApiName(apiInfo.getName());
            }
            return vo;
        }).collect(Collectors.toList());
        return Result.success(voList);
    }

    @GetMapping("/quota/check")
    public Result<QuotaCheckVO> checkQuota(
            @RequestParam String accessKey,
            @RequestParam String secretKey,
            @RequestParam Long apiId) {
        User user = accessKeyService.validateAccessKey(accessKey, secretKey);
        UserApiQuota quota = userApiQuotaService.getQuota(user.getId(), apiId);
        QuotaCheckVO vo = new QuotaCheckVO();
        vo.setUserId(user.getId());
        vo.setApiId(apiId);
        if (quota != null) {
            vo.setHasQuota(true);
            vo.setTotalCount(quota.getTotalCount());
            vo.setUsedCount(quota.getUsedCount());
            vo.setRemainingCount(quota.getRemainingCount());
        } else {
            vo.setHasQuota(false);
            vo.setTotalCount(0);
            vo.setUsedCount(0);
            vo.setRemainingCount(0);
        }
        return Result.success(vo);
    }

}
