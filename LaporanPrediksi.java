import java.util.List;

public class LaporanPrediksi {
    private String idLaporan;
    private String periode;
    private String tanggalGenerate;
    private int totalData;
    private int jumlahPrediksiPositif;
    private int jumlahPrediksiNegatif;

    public LaporanPrediksi(String idLaporan, String periode, String tanggalGenerate) {
        this.idLaporan = idLaporan;
        this.periode = periode;
        this.tanggalGenerate = tanggalGenerate;
    }

    public void generateLaporan(List<RiwayatPrediksi> daftarRiwayat) {
        this.totalData = daftarRiwayat.size();
        this.jumlahPrediksiPositif = 0;
        this.jumlahPrediksiNegatif = 0;
        for (RiwayatPrediksi r : daftarRiwayat) {
            if ("Positif".equalsIgnoreCase(r.getHasil())) {
                this.jumlahPrediksiPositif++;
            } else {
                this.jumlahPrediksiNegatif++;
            }
        }
    }

    public LaporanPrediksi lihatLaporan() { return this; }
    public String cetakLaporan() { return "Laporan " + idLaporan + " siap dicetak."; }

    public String getIdLaporan() { return idLaporan; }
    public String getPeriode() { return periode; }
    public String getTanggalGenerate() { return tanggalGenerate; }
    public int getTotalData() { return totalData; }
    public int getJumlahPrediksiPositif() { return jumlahPrediksiPositif; }
    public int getJumlahPrediksiNegatif() { return jumlahPrediksiNegatif; }
}