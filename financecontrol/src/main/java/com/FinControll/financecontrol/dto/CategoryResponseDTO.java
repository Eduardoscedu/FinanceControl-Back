package com.FinControll.financecontrol.dto;

import com.FinControll.financecontrol.enums.TransactionType;

public class CategoryResponseDTO {

    private Long id;
    private String name;
    private TransactionType type;

    public CategoryResponseDTO() {
    }

    public CategoryResponseDTO(Long id, String name, TransactionType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TransactionType getType() {
        return type;
    }
}