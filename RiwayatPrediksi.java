import java.util.List;

public class RiwayatPrediksi {
    private String idRiwayat;
    private String idPasien;
    private String tanggal;
    private String hasil;
    private double probabilitas;

    public RiwayatPrediksi(String idRiwayat, String idPasien, String tanggal, String hasil, double probabilitas) {
        this.idRiwayat = idRiwayat;
        this.idPasien = idPasien;
        this.tanggal = tanggal;
        this.hasil = hasil;
        this.probabilitas = probabilitas;
    }

    public void tambahRiwayat(List<RiwayatPrediksi> daftarRiwayat) {
        daftarRiwayat.add(this);
    }

    public List<RiwayatPrediksi> lihatRiwayat(List<RiwayatPrediksi> daftarRiwayat) {
        return daftarRiwayat;
    }

    public void hapusRiwayat(List<RiwayatPrediksi> daftarRiwayat) {
        daftarRiwayat.remove(this);
    }

    public String getIdRiwayat() { return idRiwayat; }
    public String getIdPasien() { return idPasien; }
    public String getTanggal() { return tanggal; }
    public String getHasil() { return hasil; }
    public double getProbabilitas() { return probabilitas; }
}