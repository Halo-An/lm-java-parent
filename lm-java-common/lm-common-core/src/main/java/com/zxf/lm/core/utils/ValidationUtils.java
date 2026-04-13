package com.zxf.lm.core.utils;

import org.springframework.util.CollectionUtils;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;

/**
 * @description: 验证参数
 * @author: LingFeng
 * @since: 2023/04/04 19:07
 */
public class ValidationUtils {


    private static Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    public static <T> void validate(T data) {
        Set<ConstraintViolation<T>> constraintViolations = validator.validate(data);
        if (CollectionUtils.isEmpty(constraintViolations)) {
            return;
        }

        String errorMsg = constraintViolations.iterator().next().getMessage();
        throw new IllegalArgumentException(errorMsg);
    }
}
