package Util;

import Config.Koneksi;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelExporter {

    public void exportToExcel() {
        // popup simpan file
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Simpan Laporan Keuangan");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel File (*.xlsx)", "xlsx"));
        
        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".xlsx")) {
                filePath += ".xlsx"; 
            }

            try (Workbook workbook = new XSSFWorkbook()) { 
                
                
                Sheet sheet = workbook.createSheet("Laporan Keuangan");

                
                Row headerRow = sheet.createRow(0);
                String[] columns = {"No", "Tanggal", "Tipe", "Kategori", "Deskripsi", "Nominal"};
                
             
                CellStyle headerStyle = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                headerStyle.setFont(font);
                headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                
                // Border untuk Header
                headerStyle.setBorderBottom(BorderStyle.THIN);
                headerStyle.setBorderTop(BorderStyle.THIN);
                headerStyle.setBorderRight(BorderStyle.THIN);
                headerStyle.setBorderLeft(BorderStyle.THIN);

                for (int i = 0; i < columns.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(columns[i]);
                    cell.setCellStyle(headerStyle);
                }

               
                Connection conn = Koneksi.configDB();
                Statement stmt = conn.createStatement();
                
                String sql = "SELECT p.tanggal, 'PEMASUKAN' as tipe, k.nama_kategori, p.deskripsi, p.total " +
                             "FROM pemasukan p LEFT JOIN kategori k ON p.kategori_id = k.id_kategori " +
                             "UNION ALL " +
                             "SELECT p.tanggal, 'PENGELUARAN' as tipe, k.nama_kategori, p.deskripsi, p.total " +
                             "FROM pengeluaran p LEFT JOIN kategori k ON p.kategori_id = k.id_kategori " +
                             "ORDER BY tanggal DESC";

                ResultSet rs = stmt.executeQuery(sql);
                int rowNum = 1;

                CellStyle dataStyle = workbook.createCellStyle();
                dataStyle.setBorderBottom(BorderStyle.THIN);
                dataStyle.setBorderTop(BorderStyle.THIN);
                dataStyle.setBorderRight(BorderStyle.THIN);
                dataStyle.setBorderLeft(BorderStyle.THIN);
                
                
                CellStyle currencyStyle = workbook.createCellStyle();
                currencyStyle.cloneStyleFrom(dataStyle);
                DataFormat format = workbook.createDataFormat();
                currencyStyle.setDataFormat(format.getFormat("#,##0.00"));

               
                while (rs.next()) {
                    Row row = sheet.createRow(rowNum++);
                    
                    createCell(row, 0, String.valueOf(rowNum - 1), dataStyle); 
                    createCell(row, 1, rs.getString("tanggal"), dataStyle);
                    createCell(row, 2, rs.getString("tipe"), dataStyle);
                    
                    
                    String kat = rs.getString("nama_kategori");
                    createCell(row, 3, (kat == null ? "-" : kat), dataStyle);
                    
                    createCell(row, 4, rs.getString("deskripsi"), dataStyle);
                    
                    
                    Cell cellNominal = row.createCell(5);
                    cellNominal.setCellValue(rs.getDouble("total"));
                    cellNominal.setCellStyle(currencyStyle);
                }

                for (int i = 0; i < columns.length; i++) {
                    sheet.autoSizeColumn(i);
                }

                try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                    workbook.write(fileOut);
                    JOptionPane.showMessageDialog(null, "Export Sukses!\nFile disimpan di: " + filePath);
                }

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Gagal Export: " + e.getMessage());
            }
        }
    }
    
    private void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}