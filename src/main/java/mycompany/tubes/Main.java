package mycompany.tubes;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import mycompany.api.KategoriApi;

import mycompany.Interface.KategoriInterface;
import mycompany.Interface.PengeluaranInterface;
import mycompany.Interface.Implementasi.PengeluaranIMP;

import mycompany.db.Database;
import mycompany.db.KoneksiDatabase;

import mycompany.service.LayananKategori;
import mycompany.service.LayananPengeluaran;

import mycompany.controller.KategoriController;
import mycompany.controller.PengeluaranController;

import mycompany.view.MainFrame;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            try {

                // Koneksi database sementara untuk Pengeluaran
                Database koneksi = new KoneksiDatabase();

                // Kategori menggunakan REST API
                KategoriInterface rk = new KategoriApi();

                // Pengeluaran masih menggunakan JDBC
                PengeluaranInterface rp = new PengeluaranIMP(koneksi);

                // Membuat layanan
                LayananKategori lk = new LayananKategori(rk);
                LayananPengeluaran lp = new LayananPengeluaran(rp);

                // Membuat controller
                KategoriController ck = new KategoriController(lk);
                PengeluaranController cp = new PengeluaranController(lp);

                // Menampilkan aplikasi
                new MainFrame(cp, ck).setVisible(true);

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "Gagal menjalankan aplikasi",
                        JOptionPane.ERROR_MESSAGE
                );

                e.printStackTrace();
            }
        });
    }
}
