package com.dompetdeadline.repository;

import java.nio.file.*;
import java.sql.*;

public final class Database {
    private static final Path DIR = Paths.get(System.getProperty("user.home"), ".dompetdeadline");
    private static final String URL = "jdbc:sqlite:" + DIR.resolve("dompetdeadline.db");
    private Database() {}

    public static Connection connect() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
            s.execute("PRAGMA busy_timeout=5000");
        }
        return c;
    }

    public static void initialize() throws Exception {
        Files.createDirectories(DIR);
        Class.forName("org.sqlite.JDBC");
        try (Connection c=connect(); Statement s=c.createStatement()) {
            s.executeUpdate("CREATE TABLE IF NOT EXISTS kategori (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT NOT NULL, jenis TEXT NOT NULL " +
                "CHECK(jenis IN ('Pemasukan','Pengeluaran')), UNIQUE(nama,jenis))");

            s.executeUpdate("CREATE TABLE IF NOT EXISTS tugas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, judul TEXT NOT NULL, mata_kuliah TEXT NOT NULL, " +
                "tenggat TEXT NOT NULL, prioritas TEXT NOT NULL CHECK(prioritas IN ('Tinggi','Sedang','Rendah')), " +
                "selesai INTEGER NOT NULL DEFAULT 0 CHECK(selesai IN (0,1)))");

            s.executeUpdate("CREATE TABLE IF NOT EXISTS transaksi (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, tanggal TEXT NOT NULL, jumlah INTEGER NOT NULL CHECK(jumlah>0), " +
                "kategori_id INTEGER NOT NULL, jenis TEXT NOT NULL CHECK(jenis IN ('Pemasukan','Pengeluaran')), " +
                "tugas_id INTEGER NULL, catatan TEXT NOT NULL DEFAULT '', " +
                "FOREIGN KEY(kategori_id) REFERENCES kategori(id), " +
                "FOREIGN KEY(tugas_id) REFERENCES tugas(id) ON DELETE SET NULL)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON transaksi(tanggal)");
            
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transaksi_tugas ON transaksi(tugas_id)");
            
            s.executeUpdate("INSERT OR IGNORE INTO kategori(nama,jenis) VALUES " +
                "('Uang saku','Pemasukan'),('Beasiswa','Pemasukan'),('Makanan','Pengeluaran')," +
                "('Transportasi','Pengeluaran'),('Keperluan kuliah','Pengeluaran')");
        }
    }
}
