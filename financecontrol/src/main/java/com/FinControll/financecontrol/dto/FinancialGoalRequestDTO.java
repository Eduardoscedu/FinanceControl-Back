package com.FinControll.financecontrol.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class FinancialGoalRequestDTO {

    @NotNull(message = "Percentual da meta é obrigatório")
    @DecimalMin(value = "1.00", message = "A meta deve ser de pelo menos 1%")
    @DecimalMax(value = "100.00", message = "A meta não pode passar de 100%")
    private BigDecimal percentage;

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }
}