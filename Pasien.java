public class Pasien {
    private String idPasien;
    private String nik;
    private String nama;
    private String jenisKelamin;
    private int umur;
    private double gulaDarah;
    private String tekananDarah;
    private double indeksMassaTubuh;

    public Pasien(String idPasien, String nik, String nama, String jenisKelamin,
                  int umur, double gulaDarah, String tekananDarah, double indeksMassaTubuh) {
        this.idPasien = idPasien;
        this.nik = nik;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.umur = umur;
        this.gulaDarah = gulaDarah;
        this.tekananDarah = tekananDarah;
        this.indeksMassaTubuh = indeksMassaTubuh;
    }

    public void tambahData() {
        System.out.println("Data pasien " + nama + " (" + idPasien + ") disimpan.");
    }

    public void ubahData(String nama, String jenisKelamin, int umur,
                         double gulaDarah, String tekananDarah, double indeksMassaTubuh) {
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.umur = umur;
        this.gulaDarah = gulaDarah;
        this.tekananDarah = tekananDarah;
        this.indeksMassaTubuh = indeksMassaTubuh;
    }

    public void hapusData() {
        System.out.println("Data pasien " + idPasien + " dihapus.");
    }

    public Pasien getData() {
        return this;
    }

    public String getIdPasien() { return idPasien; }
    public String getNik() { return nik; }
    public String getNama() { return nama; }
    public String getJenisKelamin() { return jenisKelamin; }
    public int getUmur() { return umur; }
    public double getGulaDarah() { return gulaDarah; }
    public String getTekananDarah() { return tekananDarah; }
    public double getIndeksMassaTubuh() { return indeksMassaTubuh; }
}