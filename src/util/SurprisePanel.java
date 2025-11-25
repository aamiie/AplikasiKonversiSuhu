package util;

import javax.swing.*;
import java.awt.*;
import java.util.Random;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SurprisePanel extends JPanel {
    
    private final Random rand = new Random(); // Tidak terpakai, tapi dibiarkan
    private String teks;
    private Timer ambientTimer; 
    
    // --- Warna Baru: Lebih Kalem dan Netral ---
    // Soft Dark Grey-Blue, lembut dan mudah dibaca pada latar belakang pastel
    private final Color TEXT_COLOR = new Color(90, 105, 120); 
    
    private Color currentBackgroundColor = Color.BLACK;
    private float hue = 0.0f; // Untuk transisi warna menggunakan HSB
    private final int TIMER_DELAY = 100; // Interval lambat (100ms)

    public SurprisePanel() {
        this.teks = "Tunggu data suhu...";
        setPreferredSize(new Dimension(1500, 600));
        setBackground(Color.BLACK);
        currentBackgroundColor = getBackground();
    }

    /**
     * Mengatur suhu dan menampilkan pesan yang sesuai dengan nada yang tenang dan informatif.
     * @param suhuCelcius Nilai suhu dalam Celcius
     */
    public void setSuhu(double suhuCelcius) {
        if (suhuCelcius <= -50) {
            this.teks = "Suhu sangat ekstrem (<-50°C). Data ini mungkin tidak valid.";
        } else if (suhuCelcius <= -20) {
            this.teks = "Sangat Dingin (-50°C s/d -20°C). Pastikan semua sistem terlindungi.";
        } else if (suhuCelcius <= 0) {
            this.teks = "Titik Beku (0°C). Perlu pemantauan ketat.";
        } else if (suhuCelcius <= 10) {
            this.teks = "Suhu Rendah (0°C s/d 10°C). Kondisi stabil dan sejuk.";
        } else if (suhuCelcius <= 25) {
            this.teks = "Suhu Ideal (10°C s/d 25°C). Semua sistem berfungsi optimal.";
        } else if (suhuCelcius <= 35) {
            this.teks = "Hangat (25°C s/d 35°C). Perhatikan ventilasi dan pendinginan.";
        } else if (suhuCelcius <= 60) {
            this.teks = "Peringatan: Suhu Mulai Meningkat (35°C s/d 60°C). Diperlukan perhatian.";
        } else if (suhuCelcius <= 100) {
            this.teks = "Kritis: Suhu Tinggi (60°C s/d 100°C). Lakukan langkah pendinginan segera!";
        } else {
            this.teks = "Bahaya! Melebihi batas aman (>100°C). Kegagalan sistem mungkin terjadi.";
        }
        
        // Mulai efek ambient setiap kali suhu diupdate
        startAmbientEffect();
    }

    /**
     * Memulai timer untuk transisi warna latar belakang yang lembut (ambient effect).
     */
    private void startAmbientEffect() {
        if (ambientTimer != null && ambientTimer.isRunning()) {
            ambientTimer.stop();
        }
        
        // Atur warna awal untuk transisi
        hue = 0.0f; 
        
        ambientTimer = new Timer(TIMER_DELAY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Transisi warna HSB sangat lambat
                hue += 0.005f; 
                if (hue > 1.0f) {
                    hue = 0.0f;
                }
                
                // Ciptakan warna pastel yang lembut dan terus berubah
                // Saturasi rendah (0.12f) dan brightness tinggi (0.95f)
                currentBackgroundColor = Color.getHSBColor(hue, 0.12f, 0.95f); 
                setBackground(currentBackgroundColor);
                
                repaint();
            }
        });
        
        ambientTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        drawAmbientBackground(g2d); 
        drawTextWithCalmEffects(g2d); 
    }
    
    /**
     * Menggambar latar belakang dengan gradasi halus.
     */
    private void drawAmbientBackground(Graphics2D g2d) {
        // Dapatkan warna yang sedikit lebih gelap dari warna latar belakang saat ini
        Color darkerColor = currentBackgroundColor.darker(); 
        
        // Buat gradasi vertikal dari warna saat ini ke warna yang lebih gelap untuk kedalaman halus
        GradientPaint gp = new GradientPaint(
            0, 0, currentBackgroundColor, 
            0, getHeight(), darkerColor);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }
    
    /**
     * Menggambar teks dengan font yang lebih jelas dan shadow yang halus.
     */
    private void drawTextWithCalmEffects(Graphics2D g2d) {
        // Font lebih tebal dan besar untuk keterbacaan yang baik
        Font calmFont = new Font("Arial", Font.BOLD, 32); 
        g2d.setFont(calmFont);
        
        Color textColor = TEXT_COLOR; // Warna teks yang tenang
        g2d.setColor(textColor);
        
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(teks);
        
        // Posisi teks di tengah
        int x = (getWidth() - textWidth) / 2;
        int y = getHeight() / 2 + fm.getAscent() / 2;
        
        // Shadow halus untuk membuat teks lebih menonjol
        g2d.setColor(currentBackgroundColor.darker().darker()); // Shadow
        g2d.drawString(teks, x + 2, y + 2);
        
        g2d.setColor(textColor); // Teks utama
        g2d.drawString(teks, x, y);
    }
}