import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class MayinTarlasi {
    static int BOYUT = 10;
    static int MAYIN_SAYISI = 15;
    static JButton[][] butonlar = new JButton[BOYUT][BOYUT];
    static boolean[][] mayinlar = new boolean[BOYUT][BOYUT];
    static boolean[][] bayrakli = new boolean[BOYUT][BOYUT];
    static int acilanKutuSayisi = 0;
    static JFrame pencere;
    static JLabel durumEtiketi;

    public static void main(String[] args) {
        oyunuBaslat();
    }

    public static void oyunuBaslat() {
        pencere = new JFrame("Mayın Tarlası Pro");
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.setLayout(new BorderLayout(10, 10));
        pencere.getContentPane().setBackground(new Color(240, 240, 240));

        // --- ÜST PANEL ---
        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        ustPanel.setBackground(new Color(50, 50, 50));

        durumEtiketi = new JLabel("Mayın: " + MAYIN_SAYISI + " 🚩");
        durumEtiketi.setForeground(Color.WHITE);
        durumEtiketi.setFont(new Font("Arial", Font.BOLD, 18));

        JButton resetBtn = new JButton("Yeni Oyun 😃");
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> {
            pencere.dispose();
            sifirla();
            oyunuBaslat();
        });

        ustPanel.add(durumEtiketi);
        ustPanel.add(resetBtn);
        pencere.add(ustPanel, BorderLayout.NORTH);

        // --- OYUN ALANI ---
        JPanel oyunPaneli = new JPanel(new GridLayout(BOYUT, BOYUT, 2, 2));
        oyunPaneli.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        oyunPaneli.setBackground(new Color(180, 180, 180));

        Random rand = new Random();
        int sayac = 0;
        while (sayac < MAYIN_SAYISI) {
            int r = rand.nextInt(BOYUT);
            int c = rand.nextInt(BOYUT);
            if (!mayinlar[r][c]) {
                mayinlar[r][c] = true;
                sayac++;
            }
        }

        for (int i = 0; i < BOYUT; i++) {
            for (int j = 0; j < BOYUT; j++) {
                final int r = i;
                final int c = j;
                butonlar[i][j] = new JButton();
                butonlar[i][j].setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
                butonlar[i][j].setBackground(new Color(220, 220, 220));
                butonlar[i][j].setBorder(new LineBorder(Color.GRAY));
                butonlar[i][j].setFocusPainted(false);

                butonlar[i][j].addMouseListener(new MouseAdapter() {
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            if (butonlar[r][c].isEnabled()) {
                                if (!bayrakli[r][c]) {
                                    butonlar[r][c].setText("🚩");
                                    butonlar[r][c].setForeground(Color.RED);
                                    bayrakli[r][c] = true;
                                } else {
                                    butonlar[r][c].setText("");
                                    bayrakli[r][c] = false;
                                }
                            }
                        } else {
                            kutuAcmaIslemi(r, c);
                        }
                    }
                });
                oyunPaneli.add(butonlar[i][j]);
            }
        }

        pencere.add(oyunPaneli, BorderLayout.CENTER);
        pencere.setSize(500, 550);
        pencere.setLocationRelativeTo(null);
        pencere.setVisible(true);
    }

    public static void kutuAcmaIslemi(int r, int c) {
        if (r < 0 || r >= BOYUT || c < 0 || c >= BOYUT || !butonlar[r][c].isEnabled() || bayrakli[r][c]) return;

        if (mayinlar[r][c]) {
            oyunBitti(false);
            return;
        }

        int mSayisi = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int nr = r + i, nc = c + j;
                if (nr >= 0 && nr < BOYUT && nc >= 0 && nc < BOYUT && mayinlar[nr][nc]) mSayisi++;
            }
        }

        butonlar[r][c].setEnabled(false);
        butonlar[r][c].setBackground(Color.WHITE);
        acilanKutuSayisi++;

        if (mSayisi > 0) {
            butonlar[r][c].setText(String.valueOf(mSayisi));
            // Renk Şöleni
            if (mSayisi == 1) butonlar[r][c].setForeground(new Color(0, 100, 255));
            else if (mSayisi == 2) butonlar[r][c].setForeground(new Color(0, 150, 0));
            else if (mSayisi == 3) butonlar[r][c].setForeground(Color.RED);
            else if (mSayisi == 4) butonlar[r][c].setForeground(new Color(128, 0, 128));
        } else {
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    kutuAcmaIslemi(r + i, c + j);
                }
            }
        }

        if (acilanKutuSayisi == (BOYUT * BOYUT) - MAYIN_SAYISI) oyunBitti(true);
    }

    public static void oyunBitti(boolean kazandi) {
        for (int i = 0; i < BOYUT; i++) {
            for (int j = 0; j < BOYUT; j++) {
                if (mayinlar[i][j]) {
                    butonlar[i][j].setText("💣");
                    butonlar[i][j].setBackground(new Color(255, 200, 200));
                }
                butonlar[i][j].setEnabled(false);
            }
        }
        JOptionPane.showMessageDialog(null, kazandi ? "KRAL SENSİN! 🏆" : "GÜM! 💥 Elendin.");
    }

    public static void sifirla() {
        mayinlar = new boolean[BOYUT][BOYUT];
        bayrakli = new boolean[BOYUT][BOYUT];
        acilanKutuSayisi = 0;
    }
}