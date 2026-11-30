package com.dompetdeadline.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class DateUtil {
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ofPattern("dd-MM-uuuu", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private DateUtil(){}
    public static LocalDate parseDisplay(String value) {
        try { return LocalDate.parse(value.trim(), INPUT); }
        catch(Exception ex){ throw new IllegalArgumentException("Tanggal tidak valid. Gunakan format DD-MM-YYYY, contoh 28-11-2026."); }
    }
    
    public static String toDatabase(String value){return parseDisplay(value).toString();}
    public static String toDisplay(String iso){return LocalDate.parse(iso).format(DISPLAY);}
    public static String today(){return LocalDate.now().format(DISPLAY);}
    public static String afterDays(int days){return LocalDate.now().plusDays(days).format(DISPLAY);}
    public static String displayForDashboard(String iso){
        LocalDate d=LocalDate.parse(iso);
        if(d.equals(LocalDate.now())) return "Hari ini";
        if(d.equals(LocalDate.now().plusDays(1))) return "Besok";
        return d.format(DateTimeFormatter.ofPattern("dd MMM uuuu",new Locale("id","ID")));
    }
}