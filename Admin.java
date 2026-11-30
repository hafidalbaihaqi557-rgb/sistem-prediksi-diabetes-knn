import java.util.List;

public class Admin extends User {
    private String idAdmin;

    public Admin(String idAdmin, String nama, String username, String password) {
        super(idAdmin, nama, username, password, "admin");
        this.idAdmin = idAdmin;
    }

    public void buatAkunUser(List<User> daftarUser, User userBaru) {
        daftarUser.add(userBaru);
    }

    public void kelolaDataPasien(List<Pasien> daftarPasien, Pasien pasienBaru) {
        daftarPasien.add(pasienBaru);
    }

    public void kelolaDataset(Dataset dataset, double[] recordBaru) {
        dataset.tambahDataset(recordBaru);
    }

    public LaporanPrediksi lihatLaporanPrediksi(LaporanPrediksi laporan) {
        return laporan.lihatLaporan();
    }

    public String getIdAdmin() { return idAdmin; }
}