package com.FinControll.financecontrol.dto;

import com.FinControll.financecontrol.enums.TransactionType;

import java.math.BigDecimal;

public class CategorySummaryResponseDTO {

    private Long categoryId;
    private String categoryName;
    private TransactionType type;
    private BigDecimal total;

    public CategorySummaryResponseDTO() {
    }

    public CategorySummaryResponseDTO(Long categoryId, String categoryName, TransactionType type, BigDecimal total) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.type = type;
        this.total = total;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getTotal() {
        return total;
    }
}