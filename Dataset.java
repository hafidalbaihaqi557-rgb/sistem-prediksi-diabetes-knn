import java.util.ArrayList;
import java.util.List;

public class Dataset {
    private String idDataset;
    private String namaFile;
    private String sumber;
    private int jumlahData;
    private String tanggalUpdate;
    private List<double[]> dataLatih;

    public Dataset(String idDataset, String namaFile, String sumber, int jumlahData, String tanggalUpdate) {
        this.idDataset = idDataset;
        this.namaFile = namaFile;
        this.sumber = sumber;
        this.jumlahData = jumlahData;
        this.tanggalUpdate = tanggalUpdate;
        this.dataLatih = new ArrayList<>();

        // Sampel data latih UCI Repository sesuai tabel Figma Tugas 6
        // Format: [gulaDarah, tekananSistolik, imt, umur, kelasDiagnosis (1=Positif, 0=Negatif)]
        dataLatih.add(new double[]{148.0, 72.0, 33.6, 50.0, 1.0});
        dataLatih.add(new double[]{85.0, 66.0, 26.6, 31.0, 0.0});
        dataLatih.add(new double[]{183.0, 64.0, 23.3, 32.0, 1.0});
        dataLatih.add(new double[]{112.0, 80.0, 23.4, 38.0, 0.0});
        dataLatih.add(new double[]{165.0, 92.0, 29.0, 47.0, 1.0});
        dataLatih.add(new double[]{98.0, 70.0, 24.1, 29.0, 0.0});
    }

    public void tambahDataset(double[] recordBaru) {
        this.dataLatih.add(recordBaru);
        this.jumlahData++;
    }

    public Dataset lihatDataset() {
        return this;
    }

    public void hapusDataset(int index) {
        if (index >= 0 && index < dataLatih.size()) {
            this.dataLatih.remove(index);
            this.jumlahData--;
        }
    }

    public String getIdDataset() { return idDataset; }
    public String getNamaFile() { return namaFile; }
    public String getSumber() { return sumber; }
    public int getJumlahData() { return jumlahData; }
    public String getTanggalUpdate() { return tanggalUpdate; }
    public List<double[]> getDataLatih() { return dataLatih; }
}