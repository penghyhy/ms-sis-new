package com.rubikstack.sis.insurance3.adapter.strategy.factory;

import com.rubikstack.sis.insurance3.adapter.strategy.MedicalInsuranceStrategy;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
/**
 * 医保策略工厂
 * 策略的工厂类，根据省份代码返回对应的策略。
 */

@Component
public class MedicalStrategyFactory {

    private final Map<String, MedicalInsuranceStrategy> strategyMap;

    @Autowired
    public MedicalStrategyFactory(List<MedicalInsuranceStrategy> strategies) {
        strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                        MedicalInsuranceStrategy::getPatientTypeCode,
                        Function.identity()
                ));
    }

    public MedicalInsuranceStrategy getStrategy(String patientTypeCode) {
        MedicalInsuranceStrategy strategy = strategyMap.get(patientTypeCode);
        if (strategy == null) {
            throw new MedicalInsuranceException("不支持的省份代码: " + patientTypeCode);
        }
        return strategy;
    }

    public List<String> getSupportedProvinces() {
        return new ArrayList<>(strategyMap.keySet());
    }
}
