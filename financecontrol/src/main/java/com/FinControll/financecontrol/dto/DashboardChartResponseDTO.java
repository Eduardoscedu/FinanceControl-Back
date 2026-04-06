package com.FinControll.financecontrol.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardChartResponseDTO {

    private List<MonthlyChartItemDTO> monthlyData;
    private List<CategoryChartItemDTO> categoryData;
    private List<TypeSourceChartItemDTO> incomeSourceData;

    public DashboardChartResponseDTO() {
    }

    public DashboardChartResponseDTO(List<MonthlyChartItemDTO> monthlyData,
                                     List<CategoryChartItemDTO> categoryData,
                                     List<TypeSourceChartItemDTO> incomeSourceData) {
        this.monthlyData = monthlyData;
        this.categoryData = categoryData;
        this.incomeSourceData = incomeSourceData;
    }

    public List<MonthlyChartItemDTO> getMonthlyData() {
        return monthlyData;
    }

    public List<CategoryChartItemDTO> getCategoryData() {
        return categoryData;
    }

    public List<TypeSourceChartItemDTO> getIncomeSourceData() {
        return incomeSourceData;
    }
}