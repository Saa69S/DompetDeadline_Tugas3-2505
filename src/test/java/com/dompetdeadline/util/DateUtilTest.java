package com.dompetdeadline.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DateUtilTest {

    @Test
    void parseDisplayAcceptsValidDate() {
        assertEquals("2026-11-28", DateUtil.toDatabase("28-11-2026"));
    }

    @Test
    void parseDisplayRejectsImpossibleDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DateUtil.parseDisplay("31-02-2026")
        );
    }

    @Test
    void toDisplayConvertsIsoDateToDisplayFormat() {
        assertEquals("28-11-2026", DateUtil.toDisplay("2026-11-28"));
    }
}
