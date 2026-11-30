package com.dompetdeadline.repository;

import com.dompetdeadline.model.*;
import java.sql.*;
import java.util.*;

public class FinanceRepository {
    public List<Category> getCategories(String type) throws SQLException {
        String sql="SELECT id,nama,jenis FROM kategori" + (type==null?"":" WHERE jenis=?") + " ORDER BY nama";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            if(type!=null) p.setString(1,type);
            try(ResultSet r=p.executeQuery()) {
                List<Category> out=new ArrayList<>();
                while(r.next()) out.add(new Category(r.getInt(1),r.getString(2),r.getString(3)));
                return out;
            }
        }
    }

    public void addCategory(String name,String type) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(
            "INSERT INTO kategori(nama,jenis) VALUES(?,?)")) {
            p.setString(1,name); p.setString(2,type); p.executeUpdate();
        }
    }

    public List<Task> getTasks(boolean activeOnly) throws SQLException {
        String sql="SELECT id,judul,mata_kuliah,tenggat,prioritas,selesai FROM tugas" +
            (activeOnly?" WHERE selesai=0":"") + " ORDER BY selesai,tenggat,id";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql);
            ResultSet r=p.executeQuery()) {
            List<Task> out=new ArrayList<>();
            while(r.next()) out.add(task(r));
            return out;
        }
    }

    private Task task(ResultSet r) throws SQLException {
        return new Task(r.getInt("id"),r.getString("judul"),r.getString("mata_kuliah"),
            r.getString("tenggat"),r.getString("prioritas"),r.getInt("selesai")==1);
    }

    public void saveTask(Integer id,String title,String course,String due,String priority,boolean completed) throws SQLException {
        String sql=id==null
            ?"INSERT INTO tugas(judul,mata_kuliah,tenggat,prioritas,selesai) VALUES(?,?,?,?,?)"
            :"UPDATE tugas SET judul=?,mata_kuliah=?,tenggat=?,prioritas=?,selesai=? WHERE id=?";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,title); p.setString(2,course); p.setString(3,due);
            p.setString(4,priority); p.setInt(5,completed?1:0);
            if(id!=null) p.setInt(6,id);
            p.executeUpdate();
        }
    }

    public void deleteTask(int id) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement("DELETE FROM tugas WHERE id=?")) {
            p.setInt(1,id); p.executeUpdate();
        }
    }

    public List<Transaction> getTransactions() throws SQLException {
        String sql="SELECT x.id,x.tanggal,x.jumlah,x.kategori_id,k.nama,x.jenis,x.tugas_id,"+
            "COALESCE(t.judul,''),COALESCE(x.catatan,'') FROM transaksi x "+
            "JOIN kategori k ON k.id=x.kategori_id LEFT JOIN tugas t ON t.id=x.tugas_id "+
            "ORDER BY x.tanggal DESC,x.id DESC";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            List<Transaction> out=new ArrayList<>();
            while(r.next()) {
                int raw=r.getInt(7); Integer taskId=r.wasNull()?null:raw;
                out.add(new Transaction(r.getInt(1),r.getString(2),r.getLong(3),r.getInt(4),
                    r.getString(5),r.getString(6),taskId,r.getString(8),r.getString(9)));
            }
            return out;
        }
    }

    public void saveTransaction(Integer id,String date,long amount,int categoryId,String type,Integer taskId,String note) throws SQLException {
        String sql=id==null
            ?"INSERT INTO transaksi(tanggal,jumlah,kategori_id,jenis,tugas_id,catatan) VALUES(?,?,?,?,?,?)"
            :"UPDATE transaksi SET tanggal=?,jumlah=?,kategori_id=?,jenis=?,tugas_id=?,catatan=? WHERE id=?";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,date); p.setLong(2,amount); p.setInt(3,categoryId); p.setString(4,type);
            if(taskId==null) p.setNull(5,Types.INTEGER); else p.setInt(5,taskId);
            p.setString(6,note); if(id!=null) p.setInt(7,id); p.executeUpdate();
        }
    }
    
    public void deleteTransaction(int id) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement("DELETE FROM transaksi WHERE id=?")) {
            p.setInt(1,id); p.executeUpdate();
        }
    }

    public long sum(String type,String month) throws SQLException {
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(
            "SELECT COALESCE(SUM(jumlah),0) FROM transaksi WHERE jenis=? AND substr(tanggal,1,7)=?")) {
            p.setString(1,type); p.setString(2,month);
            try(ResultSet r=p.executeQuery()){r.next(); return r.getLong(1);}
        }
    }
    
    public Map<String,Long> expensesByCategory(String month) throws SQLException {
        String sql="SELECT k.nama,COALESCE(SUM(x.jumlah),0) total FROM transaksi x "+
            "JOIN kategori k ON k.id=x.kategori_id WHERE x.jenis='Pengeluaran' "+
            "AND substr(x.tanggal,1,7)=? GROUP BY k.id,k.nama ORDER BY total DESC";
        Map<String,Long> out=new LinkedHashMap<>();
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setString(1,month);
            try(ResultSet r=p.executeQuery()){while(r.next())out.put(r.getString(1),r.getLong(2));}
        }
        return out;
    }

    public Map<Integer,Long> taskCosts() throws SQLException {
        Map<Integer,Long> out=new HashMap<>();
        String sql="SELECT tugas_id,SUM(jumlah) FROM transaksi WHERE jenis='Pengeluaran' "+
            "AND tugas_id IS NOT NULL GROUP BY tugas_id";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            while(r.next()) out.put(r.getInt(1),r.getLong(2));
        }
        return out;
    }
    
    public List<Task> upcomingTasks(int limit) throws SQLException {
        String sql="SELECT id,judul,mata_kuliah,tenggat,prioritas,selesai FROM tugas "+
            "WHERE selesai=0 ORDER BY CASE WHEN tenggat < date('now','localtime') THEN 0 ELSE 1 END,tenggat LIMIT ?";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql)) {
            p.setInt(1,limit);
            try(ResultSet r=p.executeQuery()){List<Task> out=new ArrayList<>();while(r.next())out.add(task(r));return out;}
        }
    }
    
    public List<Task> tasksDueWithin24Hours() throws SQLException {
        String sql="SELECT id,judul,mata_kuliah,tenggat,prioritas,selesai FROM tugas "+
            "WHERE selesai=0 AND tenggat>=date('now','localtime') "+
            "AND tenggat<=date('now','localtime','+1 day') ORDER BY tenggat";
        try(Connection c=Database.connect(); PreparedStatement p=c.prepareStatement(sql); ResultSet r=p.executeQuery()) {
            List<Task> out=new ArrayList<>(); while(r.next())out.add(task(r)); return out;
        }
    }
}