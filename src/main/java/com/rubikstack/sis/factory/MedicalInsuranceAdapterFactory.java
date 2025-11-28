//package com.rubikstack.sis.factory;
//
//import com.rubikstack.sis.service.MedicalInsuranceService;
//
//import java.util.HashMap;
//import java.util.Map;
//
//// 适配器工厂
//public class MedicalInsuranceAdapterFactory {
//    private static Map<String, MedicalInsuranceService> adapterMap = new HashMap<>();
//
//    static {
//        // 注册所有省市适配器
//        adapterMap.put("110000", new BeijingMedicalInsuranceAdapter()); // 北京
//        adapterMap.put("310000", new ShanghaiMedicalInsuranceAdapter()); // 上海
//        adapterMap.put("440100", new GuangzhouMedicalInsuranceAdapter()); // 广州
//        adapterMap.put("510100", new ChengduMedicalInsuranceAdapter());  // 成都
//        // ... 其他省市
//    }
//
//    public static MedicalInsuranceService getAdapter(String patientTypeCode) {
//        MedicalInsuranceService adapter = adapterMap.get(patientTypeCode);
//        if (adapter == null) {
//            throw new IllegalArgumentException("不支持的省市编码: " + patientTypeCode);
//        }
//        return adapter;
//    }
//
//}
