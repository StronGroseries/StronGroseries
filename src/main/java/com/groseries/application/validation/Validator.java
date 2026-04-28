package com.groseries.application.validation;

import com.groseries.domain.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;

public class Validator<T> {
    private final T instance;
    private final List<String> errors = new ArrayList<>();

    private Validator(T instance) {
        this.instance = instance;
    }

    public static <T> Validator<T> of(T instance) {
        return new Validator<>(instance);
    }

    public Validator<T> check(boolean condition, String errorMessage) {
        if (!condition) {
            errors.add(errorMessage);
        }
        return this;
    }

    public Validator<T> isNotNull(Object value, String fieldName) {
        if (value == null) {
            errors.add(fieldName + " no puede ser nulo");
        }
        return this;
    }

    public Validator<T> isNotEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            errors.add(fieldName + " no puede estar vacío");
        }
        return this;
    }

    public Validator<T> hasMaxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            errors.add(fieldName + " excede el máximo de " + maxLength + " caracteres");
        }
        return this;
    }

    public void validate() {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public List<String> getErrors() {
        return errors;
    }
}