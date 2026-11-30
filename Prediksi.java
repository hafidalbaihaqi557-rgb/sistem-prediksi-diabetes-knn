import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Prediksi {
    private String idPrediksi;
    private String idPasien;
    private String tanggalPrediksi;
    private String hasil;
    private double probabilitas;
    private String catatan;

    public Prediksi(String idPrediksi, String idPasien, String tanggalPrediksi) {
        this.idPrediksi = idPrediksi;
        this.idPasien = idPasien;
        this.tanggalPrediksi = tanggalPrediksi;
    }

    // Prinsip DRY: rumus Euclidean Distance ditulis satu kali agar reusable
    private double hitungEuclideanDistance(Pasien pasien, double[] recordLatih) {
        double sistolik = 120.0;
        try {
            sistolik = Double.parseDouble(pasien.getTekananDarah().split("/")[0].trim());
        } catch (Exception ignored) {}

        return Math.sqrt(
            Math.pow(pasien.getGulaDarah() - recordLatih[0], 2) +
            Math.pow(sistolik - recordLatih[1], 2) +
            Math.pow(pasien.getIndeksMassaTubuh() - recordLatih[2], 2) +
            Math.pow(pasien.getUmur() - recordLatih[3], 2)
        );
    }

    public void prosesPrediksi(Pasien pasien, Dataset dataset, int nilaiK) {
        List<double[]> daftarJarak = new ArrayList<>();
        for (double[] record : dataset.getDataLatih()) {
            daftarJarak.add(new double[]{hitungEuclideanDistance(pasien, record), record[4]});
        }
        daftarJarak.sort(Comparator.comparingDouble(a -> a[0]));

        int k = Math.max(1, Math.min(nilaiK, daftarJarak.size()));
        int positif = 0;
        for (int i = 0; i < k; i++) {
            if (daftarJarak.get(i)[1] == 1.0) positif++;
        }

        double rasio = (double) positif / k;
        if (rasio >= 0.5) {
            this.hasil = "Positif";
            this.probabilitas = Math.round(rasio * 100.0) / 100.0;
            this.catatan = "Risiko tinggi";
        } else {
            this.hasil = "Negatif";
            this.probabilitas = Math.round((1.0 - rasio) * 100.0) / 100.0;
            this.catatan = "Kondisi normal";
        }
    }

    public String getHasil() { return hasil; }
    public void simpan() { System.out.println("Prediksi " + idPrediksi + " tersimpan."); }

    public void setHasilManual(String hasil, double probabilitas, String catatan) {
        this.hasil = hasil;
        this.probabilitas = probabilitas;
        this.catatan = catatan;
    }

    public String getIdPrediksi() { return idPrediksi; }
    public String getIdPasien() { return idPasien; }
    public String getTanggalPrediksi() { return tanggalPrediksi; }
    public double getProbabilitas() { return probabilitas; }
    public String getCatatan() { return catatan; }
}