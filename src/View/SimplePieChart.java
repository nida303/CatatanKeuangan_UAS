package View;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.Map;
import javax.swing.*;

public class SimplePieChart extends JPanel {
    private Map<String, Double> data;
    
    // warna chart
    private Color[] colors = {
        new Color(86, 125, 97),   
        new Color(143, 188, 143), 
        new Color(233, 150, 122), 
        new Color(244, 164, 96),  
        new Color(119, 136, 153), 
        new Color(100, 100, 100)  
    };

    public SimplePieChart(Map<String, Double> data) {
        this.data = data;
        setPreferredSize(new Dimension(300, 300));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Cek jika data kosong
        if (data == null || data.isEmpty()) {
            g.setColor(Color.GRAY);
            g.setFont(new Font("SansSerif", Font.ITALIC, 14));
            String msg = "Belum ada data";
            FontMetrics fm = g.getFontMetrics();
            int msgW = fm.stringWidth(msg);
            g.drawString(msg, (getWidth() - msgW) / 2, getHeight() / 2);
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double total = 0;
        for (Double val : data.values()) total += val;

        double currentAngle = 90;
        int width = getWidth();
        int height = getHeight();
        int diameter = Math.min(width, height) - 40;
        int x = (width - diameter) / 2;
        int y = (height - diameter) / 2;
        
        int radius = diameter / 2;
        int centerX = x + radius;
        int centerY = y + radius;

        int i = 0;

        // Gambar setiap irisan
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double value = entry.getValue();
            double angle = (value / total) * 360;

            // Gambar Irisan
            g2d.setColor(colors[i % colors.length]);
            g2d.fill(new Arc2D.Double(x, y, diameter, diameter, currentAngle, angle, Arc2D.PIE));
            
            // hitung posisi teks
            double midAngle = currentAngle + (angle / 2);
            double midAngleRad = Math.toRadians(midAngle);
            int textRadius = (int) (radius * 0.75); 

            int textX = centerX + (int) (textRadius * Math.cos(midAngleRad));
            int textY = centerY - (int) (textRadius * Math.sin(midAngleRad));

            
            if (angle > 10) {
                double persen = (value / total) * 100;
                String namaKategori = entry.getKey(); 
                
                String label = String.format("%s %.0f%%", namaKategori, persen);

                g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
                g2d.setColor(Color.WHITE);
                
                FontMetrics fm = g2d.getFontMetrics();
                int textW = fm.stringWidth(label);
                
             
                g2d.drawString(label, textX - (textW / 2), textY + 5);
            }

            currentAngle += angle;
            i++;
        }
        
       
        g2d.setColor(Color.WHITE);
        int innerDiameter = diameter / 2;
        int innerX = x + (diameter - innerDiameter) / 2;
        int innerY = y + (diameter - innerDiameter) / 2;
        g2d.fillOval(innerX, innerY, innerDiameter, innerDiameter);
    }
}