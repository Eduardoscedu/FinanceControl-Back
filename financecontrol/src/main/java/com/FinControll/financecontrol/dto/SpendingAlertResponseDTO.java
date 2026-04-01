package com.FinControll.financecontrol.dto;

import java.math.BigDecimal;

public class SpendingAlertResponseDTO {

    private Long categoryId;
    private String categoryName;
    private BigDecimal currentAmount;
    private BigDecimal averageLastThreeMonths;
    private BigDecimal percentageAboveAverage;
    private String message;

    public SpendingAlertResponseDTO() {
    }

    public SpendingAlertResponseDTO(Long categoryId, String categoryName,
                                    BigDecimal currentAmount,
                                    BigDecimal averageLastThreeMonths,
                                    BigDecimal percentageAboveAverage,
                                    String message) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.currentAmount = currentAmount;
        this.averageLastThreeMonths = averageLastThreeMonths;
        this.percentageAboveAverage = percentageAboveAverage;
        this.message = message;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }

    public BigDecimal getAverageLastThreeMonths() {
        return averageLastThreeMonths;
    }

    public BigDecimal getPercentageAboveAverage() {
        return percentageAboveAverage;
    }

    public String getMessage() {
        return message;
    }
}