package com.university.dormitory.module.auth.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RefreshTokenCodecTest {
    @Test void generatesHighEntropyTokensAndStableDigests() {
        RefreshTokenCodec codec = new RefreshTokenCodec();
        String first = codec.generate();
        String second = codec.generate();
        assertThat(first).hasSizeGreaterThanOrEqualTo(64).isNotEqualTo(second);
        assertThat(codec.hash(first)).hasSize(64).isEqualTo(codec.hash(first));
        assertThat(codec.hash(first)).isNotEqualTo(codec.hash(second));
    }
}
