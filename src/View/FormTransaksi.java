package View;

import Config.Koneksi;
import com.toedter.calendar.JDateChooser; 
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FormTransaksi extends JDialog {

    private JDateChooser dateChooser; 
    private JComboBox<String> cmbKategori;
    private JTextField txtKeterangan;
    private JTextField txtNominal;
    
    private String tipeTransaksi; 
    private boolean isEditMode = false;
    private int idTransaksi = 0;
    public boolean isDataSaved = false;

    // Constructor tambah
    public FormTransaksi(Frame parent, String tipe) {
        super(parent, "Input " + tipe, true);
        this.tipeTransaksi = tipe;
        initComponents();
        loadKategori(); 
        dateChooser.setDate(new Date());
    }

    // Constructor edit
    public FormTransaksi(Frame parent, String tipe, int id, String tgl, String ket, double nom, String kat) {
        super(parent, "Edit " + tipe, true);
        this.tipeTransaksi = tipe;
        this.isEditMode = true;
        this.idTransaksi = id;
        
        initComponents();
        loadKategori();
        
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd").parse(tgl);
            dateChooser.setDate(date);
        } catch (Exception e) {
            dateChooser.setDate(new Date());
        }
        
        txtKeterangan.setText(ket);
        txtNominal.setText(String.format("%.0f", nom)); 
        cmbKategori.setSelectedItem(kat);
    }

    private void initComponents() {
        setSize(400, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        //header
        JLabel lblTitle = new JLabel((isEditMode ? "Edit " : "Tambah ") + tipeTransaksi);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(new Color(86, 125, 97)); 
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setBorder(new EmptyBorder(20, 0, 10, 0));
        add(lblTitle, BorderLayout.NORTH);

        //input
        JPanel pnlInput = new JPanel(new GridLayout(8, 1, 5, 5));
        pnlInput.setBorder(new EmptyBorder(10, 40, 20, 40));
        pnlInput.setBackground(Color.WHITE);

        //tgl
        pnlInput.add(new JLabel("Tanggal"));
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd"); 
        pnlInput.add(dateChooser);

        //kategori
        pnlInput.add(new JLabel("Kategori"));
        cmbKategori = new JComboBox<>();
        pnlInput.add(cmbKategori);

        //Keterangan
        pnlInput.add(new JLabel("Keterangan"));
        txtKeterangan = new JTextField();
        pnlInput.add(txtKeterangan);

        //Nominal
        pnlInput.add(new JLabel("Nominal (Rp)"));
        txtNominal = new JTextField();
        pnlInput.add(txtNominal);

        add(pnlInput, BorderLayout.CENTER);

        //tombol simpan
        Color pastelSage = new Color(168, 213, 186); 
        RoundedButton btnSave = new RoundedButton("SIMPAN", pastelSage, 30); 
        
        btnSave.setForeground(Color.BLACK); 
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSave.setPreferredSize(new Dimension(120, 45));
        btnSave.addActionListener(e -> simpanData());
        
        JPanel pnlBtn = new JPanel();
        pnlBtn.setBackground(Color.WHITE);
        pnlBtn.setBorder(new EmptyBorder(0,0,20,0));
        pnlBtn.add(btnSave);
        
        add(pnlBtn, BorderLayout.SOUTH);
    }

    private void loadKategori() {
        try (Connection conn = Koneksi.configDB()) {
            String sql = "SELECT nama_kategori FROM kategori WHERE tipe = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tipeTransaksi);
            ResultSet rs = ps.executeQuery();
            
            cmbKategori.removeAllItems();
            while(rs.next()) cmbKategori.addItem(rs.getString("nama_kategori"));
            
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void simpanData() {
        if (dateChooser.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal tidak boleh kosong!");
            return;
        }
        if (txtNominal.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nominal harus diisi!");
            return;
        }

        try (Connection conn = Koneksi.configDB()) {
            String katName = (String) cmbKategori.getSelectedItem();
            int idKat = 1; 
            
            try {
                PreparedStatement psKat = conn.prepareStatement("SELECT id_kategori FROM kategori WHERE nama_kategori = ?");
                psKat.setString(1, katName);
                ResultSet rsKat = psKat.executeQuery();
                if (rsKat.next()) idKat = rsKat.getInt("id_kategori");
            } catch (Exception e) {}

            String table = tipeTransaksi.equalsIgnoreCase("PEMASUKAN") ? "pemasukan" : "pengeluaran";
            String colId = tipeTransaksi.equalsIgnoreCase("PEMASUKAN") ? "id_pemasukan" : "id_pengeluaran";
            
            String sql;
            if (isEditMode) {
                sql = "UPDATE " + table + " SET tanggal=?, total=?, kategori_id=?, deskripsi=? WHERE " + colId + "=?";
            } else {
                sql = "INSERT INTO " + table + " (tanggal, total, kategori_id, deskripsi) VALUES (?, ?, ?, ?)";
            }

            PreparedStatement ps = conn.prepareStatement(sql);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            String tglStr = sdf.format(dateChooser.getDate());
            
            ps.setString(1, tglStr);
            ps.setDouble(2, Double.parseDouble(txtNominal.getText()));
            ps.setInt(3, idKat);
            ps.setString(4, txtKeterangan.getText());
            
            if (isEditMode) ps.setInt(5, idTransaksi);

            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(this, "Berhasil Disimpan!");
            isDataSaved = true;
            dispose(); 
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }

    class RoundedButton extends JButton {
        private Color bgColor;
        private int radius;

        public RoundedButton(String text, Color bgColor, int radius) {
            super(text);
            this.bgColor = bgColor;
            this.radius = radius;
            setContentAreaFilled(false); 
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
           
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            
           
            super.paintComponent(g);
        }
    }
}