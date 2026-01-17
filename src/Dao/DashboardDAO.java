package Dao;

import Config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class DashboardDAO {


    // bagian tabel transaksi
    public DefaultTableModel getTabelTransaksi(String tipe) {
        
        DefaultTableModel model = new DefaultTableModel();
        
       
        model.addColumn("ID");          
        model.addColumn("Tanggal");     
        model.addColumn("Kategori");    
        model.addColumn("Keterangan");  
        model.addColumn("Nominal");     

        
        String idCol = tipe.equalsIgnoreCase("pemasukan") ? "id_pemasukan" : "id_pengeluaran";
        
        // Query ambil data
        String sql = "SELECT t." + idCol + ", t.tanggal, k.nama_kategori, t.deskripsi, t.total " +
                     "FROM " + tipe + " t " +
                     "LEFT JOIN kategori k ON t.kategori_id = k.id_kategori " +
                     "ORDER BY t.tanggal DESC"; 

        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
             
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt(1), 
                    rs.getDate("tanggal"),
                    rs.getString("nama_kategori"), 
                    rs.getString("deskripsi"),
                    String.format("Rp %,.0f", rs.getDouble("total")) 
                });
            }
        } catch (SQLException e) {
            System.err.println("Error Tabel: " + e.getMessage());
        }
        return model;
    }

    // bagian data chart
    public Map<String, Double> getDataChart() {
        Map<String, Double> data = new HashMap<>();
        // Query ambil total pengeluaran per kategori untuk bulan ini
        String sql = "SELECT k.nama_kategori, SUM(p.total) as total " +
                     "FROM pengeluaran p " +
                     "JOIN kategori k ON p.kategori_id = k.id_kategori " +
                     "WHERE MONTH(p.tanggal) = MONTH(CURRENT_DATE()) " +
                     "AND YEAR(p.tanggal) = YEAR(CURRENT_DATE()) " +
                     "GROUP BY k.nama_kategori";

        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("nama_kategori"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error Chart: " + e.getMessage());
        }
        return data;
    }

    // bagian saldo
    public double getTotalPemasukanBulanIni() {
        double total = 0;
        String sql = "SELECT SUM(total) FROM pemasukan WHERE MONTH(tanggal) = ? AND YEAR(tanggal) = ?";

        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalDate now = LocalDate.now();
            ps.setInt(1, now.getMonthValue()); 
            ps.setInt(2, now.getYear());       
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble(1); 
        } catch (SQLException e) {
            System.err.println("Error Get Pemasukan: " + e.getMessage());
        }
        return total;
    }

    public double getTotalPengeluaranBulanIni() {
        double total = 0;
        String sql = "SELECT SUM(total) FROM pengeluaran WHERE MONTH(tanggal) = ? AND YEAR(tanggal) = ?";

        try (Connection conn = Koneksi.configDB();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            LocalDate now = LocalDate.now();
            ps.setInt(1, now.getMonthValue());
            ps.setInt(2, now.getYear());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) total = rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Error Get Pengeluaran: " + e.getMessage());
        }
        return total;
    }
    
    public double getSaldoSaatIni() {
        double totalMasuk = 0;
        double totalKeluar = 0;

        try (Connection conn = Koneksi.configDB()) {
            // Ambil Total Masuk
            try (PreparedStatement ps = conn.prepareStatement("SELECT SUM(total) FROM pemasukan")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalMasuk = rs.getDouble(1);
            }
            // Ambil Total Keluar
            try (PreparedStatement ps = conn.prepareStatement("SELECT SUM(total) FROM pengeluaran")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) totalKeluar = rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error Get Saldo: " + e.getMessage());
        }
        return totalMasuk - totalKeluar;
    }
}