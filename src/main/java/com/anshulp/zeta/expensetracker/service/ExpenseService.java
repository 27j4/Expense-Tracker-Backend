package com.anshulp.zeta.expensetracker.service;

import com.anshulp.zeta.expensetracker.dto.request.ExpenseRequestDto;
import com.anshulp.zeta.expensetracker.dto.response.ExpenseResponseDto;
import com.anshulp.zeta.expensetracker.entity.Expense;
import com.anshulp.zeta.expensetracker.entity.User;
import com.anshulp.zeta.expensetracker.exception.UnauthorizedAccessException;
import com.anshulp.zeta.expensetracker.repository.ExpenseRepository;
import com.anshulp.zeta.expensetracker.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }

    private ExpenseResponseDto mapToDto(Expense expense) {

        return new ExpenseResponseDto(
                expense.getId(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getCategory());
    }

    public List<ExpenseResponseDto> getAllExpenses() {
        User user = getAuthenticatedUser();
        return expenseRepository.findByUser(user)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ExpenseResponseDto createExpense(ExpenseRequestDto dto) {
        if(dto.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        User user = getAuthenticatedUser();
        Expense expense = Expense.builder()
                        .amount(dto.getAmount()).category(dto.getCategory()).user(user).build();

        Expense savedExpense = expenseRepository.save(expense);
        return mapToDto(savedExpense);
    }

    @Transactional
    public ExpenseResponseDto updateExpense(Long id, ExpenseRequestDto dto) throws UnauthorizedAccessException {
        User user = getAuthenticatedUser();
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Unauthorized to access this expense");
        }

        // Single validation: If amount is provided, it must not be negative
        if (dto.getAmount() != null) {
            if (dto.getAmount().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Amount cannot be negative");
            }
            expense.setAmount(dto.getAmount());
        }

        if (dto.getCategory() != null && !dto.getCategory().isBlank()) {
            expense.setCategory(dto.getCategory());
        }

        return mapToDto(expenseRepository.save(expense));
    }

    @Transactional
    public void deleteExpense(Long expenseId) throws UnauthorizedAccessException {
        User user = getAuthenticatedUser();
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedAccessException("Unauthorized to delete this expense");
        }
        expenseRepository.delete(expense);
    }
}