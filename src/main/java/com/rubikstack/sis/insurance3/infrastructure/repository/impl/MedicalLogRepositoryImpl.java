package com.rubikstack.sis.insurance3.infrastructure.repository.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalInterfaceLog;
import com.rubikstack.sis.insurance3.infrastructure.repository.MedicalLogRepository;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public class MedicalLogRepositoryImpl implements MedicalLogRepository {

//    @Autowired
//    private MedicalInterfaceLogMapper medicalInterfaceLogMapper;

    @Override
    public void save(MedicalInterfaceLog interfaceLog) {
//        medicalInterfaceLogMapper.insert(interfaceLog);
    }

    @Override
    public void update(MedicalInterfaceLog interfaceLog) {
//        medicalInterfaceLogMapper.updateById(interfaceLog);
    }

    @Override
    public MedicalInterfaceLog findByRequestId(String requestId) {
//        QueryWrapper<MedicalInterfaceLog> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("request_id", requestId);
//        return medicalInterfaceLogMapper.selectOne(queryWrapper);
        return null;
    }

    @Override
    public List<MedicalInterfaceLog> findByTimeRange(Date startTime, Date endTime, String patientTypeCode) {
//        QueryWrapper<MedicalInterfaceLog> queryWrapper = new QueryWrapper<>();
//        queryWrapper.ge("create_time", startTime);
//        queryWrapper.le("create_time", endTime);
//        if (StringUtils.isNotBlank(patientTypeCode)) {
//            queryWrapper.eq("province_code", patientTypeCode);
//        }
//        queryWrapper.orderByDesc("create_time");
//        return medicalInterfaceLogMapper.selectList(queryWrapper);
        return null;
    }

    @Override
    public int deleteBeforeDate(Date date) {
//        QueryWrapper<MedicalInterfaceLog> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lt("create_time", date);
//        return medicalInterfaceLogMapper.delete(queryWrapper);
        return 0;
    }

    @Override
    public List<MedicalInterfaceLog> findByStatus(String status) {
//        QueryWrapper<MedicalInterfaceLog> queryWrapper = new QueryWrapper<>();
//        queryWrapper.eq("status", status);
//        return medicalInterfaceLogMapper.selectList(queryWrapper);
        return null;
    }
}