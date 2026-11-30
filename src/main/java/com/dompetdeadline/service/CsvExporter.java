package com.dompetdeadline.service;

import com.dompetdeadline.model.Transaction;
import com.dompetdeadline.util.DateUtil;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class CsvExporter {
    private CsvExporter(){}
    private static String cell(String s){
        String v=s==null?"":s;
        return "\""+v.replace("\"","\"\"")+"\"";
    }
    
    public static void export(File file,List<Transaction> rows) throws IOException {
        try(Writer w=new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file),StandardCharsets.UTF_8))){
            w.write("\uFEFFTanggal,Kategori,Jenis,Jumlah,Tugas Terkait,Catatan\r\n");
            for(Transaction t:rows){
                w.write(cell(DateUtil.toDisplay(t.getDate()))+","+cell(t.getCategory())+","+
                    cell(t.getType())+","+t.getAmount()+","+cell(t.getTaskTitle())+","+
                    cell(t.getNote())+"\r\n");
            }
        }
    }
}
