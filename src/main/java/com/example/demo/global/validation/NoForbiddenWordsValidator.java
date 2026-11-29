package com.example.demo.global.validation;

import java.util.List;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class NoForbiddenWordsValidator implements ConstraintValidator<NoForbiddenWords, String> {

    // shortcut: 하드코딩된 목록. 운영에서 관리가 필요하면 DB나 설정 파일로 이동
    private static final List<String> FORBIDDEN = List.of("광고", "스팸");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // null 검사는 @NotBlank의 역할
        }
        return FORBIDDEN.stream().noneMatch(value::contains);
    }
}
