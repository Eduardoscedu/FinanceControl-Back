package com.FinControll.financecontrol.dto;

import java.math.BigDecimal;

public class FinancialGoalResponseDTO {

    private BigDecimal percentage;

    public FinancialGoalResponseDTO() {
    }

    public FinancialGoalResponseDTO(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }
}