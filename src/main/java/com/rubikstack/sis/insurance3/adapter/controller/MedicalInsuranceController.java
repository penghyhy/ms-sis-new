package com.rubikstack.sis.insurance3.adapter.controller;

import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.facade.MedicalInsuranceFacade;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.result.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/medical-insurance")
@Slf4j
public class MedicalInsuranceController {

    @Autowired
    private MedicalInsuranceFacade medicalInsuranceFacade;

    @PostMapping("/process")
    public CommonResult<MedicalResponseVO> process(@RequestBody HisRequestDTO request) {
        log.info("接收到医保请求: {}", request);

        try {
            MedicalResponseVO response = medicalInsuranceFacade.processMedicalRequest(request);
            return CommonResult.success(response);
        } catch (MedicalInsuranceException e) {
            log.warn("医保业务异常: {}", e.getMessage());
            return CommonResult.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("系统异常", e);
            return CommonResult.fail("SYSTEM_ERROR", "系统繁忙，请稍后重试");
        }
    }

    @PostMapping("/batch-process")
    public CommonResult<List<MedicalResponseVO>> batchProcess(@RequestBody List<HisRequestDTO> requests) {
        log.info("接收到批量医保请求，数量: {}", requests.size());

        try {
            List<MedicalResponseVO> responses = medicalInsuranceFacade.batchProcess(requests);
            return CommonResult.success(responses);
        } catch (Exception e) {
            log.error("批量处理失败", e);
            return CommonResult.fail("BATCH_PROCESS_ERROR", "批量处理失败");
        }
    }

    @GetMapping("/supported-provinces")
    public CommonResult<List<String>> getSupportedProvinces() {
        // 返回支持的省份列表
        return CommonResult.success(Arrays.asList("110000", "310000"));
    }
}
