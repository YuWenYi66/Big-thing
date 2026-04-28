package com.zhao.anno;


import com.zhao.validation.StateValidation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

import static java.lang.annotation.ElementType.FIELD;

@Documented //元注解 表示注解文档化
@Target({FIELD}) //元注解 表示注解作用在字段上
@Retention(RetentionPolicy.RUNTIME) //元注解 表示注解保留在运行时
@Constraint(validatedBy = {StateValidation.class}) // 元注解 指定提供校验规则的类

public @interface State {
    // 提供校验失败后的提示信息
    String message() default "State参数的值只能是 -已发布- 或者 -草稿-";
    // 指定分组
    Class<?>[] groups() default {};
    // 指定负载
    Class<? extends Payload>[] payload() default {};

}
