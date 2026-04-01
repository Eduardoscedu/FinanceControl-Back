package com.FinControll.financecontrol.dto;

import java.math.BigDecimal;

public class SavingSuggestionResponseDTO {

    private Long categoryId;
    private String categoryName;
    private BigDecimal totalAmount;
    private String message;

    public SavingSuggestionResponseDTO() {
    }

    public SavingSuggestionResponseDTO(Long categoryId, String categoryName, BigDecimal totalAmount, String message) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.totalAmount = totalAmount;
        this.message = message;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getMessage() {
        return message;
    }
}