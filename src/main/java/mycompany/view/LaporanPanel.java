/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mycompany.view;

import mycompany.controller.PengeluaranController;
import mycompany.model.Pengeluaran;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LaporanPanel extends JPanel {

    private final PengeluaranController controller;

    private final JComboBox<String> bulan;
    private final JComboBox<Integer> tahun;

    private final JLabel totalLabel = new JLabel("Rp0");
    private final JLabel transaksiLabel = new JLabel("0");
    private final JLabel rataLabel = new JLabel("Rp0");

    private final DefaultTableModel model
            = new DefaultTableModel(
                    new Object[]{
                        "ID", "Tanggal", "Deskripsi",
                        "Jumlah", "Kategori", "Pembayaran"
                    }, 0
            ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);
    private final GrafikPanel grafik = new GrafikPanel();

    private List<Pengeluaran> dataLaporan = new ArrayList<>();

    private final String[] namaBulan = {
        "Januari", "Februari", "Maret", "April",
        "Mei", "Juni", "Juli", "Agustus",
        "September", "Oktober", "November", "Desember"
    };

    public LaporanPanel(PengeluaranController controller) {
        this.controller = controller;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));

        bulan = new JComboBox<>(namaBulan);

        tahun = new JComboBox<>();
        int tahunSekarang = LocalDate.now().getYear();

        for (int i = tahunSekarang - 5; i <= tahunSekarang + 1; i++) {
            tahun.addItem(i);
        }

        bulan.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        tahun.setSelectedItem(tahunSekarang);

        JButton tampilkan = new JButton("Tampilkan Laporan");

        atas.add(new JLabel("Bulan:"));
        atas.add(bulan);
        atas.add(new JLabel("Tahun:"));
        atas.add(tahun);
        atas.add(tampilkan);

        add(atas, BorderLayout.NORTH);

        JPanel isi = new JPanel(new BorderLayout(10, 10));

        JPanel ringkasan = new JPanel(new GridLayout(1, 3, 10, 10));

        ringkasan.add(buatKartu("Total Pengeluaran", totalLabel));
        ringkasan.add(buatKartu("Jumlah Transaksi", transaksiLabel));
        ringkasan.add(buatKartu("Rata-rata Pengeluaran", rataLabel));

        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.add(ringkasan, BorderLayout.NORTH);

        grafik.setPreferredSize(new Dimension(700, 190));
        grafik.setBorder(BorderFactory.createTitledBorder(
                "Grafik Pengeluaran Harian"
        ));

        tengah.add(grafik, BorderLayout.CENTER);

        isi.add(tengah, BorderLayout.NORTH);

        tabel.setRowHeight(25);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(isi, BorderLayout.CENTER);

        tampilkan.addActionListener(e -> muatLaporan());

        muatLaporan();
    }

    private JPanel buatKartu(String judul, JLabel nilai) {
        JPanel kartu = new JPanel(new BorderLayout(5, 10));

        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel labelJudul = new JLabel(judul);
        labelJudul.setFont(new Font("Arial", Font.PLAIN, 13));

        nilai.setFont(new Font("Arial", Font.BOLD, 18));

        kartu.add(labelJudul, BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);

        return kartu;
    }

    public void muatLaporan() {
        try {
            int nomorBulan = bulan.getSelectedIndex() + 1;
            int tahunDipilih = (int) tahun.getSelectedItem();

            YearMonth periode = YearMonth.of(
                    tahunDipilih, nomorBulan
            );

            LocalDate awal = periode.atDay(1);
            LocalDate akhir = periode.atEndOfMonth();

            dataLaporan.clear();
            model.setRowCount(0);

            BigDecimal total = BigDecimal.ZERO;

            for (Pengeluaran p : controller.tampilkan()) {

                if (!p.getTanggal().isBefore(awal)
                        && !p.getTanggal().isAfter(akhir)) {

                    dataLaporan.add(p);
                    total = total.add(p.getJumlah());

                    model.addRow(new Object[]{
                        p.getId(),
                        p.getTanggal(),
                        p.getDeskripsi(),
                        p.getJumlah(),
                        p.getNamaKategori(),
                        p.getMetodePembayaran()
                    });
                }
            }

            int jumlah = dataLaporan.size();

            BigDecimal rata = jumlah == 0
                    ? BigDecimal.ZERO
                    : total.divide(
                            BigDecimal.valueOf(jumlah),
                            2,
                            java.math.RoundingMode.HALF_UP
                    );

            totalLabel.setText(formatRupiah(total));
            transaksiLabel.setText(String.valueOf(jumlah));
            rataLabel.setText(formatRupiah(rata));

            grafik.setData(dataLaporan, periode.lengthOfMonth());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat laporan: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatRupiah(BigDecimal nilai) {
        NumberFormat format = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );

        return format.format(nilai);
    }

    private class GrafikPanel extends JPanel {

        private List<Pengeluaran> data = new ArrayList<>();
        private int jumlahHari = 31;

        public void setData(List<Pengeluaran> data, int jumlahHari) {
            this.data = new ArrayList<>(data);
            this.jumlahHari = jumlahHari;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D grafik = (Graphics2D) g;
            grafik.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int kiri = 45;
            int bawah = getHeight() - 30;
            int tinggi = getHeight() - 65;
            int lebar = getWidth() - 65;

            BigDecimal[] jumlahHarian = new BigDecimal[jumlahHari];

            for (int i = 0; i < jumlahHari; i++) {
                jumlahHarian[i] = BigDecimal.ZERO;
            }

            for (Pengeluaran p : data) {
                int hari = p.getTanggal().getDayOfMonth() - 1;

                jumlahHarian[hari] = jumlahHarian[hari].add(
                        p.getJumlah()
                );
            }

            BigDecimal maksimum = BigDecimal.ZERO;

            for (BigDecimal nilai : jumlahHarian) {
                if (nilai.compareTo(maksimum) > 0) {
                    maksimum = nilai;
                }
            }

            if (maksimum.compareTo(BigDecimal.ZERO) == 0) {
                maksimum = BigDecimal.ONE;
            }

            grafik.setColor(Color.GRAY);
            grafik.drawLine(kiri, 15, kiri, bawah);
            grafik.drawLine(kiri, bawah, kiri + lebar, bawah);

            int jarak = Math.max(2, lebar / jumlahHari);
            int lebarBatang = Math.max(2, jarak - 3);

            for (int i = 0; i < jumlahHari; i++) {
                int tinggiBatang = jumlahHarian[i]
                        .multiply(BigDecimal.valueOf(tinggi))
                        .divide(maksimum, 0,
                                java.math.RoundingMode.HALF_UP)
                        .intValue();

                int x = kiri + (i * jarak);
                int y = bawah - tinggiBatang;

                grafik.setColor(new Color(70, 130, 180));
                grafik.fillRect(
                        x, y, lebarBatang,
                        Math.max(0, tinggiBatang)
                );

                if (i % 5 == 0 || i == jumlahHari - 1) {
                    grafik.setColor(Color.DARK_GRAY);
                    grafik.drawString(
                            String.valueOf(i + 1),
                            x, bawah + 15
                    );
                }
            }
        }
    }
}
