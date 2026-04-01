package com.FinControll.financecontrol.dto;

import java.math.BigDecimal;

public class MonthlySummaryResponseDTO {

    private Long userId;
    private int month;
    private int year;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private long transactionCount;

    public MonthlySummaryResponseDTO() {
    }

    public MonthlySummaryResponseDTO(Long userId, int month, int year,
                                     BigDecimal totalIncome, BigDecimal totalExpense,
                                     BigDecimal balance, long transactionCount) {
        this.userId = userId;
        this.month = month;
        this.year = year;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.balance = balance;
        this.transactionCount = transactionCount;
    }

    public Long getUserId() {
        return userId;
    }

    public int getMonth() {
        return month;
    }

    public int getYear() {
        return year;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public long getTransactionCount() {
        return transactionCount;
    }
}
