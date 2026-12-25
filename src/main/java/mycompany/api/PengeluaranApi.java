/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mycompany.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import mycompany.Interface.PengeluaranInterface;
import mycompany.model.Pengeluaran;

public class PengeluaranApi implements PengeluaranInterface {

    private final ObjectMapper mapper = new ObjectMapper();

    // Mengambil seluruh data pengeluaran
    @Override
    public List<Pengeluaran> ambilSemua() throws Exception {

        String json = ApiClient.get("/pengeluaran");

        JsonNode data = mapper.readTree(json);
        List<Pengeluaran> daftar = new ArrayList<>();

        for (JsonNode item : data) {

            daftar.add(new Pengeluaran(
                    item.get("id").asInt(),
                    LocalDate.parse(item.get("tanggal").asText()),
                    item.get("deskripsi").asText(),
                    new BigDecimal(item.get("jumlah").asText()),
                    item.get("kategoriId").asInt(),
                    item.get("namaKategori").asText(),
                    item.get("metodePembayaran").asText()
            ));
        }

        return daftar;
    }

    // Menambahkan pengeluaran
    @Override
    public void simpan(Pengeluaran p) throws Exception {

        ObjectNode data = buatJson(p);

        String json = mapper.writeValueAsString(data);

        ApiClient.post("/pengeluaran", json);
    }

    // Mengubah pengeluaran
    @Override
    public void ubah(Pengeluaran p) throws Exception {

        ObjectNode data = buatJson(p);

        String json = mapper.writeValueAsString(data);

        ApiClient.put("/pengeluaran/" + p.getId(), json);
    }

    // Menghapus pengeluaran
    @Override
    public void hapus(int id) throws Exception {

        ApiClient.delete("/pengeluaran/" + id);
    }

    // Mengambil ringkasan pengeluaran
    @Override
    public Ringkasan ambilRingkasan() throws Exception {

        String json = ApiClient.get("/pengeluaran/ringkasan");

        JsonNode data = mapper.readTree(json);

        BigDecimal total = new BigDecimal(
                data.get("total").asText()
        );

        int jumlah = data.get("jumlah").asInt();

        return new Ringkasan(total, jumlah);
    }

    // Mengubah objek Pengeluaran menjadi JSON
    private ObjectNode buatJson(Pengeluaran p) {

        ObjectNode data = mapper.createObjectNode();

        data.put("tanggal", p.getTanggal().toString());
        data.put("deskripsi", p.getDeskripsi().trim());
        data.put("jumlah", p.getJumlah());
        data.put("kategoriId", p.getIdKategori());
        data.put("metodePembayaran", p.getMetodePembayaran());

        return data;
    }
}
