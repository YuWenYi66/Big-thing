package com.zhao.validation;

import com.zhao.anno.State;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class StateValidation implements ConstraintValidator<State,String> {
    /**
     *
     * @param value
     * @param context
     *
     * @return
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 校验规则
        if (value == null){
            return false;
        }

        if (value.equals("已发布") || value.equals("草稿")){
            return true;
        }
        return false;
    }
}
