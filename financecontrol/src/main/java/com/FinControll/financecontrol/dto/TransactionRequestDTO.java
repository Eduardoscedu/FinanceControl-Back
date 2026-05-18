package com.FinControll.financecontrol.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionRequestDTO {

    @NotBlank(message = "Descrição é obrigatória")
    @Size(max = 150, message = "Descrição deve ter no máximo 150 caracteres")
    private String description;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", inclusive = true, message = "Valor deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "Valor inválido")
    private BigDecimal amount;

    @NotNull(message = "Data da transação é obrigatória")
    private LocalDate transactionDate;

    @NotNull(message = "ID da categoria é obrigatório")
    private Long categoryId;

    public TransactionRequestDTO() {}

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}