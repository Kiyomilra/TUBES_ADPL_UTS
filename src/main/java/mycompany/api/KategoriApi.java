/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mycompany.api;

/**
 *
 * @author FARHAN
 */
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.ArrayList;
import java.util.List;
import mycompany.api.ApiClient;
import mycompany.Interface.KategoriInterface;
import mycompany.model.Kategori;

public class KategoriApi implements KategoriInterface {

    private final ObjectMapper mapper = new ObjectMapper();

    // Mengambil seluruh kategori dari Backend
    @Override
    public List<Kategori> ambilSemua() throws Exception {

        String json = ApiClient.get("/kategori");

        JsonNode data = mapper.readTree(json);
        List<Kategori> daftar = new ArrayList<>();

        for (JsonNode item : data) {
            daftar.add(new Kategori(
                    item.get("id").asInt(),
                    item.get("namaKategori").asText(),
                    item.path("deskripsi").isNull()
                    ? null
                    : item.path("deskripsi").asText()
            ));
        }

        return daftar;
    }

    // Menambahkan kategori
    @Override
    public void simpan(Kategori k) throws Exception {

        ObjectNode data = mapper.createObjectNode();
        data.put("namaKategori", k.getNamaKategori().trim());

        if (k.getDeskripsi() == null) {
            data.putNull("deskripsi");
        } else {
            data.put("deskripsi", k.getDeskripsi());
        }

        String json = mapper.writeValueAsString(data);

        ApiClient.post("/kategori", json);
    }

    // Mengubah kategori
    @Override
    public void ubah(Kategori k) throws Exception {

        ObjectNode data = mapper.createObjectNode();
        data.put("namaKategori", k.getNamaKategori().trim());

        if (k.getDeskripsi() == null) {
            data.putNull("deskripsi");
        } else {
            data.put("deskripsi", k.getDeskripsi());
        }

        String json = mapper.writeValueAsString(data);

        ApiClient.put("/kategori/" + k.getId(), json);
    }

    // Menghapus kategori
    @Override
    public void hapus(int id) throws Exception {

        ApiClient.delete("/kategori/" + id);
    }
}
