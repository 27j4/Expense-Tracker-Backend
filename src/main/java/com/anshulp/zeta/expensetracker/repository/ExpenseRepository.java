package com.anshulp.zeta.expensetracker.repository;

import com.anshulp.zeta.expensetracker.entity.Expense;
import com.anshulp.zeta.expensetracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByUser(User user);
}
