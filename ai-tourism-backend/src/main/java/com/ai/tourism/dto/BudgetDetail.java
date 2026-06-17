package com.ai.tourism.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 预算明细DTO
 */
@Data
public class BudgetDetail {
    private BigDecimal transportation;  // 交通费用
    private BigDecimal accommodation;   // 住宿费用
    private BigDecimal food;            // 餐饮费用
    private BigDecimal tickets;         // 门票费用
    private BigDecimal shopping;        // 购物费用
    private BigDecimal other;           // 其他费用
    private BigDecimal total;           // 总预算
    
    public BudgetDetail() {
        this.transportation = BigDecimal.ZERO;
        this.accommodation = BigDecimal.ZERO;
        this.food = BigDecimal.ZERO;
        this.tickets = BigDecimal.ZERO;
        this.shopping = BigDecimal.ZERO;
        this.other = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
    }
    
    public void calculateTotal() {
        this.total = transportation.add(accommodation)
                .add(food).add(tickets)
                .add(shopping).add(other);
    }
}
