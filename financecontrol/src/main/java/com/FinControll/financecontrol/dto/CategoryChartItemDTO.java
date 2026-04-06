package com.FinControll.financecontrol.dto;

import java.math.BigDecimal;

public class CategoryChartItemDTO {

    private String label;
    private BigDecimal value;

    public CategoryChartItemDTO() {
    }

    public CategoryChartItemDTO(String label, BigDecimal value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getValue() {
        return value;
    }
}