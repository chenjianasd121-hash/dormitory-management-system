package com.university.dormitory.module.repair.service;

import static org.assertj.core.api.Assertions.*;

import com.university.dormitory.common.error.BusinessException;
import org.junit.jupiter.api.Test;

class RepairStateMachineTest {
    @Test void enforcesExpectedTransitionSource() {
        assertThatCode(() -> RepairStateMachine.require("PENDING", "PENDING")).doesNotThrowAnyException();
        assertThatThrownBy(() -> RepairStateMachine.require("COMPLETED", "PENDING"))
                .isInstanceOf(BusinessException.class);
    }

    @Test void completedOrderCannotBeCancelled() {
        assertThatThrownBy(() -> RepairStateMachine.requireCancellable("COMPLETED"))
                .isInstanceOf(BusinessException.class);
    }
}
