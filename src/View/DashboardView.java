package View;

import Dao.DashboardDAO;
import Model.RoundedPanel;
import Config.Koneksi;
import Util.ExcelExporter; 

import java.awt.*;
import java.sql.Connection;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;



public class DashboardView extends JFrame {

    // Warna Tema Utama
    Color colorMain = new Color(245, 245, 245); 
    Color colorText = new Color(50, 50, 50);

    // Palet Warna Pastel untuk Tombol
    Color pastelGreen = new Color(168, 213, 186); // button tambah
    Color pastelRed   = new Color(255, 179, 186); // button hapus
    Color pastelOrange= new Color(255, 223, 186); // button edit
    Color pastelGray  = new Color(224, 224, 224); // button refresh
    Color pastelBlue  = new Color(186, 225, 255); // button export

    // Komponen UI
    private JLabel lblTotalPemasukan, lblTotalPengeluaran, lblSaldo;
    private JTabbedPane tabbedPane;
    private JTable tableMasuk, tableKeluar;
    private JPanel chartContainer; 
    
    private DashboardDAO dashboardDAO;

    public DashboardView() {
        dashboardDAO = new DashboardDAO(); 
        
        setTitle("Financial Planner");
        setSize(1150, 750); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(colorMain);


        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setBackground(colorMain);
        
        // header tengah
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER)); 
        headerPanel.setBackground(colorMain);
        
        JLabel title = new JLabel("Dashboard Keuangan");
        title.setFont(new Font("SansSerif", Font.BOLD, 28)); 
        title.setForeground(colorText);
        title.setBorder(new EmptyBorder(20, 0, 10, 0));
        
        headerPanel.add(title);
        topContainer.add(headerPanel, BorderLayout.NORTH);

        // kartu saldo
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        cardsPanel.setBackground(colorMain);
        cardsPanel.setBorder(new EmptyBorder(10, 30, 20, 30)); 
        cardsPanel.setPreferredSize(new Dimension(800, 130)); 

        lblTotalPemasukan = new JLabel("Rp 0");
        lblTotalPengeluaran = new JLabel("Rp 0");
        lblSaldo = new JLabel("Rp 0");

        cardsPanel.add(createCard("Pemasukan", lblTotalPemasukan, new Color(220, 240, 225)));
        cardsPanel.add(createCard("Pengeluaran", lblTotalPengeluaran, new Color(255, 230, 230)));
        cardsPanel.add(createCard("Saldo", lblSaldo, Color.WHITE));
        
        topContainer.add(cardsPanel, BorderLayout.CENTER); 
        add(topContainer, BorderLayout.NORTH);

        // chart dan tabel
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 20, 0)); 
        splitPanel.setBackground(colorMain);
        splitPanel.setBorder(new EmptyBorder(0, 30, 30, 30));

        // chart
        RoundedPanel chartPanel = new RoundedPanel(20, Color.WHITE);
        chartPanel.setLayout(new BorderLayout());
        
        JLabel lblChartTitle = new JLabel("Pengeluaran per kategori bulan ini", SwingConstants.CENTER);
        lblChartTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblChartTitle.setBorder(new EmptyBorder(15,0,0,0));
        chartPanel.add(lblChartTitle, BorderLayout.NORTH);
        
        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setOpaque(false);
        chartPanel.add(chartContainer, BorderLayout.CENTER);
        
        splitPanel.add(chartPanel);

        // tabel
        RoundedPanel tablePanel = new RoundedPanel(20, Color.WHITE);
        tablePanel.setLayout(new BorderLayout());
        tablePanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // button atas
        JPanel toolbarTop = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        toolbarTop.setBackground(Color.WHITE);
        
        // mengatur radius button
        JButton btnRefresh = new RoundedButton("Refresh", pastelGray, 20);
        JButton btnDelete  = new RoundedButton("Hapus", pastelRed, 20);
        JButton btnEdit    = new RoundedButton("Edit", pastelOrange, 20);
        JButton btnAdd     = new RoundedButton("+ Tambah", pastelGreen, 20);

        toolbarTop.add(btnRefresh);
        toolbarTop.add(btnDelete);
        toolbarTop.add(btnEdit);
        toolbarTop.add(Box.createHorizontalStrut(10)); 
        toolbarTop.add(btnAdd);
        
        tablePanel.add(toolbarTop, BorderLayout.NORTH);

        // tabel dengan tab
        tabbedPane = new JTabbedPane();
        tableMasuk = new JTable();
        tableKeluar = new JTable();
        
        styleTable(tableMasuk);
        styleTable(tableKeluar);
        
        tabbedPane.addTab("Pemasukan", new JScrollPane(tableMasuk));
        tabbedPane.addTab("Pengeluaran", new JScrollPane(tableKeluar));
        
        tablePanel.add(tabbedPane, BorderLayout.CENTER);

        //tombol bawah export
        JPanel panelBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBottom.setBackground(Color.WHITE);
        panelBottom.setBorder(new EmptyBorder(10, 0, 0, 0)); 
        
        JButton btnExport = new RoundedButton("Export to Excel", pastelBlue, 20);
        
        panelBottom.add(btnExport);
        tablePanel.add(panelBottom, BorderLayout.SOUTH);
        
        // Masukkan Panel Kanan ke Split
        splitPanel.add(tablePanel);
        add(splitPanel, BorderLayout.CENTER);

        // logika tombol export
        btnExport.addActionListener(e -> {
            try {
                ExcelExporter exporter = new ExcelExporter();
                exporter.exportToExcel();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Gagal Export: " + ex.getMessage());
            }
        });

        // refresh
        btnRefresh.addActionListener(e -> refreshAll());

        // hapus data
        btnDelete.addActionListener(e -> {
            int tabIdx = tabbedPane.getSelectedIndex();
            JTable table = (tabIdx == 0) ? tableMasuk : tableKeluar;
            String tblDb = (tabIdx == 0) ? "pemasukan" : "pengeluaran";
            String colId = (tabIdx == 0) ? "id_pemasukan" : "id_pengeluaran";
            
            int row = table.getSelectedRow();
            if (row != -1) {
                 if (JOptionPane.showConfirmDialog(this, "Hapus data ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    try (Connection conn = Koneksi.configDB()) {
                        String id = table.getModel().getValueAt(row, 0).toString();
                        conn.createStatement().executeUpdate("DELETE FROM " + tblDb + " WHERE " + colId + "=" + id);
                        refreshAll();
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus.");
            }
        });

        //edit data
        btnEdit.addActionListener(e -> {
            int tabIdx = tabbedPane.getSelectedIndex();
            JTable table = (tabIdx == 0) ? tableMasuk : tableKeluar;
            String tipe = (tabIdx == 0) ? "PEMASUKAN" : "PENGELUARAN";
            
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris yang mau diedit!");
                return;
            }
            
            try {
                int id = Integer.parseInt(table.getModel().getValueAt(row, 0).toString());
                String tgl = table.getModel().getValueAt(row, 1).toString();
                String kat = table.getModel().getValueAt(row, 2).toString();
                String ket = table.getModel().getValueAt(row, 3).toString();
                String nomStr = table.getModel().getValueAt(row, 4).toString();
                
                double nominal = Double.parseDouble(nomStr.replaceAll("[^0-9]", ""));

                FormTransaksi form = new FormTransaksi(this, tipe, id, tgl, ket, nominal, kat);
                form.setVisible(true);
                if (form.isDataSaved) refreshAll();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

    //    tambah data
        btnAdd.addActionListener(e -> {
            String[] opts = {"PEMASUKAN", "PENGELUARAN"};
            int choice = JOptionPane.showOptionDialog(this, "Pilih Catatan Pengeluaran atau pemasukan?", "Tambah",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opts, opts[1]);
            
            if (choice != -1) {
                FormTransaksi form = new FormTransaksi(this, opts[choice]);
                form.setVisible(true);
                if (form.isDataSaved) refreshAll();
            }
        });

        refreshAll(); 
    }

    private void refreshAll() {
        NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        lblTotalPemasukan.setText(fmt.format(dashboardDAO.getTotalPemasukanBulanIni()));
        lblTotalPengeluaran.setText(fmt.format(dashboardDAO.getTotalPengeluaranBulanIni()));
        lblSaldo.setText(fmt.format(dashboardDAO.getSaldoSaatIni()));
        
        chartContainer.removeAll();
        Map<String, Double> dataChart = dashboardDAO.getDataChart();
        SimplePieChart pieChart = new SimplePieChart(dataChart); 
        chartContainer.add(pieChart, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
        
        tableMasuk.setModel(dashboardDAO.getTabelTransaksi("pemasukan"));
        tableKeluar.setModel(dashboardDAO.getTabelTransaksi("pengeluaran"));
        hideColumn(tableMasuk, 0);
        hideColumn(tableKeluar, 0);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(25);
        table.getTableHeader().setBackground(new Color(240,240,240));
    }
    
    private void hideColumn(JTable table, int index) {
        table.getColumnModel().getColumn(index).setMinWidth(0);
        table.getColumnModel().getColumn(index).setMaxWidth(0);
        table.getColumnModel().getColumn(index).setWidth(0);
    }
    
    private JPanel createCard(String title, JLabel lbl, Color bg) {
        RoundedPanel p = new RoundedPanel(15, bg);
        p.setLayout(new GridLayout(2,1));
        p.setBorder(new EmptyBorder(10,15,10,15));
        p.add(new JLabel(title));
        lbl.setFont(new Font("SansSerif", Font.BOLD, 18));
        p.add(lbl);
        return p;
    }

    // custome curve button
    class RoundedButton extends JButton {
        private Color bgColor;
        private int radius;

        public RoundedButton(String text, Color bgColor, int radius) {
            super(text);
            this.bgColor = bgColor;
            this.radius = radius;
            
            // Konfigurasi dasar
            setContentAreaFilled(false); 
            setFocusPainted(false);
            setBorderPainted(false);   
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setForeground(Color.BLACK); 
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardView().setVisible(true));
    }
}
