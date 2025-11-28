package com.rubikstack.sis.insurance3.adapter.service.converter;

import com.rubikstack.sis.insurance3.adapter.domain.dto.*;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

import static com.fasterxml.jackson.core.io.NumberInput.parseBigDecimal;

@Component
public class BeijingDataConverter extends AbstractMedicalDataConverter<Object> {

    @Override
    public BeijingPreSettlementRequest convertToPreSettlement(HisRequestDTO request) {
        validateRequiredFields(request);

        BeijingPreSettlementRequest beijingRequest = new BeijingPreSettlementRequest();
        fillCommonData(request, beijingRequest);

        // 北京医保特有的转换逻辑
//        beijingRequest.setYlzh(request.getHospitalCode());
//        beijingRequest.setJzkh(request.getPatientId());
//        beijingRequest.setZfy(request.getTotalAmount().toString());
//        beijingRequest.setMzfje(calculateMedicalAmount(request).toString());

        // 项目明细转换
//        beijingRequest.setMxItems(convertMedicalItems(request.getMedicalItems()));

        return beijingRequest;
    }

    @Override
    public BeijingSettlementRequest convertToSettlement(HisRequestDTO request) {
        validateRequiredFields(request);

        BeijingSettlementRequest settlementRequest = new BeijingSettlementRequest();
        fillCommonData(request, settlementRequest);

        // 结算特有的字段
        settlementRequest.setDdbh(request.getHisOrderNo());
//        settlementRequest.setJsje(request.getTotalAmount().toString());

        return settlementRequest;
    }

    @Override
    public BeijingCancelRequest convertToCancel(HisRequestDTO request) {
        BeijingCancelRequest cancelRequest = new BeijingCancelRequest();
        fillCommonData(request, cancelRequest);

//        cancelRequest.setYybh(request.getHospitalCode());
        cancelRequest.setFsdd(request.getHisOrderNo());
        cancelRequest.setQxyy((String) request.getExtendParams().get("cancelReason"));

        return cancelRequest;
    }

    @Override
    public MedicalResponseVO convertToStandardResponse(Object originalResponse) {
        if (originalResponse instanceof BeijingMedicalResponse) {
            BeijingMedicalResponse response = (BeijingMedicalResponse) originalResponse;

            if ("0000".equals(response.getReturnCode())) {
                // 成功响应
                MedicalResponseVO standardResponse = MedicalResponseVO.success(response.getYlsh());
//                standardResponse.setReimbursementAmount(parseBigDecimal(response.getBxje()));
//                standardResponse.setPersonalPayment(parseBigDecimal(response.getGrzf()));
                standardResponse.setOriginalData(response);
                return standardResponse;
            } else {
                // 失败响应
                return MedicalResponseVO.fail(response.getReturnCode(), response.getReturnMsg()).withOriginalData(response);
            }
        }
        throw new MedicalInsuranceException("响应类型不匹配");
    }

//    private List<BeijingMedicalItem> convertMedicalItems(List<MedicalItem> items) {
//        return items.stream().map(item -> {
//            BeijingMedicalItem beijingItem = new BeijingMedicalItem();
//            beijingItem.setXmbm(item.getItemCode());
//            beijingItem.setXmmc(item.getItemName());
//            beijingItem.setDj(item.getUnitPrice().toString());
//            beijingItem.setSl(item.getQuantity().toString());
//            return beijingItem;
//        }).collect(Collectors.toList());
//    }

//    private BigDecimal calculateMedicalAmount(HisRequestDTO request) {
//        // 计算医保金额的业务逻辑
//        return request.getMedicalAmount();
//    }
}
