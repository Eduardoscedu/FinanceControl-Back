package com.FinControll.financecontrol.dto;

import com.FinControll.financecontrol.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CategoryRequestDTO {

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
    private String name;

    @NotNull(message = "Tipo é obrigatório")
    private TransactionType type;

    public CategoryRequestDTO() {
    }

    public String getName() {
        return name;
    }

    public TransactionType getType() {
        return type;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }
}