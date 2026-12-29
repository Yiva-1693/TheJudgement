package com.yiva.thejudgement.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RefundPolicyTest {
    @Test void allAttackModesRequireRealPlayerDamageWhenEnabled() {
        for (boolean direct : new boolean[]{true,false}) {
            assertTrue(RefundPolicy.qualifies(true,true,true,direct,true));
            assertFalse(RefundPolicy.qualifies(true,true,false,direct,true));
            assertFalse(RefundPolicy.qualifies(true,false,true,direct,true));
        }
    }
    @Test void preservesDefaultDirectMode() {
        assertTrue(RefundPolicy.qualifies(false,false,true,true,true));
        assertFalse(RefundPolicy.qualifies(false,true,true,false,true));
    }
}
