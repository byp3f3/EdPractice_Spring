package com.example.demo.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Target({ TYPE })
@Retention(RUNTIME)
@Constraint(validatedBy = DueAfterLoanValidator.class)
@Documented
public @interface DueAfterLoan {
    String message() default "dueDate must be after loanDate";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}


