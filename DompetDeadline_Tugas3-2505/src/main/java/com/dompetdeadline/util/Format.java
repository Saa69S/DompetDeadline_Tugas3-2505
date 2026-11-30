package com.dompetdeadline.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Format {
    private static final NumberFormat RUPIAH=NumberFormat.getNumberInstance(new Locale("id","ID"));
    private Format(){}
    public static String rupiah(long value){return "Rp"+RUPIAH.format(value);}
}
