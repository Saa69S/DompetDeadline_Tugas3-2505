package com.dompetdeadline.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FormatTest {

    @Test
    void rupiahFormatsNumberUsingIndonesianGrouping() {
        assertEquals("Rp1.234.567", Format.rupiah(1_234_567L));
    }

    @Test
    void rupiahFormatsZero() {
        assertEquals("Rp0", Format.rupiah(0L));
    }
}
