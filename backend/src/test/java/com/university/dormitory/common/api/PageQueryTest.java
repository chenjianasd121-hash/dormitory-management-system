package com.university.dormitory.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PageQueryTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @ValueSource(longs = {10, 20, 50, 100})
    void acceptsSupportedSizes(long size) {
        PageQuery query = new PageQuery();
        query.setSize(size);
        assertThat(validator.validate(query)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(longs = {1, 8, 11, 99, 101})
    void rejectsUnsupportedSizes(long size) {
        PageQuery query = new PageQuery();
        query.setSize(size);
        assertThat(validator.validate(query)).isNotEmpty();
    }
}
