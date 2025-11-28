package com.rubikstack.sis.insurance3.adapter.domain.dto;

import lombok.Data;

@Data
public class MedicalItem {
    private String itemCode;
    private String itemName;
    private Integer quantity;
    private String dosageForm;
}