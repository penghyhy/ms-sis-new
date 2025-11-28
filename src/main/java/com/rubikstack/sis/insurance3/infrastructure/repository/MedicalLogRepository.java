package com.rubikstack.sis.insurance3.infrastructure.repository;

import com.rubikstack.sis.insurance3.adapter.domain.entity.MedicalInterfaceLog;

import java.util.Date;
import java.util.List;

public interface MedicalLogRepository {

    void save(MedicalInterfaceLog interfaceLog);

    void update(MedicalInterfaceLog interfaceLog);

    MedicalInterfaceLog findByRequestId(String requestId);

    List<MedicalInterfaceLog> findByTimeRange(Date startTime, Date endTime, String patientTypeCode);

    int deleteBeforeDate(Date date);

    List<MedicalInterfaceLog> findByStatus(String status);
}
