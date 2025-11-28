package com.rubikstack.sis.insurance3.infrastructure.repository;

import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalTransaction;

import java.util.Date;
import java.util.List;

public interface MedicalTransactionRepository {

    void save(MedicalTransaction transaction);

    void update(MedicalTransaction transaction);

    MedicalTransaction findByRequestId(String requestId);

    MedicalTransaction findByHisOrderNo(String hisOrderNo);

    List<MedicalTransaction> findByTimeRange(Date startTime, Date endTime, String patientTypeCode);

    List<MedicalTransaction> findByStatus(String status);
}