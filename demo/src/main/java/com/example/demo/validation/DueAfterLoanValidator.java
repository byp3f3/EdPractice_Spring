package com.example.demo.validation;

import com.example.demo.entity.Loan;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class DueAfterLoanValidator implements ConstraintValidator<DueAfterLoan, Loan> {
    @Override
    public boolean isValid(Loan loan, ConstraintValidatorContext context) {
        if (loan == null) return true;
        if (loan.getLoanDate() == null || loan.getDueDate() == null) return true;
        return loan.getDueDate().isAfter(loan.getLoanDate());
    }
}


