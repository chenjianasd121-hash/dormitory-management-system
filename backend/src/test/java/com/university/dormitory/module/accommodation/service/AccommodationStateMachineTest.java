package com.university.dormitory.module.accommodation.service;

import static org.assertj.core.api.Assertions.*;

import com.university.dormitory.common.error.BusinessException;
import com.university.dormitory.module.accommodation.enums.AccommodationApplicationType;
import org.junit.jupiter.api.Test;

class AccommodationStateMachineTest {
    @Test void checkInNeedsNoActiveRecord() {
        assertThatThrownBy(() -> AccommodationStateMachine.validateSubmission(AccommodationApplicationType.CHECK_IN, true))
                .isInstanceOf(BusinessException.class);
        assertThatCode(() -> AccommodationStateMachine.validateSubmission(AccommodationApplicationType.CHECK_IN, false))
                .doesNotThrowAnyException();
    }

    @Test void transferAndCheckoutNeedActiveRecord() {
        assertThatThrownBy(() -> AccommodationStateMachine.validateSubmission(AccommodationApplicationType.TRANSFER, false))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> AccommodationStateMachine.validateSubmission(AccommodationApplicationType.CHECK_OUT, false))
                .isInstanceOf(BusinessException.class);
    }

    @Test void onlySubmittedCanBeDecided() {
        assertThatCode(() -> AccommodationStateMachine.requireSubmitted("SUBMITTED")).doesNotThrowAnyException();
        assertThatThrownBy(() -> AccommodationStateMachine.requireSubmitted("APPROVED"))
                .isInstanceOf(BusinessException.class);
    }
}
