package com.rubikstack.sis.insurance3.infrastructure.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;
import com.rubikstack.sis.insurance3.infrastructure.repository.MedicalTransactionRepository;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class MedicalTransactionRepositoryImpl implements MedicalTransactionRepository {

//    @Autowired
//    private MedicalTransactionMapper medicalTransactionMapper;

    @Override
    public void save(MedicalTransaction transaction) {
//        medicalTransactionMapper.insert(transaction);
    }

    @Override
    public void update(MedicalTransaction transaction) {
//        medicalTransactionMapper.updateById(transaction);
    }

    @Override
    public MedicalTransaction findByRequestId(String requestId) {
        QueryWrapper<MedicalTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("request_id", requestId);
//        return medicalTransactionMapper.selectOne(queryWrapper);
        return null;
    }

    @Override
    public MedicalTransaction findByHisOrderNo(String hisOrderNo) {
        QueryWrapper<MedicalTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("his_order_no", hisOrderNo);
//        return medicalTransactionMapper.selectOne(queryWrapper);
        return null;
    }



    @Override
    public List<MedicalTransaction> findByTimeRange(Date startTime, Date endTime, String patientTypeCode) {
        QueryWrapper<MedicalTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.ge("create_time", startTime);
        queryWrapper.le("create_time", endTime);
        if (StringUtils.isNotBlank(patientTypeCode)) {
            queryWrapper.eq("province_code", patientTypeCode);
        }
        queryWrapper.orderByDesc("create_time");
//        return medicalTransactionMapper.selectList(queryWrapper);
        return null;
    }

    @Override
    public List<MedicalTransaction> findByStatus(String status) {
        QueryWrapper<MedicalTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status);
//        return medicalTransactionMapper.selectList(queryWrapper);
        return null;
    }
}