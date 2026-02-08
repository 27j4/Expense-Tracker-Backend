package com.anshulp.zeta.expensetracker.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
public class ExpenseRequestDto {
    private BigDecimal amount;
    private String category;
}