package com.rubikstack.sis.insurance3.adapter.service.converter;

import com.rubikstack.sis.insurance3.adapter.domain.dto.*;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import org.springframework.stereotype.Component;

@Component
public class ShanghaiDataConverter extends AbstractMedicalDataConverter<Object> {

    @Override
    public ShanghaiPreSettlementRequest convertToPreSettlement(HisRequestDTO request) {
        validateRequiredFields(request);

        ShanghaiPreSettlementRequest shanghaiRequest = new ShanghaiPreSettlementRequest();
        fillCommonData(request, shanghaiRequest);



        // 上海医保特有的转换逻辑
//        shanghaiRequest.setYlzh(request.getHospitalCode());
//        shanghaiRequest.setJzkh(request.getPatientId());
//        shanghaiRequest.setZfy(request.getTotalAmount().toString());
//        shanghaiRequest.setMzfje(calculateMedicalAmount(request).toString());

        // 项目明细转换
//        beijingRequest.setMxItems(convertMedicalItems(request.getMedicalItems()));

        return shanghaiRequest;
    }

    @Override
    public ShanghaiSettlementRequest convertToSettlement(HisRequestDTO request) {
        validateRequiredFields(request);

        ShanghaiSettlementRequest settlementRequest = new ShanghaiSettlementRequest();
        fillCommonData(request, settlementRequest);

        // 结算特有的字段
        settlementRequest.setDdbh(request.getHisOrderNo());
//        settlementRequest.setJsje(request.getTotalAmount().toString());

        return settlementRequest;
    }

    @Override
    public ShanghaiCancelRequest convertToCancel(HisRequestDTO request) {
        ShanghaiCancelRequest cancelRequest = new ShanghaiCancelRequest();
        fillCommonData(request, cancelRequest);

//        cancelRequest.setYybh(request.getHospitalCode());
        cancelRequest.setFsdd(request.getHisOrderNo());
        cancelRequest.setQxyy((String) request.getExtendParams().get("cancelReason"));

        return cancelRequest;
    }

    @Override
    public MedicalResponseVO convertToStandardResponse(Object originalResponse) {
        if (originalResponse instanceof ShanghaiMedicalResponse) {
            ShanghaiMedicalResponse response = (ShanghaiMedicalResponse) originalResponse;

            MedicalResponseVO standardResponse = new MedicalResponseVO();
            standardResponse.setSuccess("1".equals(response.getReturnCode()));
            standardResponse.setCode(response.getReturnCode());
            standardResponse.setMessage(response.getReturnMsg());
            standardResponse.setMedicalSerialNo(response.getYlsh());

//            if (response.getBxje() != null) {
//                standardResponse.setReimbursementAmount(new BigDecimal(response.getBxje()));
//            }
//            if (response.getGrzf() != null) {
//                standardResponse.setPersonalPayment(new BigDecimal(response.getGrzf()));
//            }

            standardResponse.setOriginalData(response);
            return standardResponse;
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
