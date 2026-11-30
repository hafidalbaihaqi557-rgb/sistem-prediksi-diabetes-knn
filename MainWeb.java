import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

public class MainWeb {
    private static final Admin akunAdmin = new Admin("A001", "Budi Santoso", "admin", "admin123");
    private static final List<User> daftarUser = new ArrayList<>();

    private static final Dataset datasetKNN = new Dataset("D001", "diabetes_dataset.csv", "UCI Repository", 768, "2025-08-20");
    private static final List<Pasien> daftarPasien = new ArrayList<>();
    private static final List<Prediksi> daftarPrediksi = new ArrayList<>();
    private static final List<RiwayatPrediksi> daftarRiwayat = new ArrayList<>();
    private static final Map<String, String> sesiAktif = new HashMap<>();

    static {
        // Akun default User/Pasien sesuai Object Diagram (Tugas 4)
        daftarUser.add(new User("U001", "Andi Pratama", "user", "user123", "user"));

        // Data awal pasien, prediksi & riwayat sesuai Figma (Tugas 6)
        daftarPasien.add(new Pasien("P001", "3175014508810002", "Siti Aminah", "Perempuan", 45, 160.0, "140/90", 27.5));
        daftarPasien.add(new Pasien("P002", "3175011205880005", "Budi Santoso", "Laki-laki", 38, 112.0, "120/80", 23.4));
        daftarPasien.add(new Pasien("P003", "3175016409740009", "Ratna Sari", "Perempuan", 52, 175.5, "145/95", 29.1));

        Prediksi p1 = new Prediksi("PR001", "P001", "2025-09-10");
        p1.setHasilManual("Positif", 0.87, "Risiko tinggi");
        daftarPrediksi.add(p1);

        Prediksi p2 = new Prediksi("PR002", "P002", "2025-09-11");
        p2.setHasilManual("Negatif", 0.82, "Kondisi normal");
        daftarPrediksi.add(p2);

        Prediksi p3 = new Prediksi("PR003", "P003", "2025-09-12");
        p3.setHasilManual("Positif", 0.82, "Risiko tinggi");
        daftarPrediksi.add(p3);

        daftarRiwayat.add(new RiwayatPrediksi("R001", "P001", "2025-09-10", "Positif", 0.87));
        daftarRiwayat.add(new RiwayatPrediksi("R002", "P002", "2025-09-11", "Negatif", 0.82));
        daftarRiwayat.add(new RiwayatPrediksi("R003", "P003", "2025-09-12", "Positif", 0.82));
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Halaman utama (index.html)
        server.createContext("/", exchange -> {
            byte[] html = Files.readAllBytes(Paths.get("index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html);
            }
        });

        // Endpoint Login (Admin & User/Pasien)
        server.createContext("/api/login", exchange -> {
            Map<String, String> form = parseForm(exchange);
            String username = form.getOrDefault("username", "").trim();
            String password = form.getOrDefault("password", "").trim();

            if (akunAdmin.login(username, password)) {
                String token = UUID.randomUUID().toString();
                sesiAktif.put(token, "admin");
                sendJson(exchange, 200, "{\"ok\":true,\"token\":\"" + token + "\",\"role\":\"admin\",\"nama\":\"" + esc(akunAdmin.getNama()) + "\"}");
                return;
            }

            for (User u : daftarUser) {
                if (u.login(username, password)) {
                    String token = UUID.randomUUID().toString();
                    sesiAktif.put(token, "user");
                    sendJson(exchange, 200, "{\"ok\":true,\"token\":\"" + token + "\",\"role\":\"user\",\"nama\":\"" + esc(u.getNama()) + "\"}");
                    return;
                }
            }

            sendJson(exchange, 401, "{\"ok\":false,\"message\":\"Username atau password salah!\"}");
        });

        // Endpoint Ambil Data Sistem
        server.createContext("/api/data", exchange -> {
            String role = getRoleFromHeader(exchange);
            if (role == null) {
                sendJson(exchange, 403, "{\"ok\":false,\"message\":\"Akses ditolak. Silakan login.\"}");
                return;
            }
            sendJson(exchange, 200, buildStateJson(role));
        });

        // Endpoint Admin Buat / Hapus Akun User
        server.createContext("/api/akun-user", exchange -> {
            String role = getRoleFromHeader(exchange);
            if (!"admin".equals(role)) {
                sendJson(exchange, 403, "{\"ok\":false,\"message\":\"Hanya Admin yang dapat mengelola akun user.\"}");
                return;
            }
            Map<String, String> form = parseForm(exchange);
            String aksi = form.getOrDefault("aksi", "tambah");

            if ("tambah".equals(aksi)) {
                String nama = form.getOrDefault("nama", "").trim();
                String username = form.getOrDefault("username", "").trim();
                String password = form.getOrDefault("password", "").trim();

                boolean sudahAda = daftarUser.stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(username))
                        || akunAdmin.getUsername().equalsIgnoreCase(username);
                if (sudahAda) {
                    sendJson(exchange, 400, "{\"ok\":false,\"message\":\"Username sudah digunakan!\"}");
                    return;
                }

                String idBaru = String.format("U%03d", daftarUser.size() + 1);
                User userBaru = new User(idBaru, nama, username, password, "user");
                akunAdmin.buatAkunUser(daftarUser, userBaru);
                sendJson(exchange, 200, "{\"ok\":true,\"idUser\":\"" + idBaru + "\"}");
            } else if ("hapus".equals(aksi)) {
                String idUser = form.get("idUser");
                daftarUser.removeIf(u -> u.getIdUser().equals(idUser));
                sendJson(exchange, 200, "{\"ok\":true}");
            }
        });

        // Endpoint CRUD Pasien (Tambah / Ubah / Hapus)
        server.createContext("/api/pasien", exchange -> {
            String role = getRoleFromHeader(exchange);
            if (role == null) {
                sendJson(exchange, 403, "{\"ok\":false,\"message\":\"Akses ditolak.\"}");
                return;
            }
            Map<String, String> form = parseForm(exchange);
            String aksi = form.getOrDefault("aksi", "tambah");

            if ("tambah".equals(aksi)) {
                String idBaru = String.format("P%03d", daftarPasien.size() + 1);
                Pasien p = new Pasien(
                    idBaru,
                    form.getOrDefault("nik", "-"),
                    form.get("nama"),
                    form.get("jenisKelamin"),
                    Integer.parseInt(form.get("umur")),
                    Double.parseDouble(form.get("gulaDarah")),
                    form.get("tekananDarah"),
                    Double.parseDouble(form.get("imt"))
                );
                p.tambahData();
                daftarPasien.add(p);
                sendJson(exchange, 200, "{\"ok\":true,\"idPasien\":\"" + idBaru + "\"}");
            } else if ("ubah".equals(aksi) && "admin".equals(role)) {
                String id = form.get("idPasien");
                for (Pasien p : daftarPasien) {
                    if (p.getIdPasien().equals(id)) {
                        p.ubahData(
                            form.get("nama"),
                            form.get("jenisKelamin"),
                            Integer.parseInt(form.get("umur")),
                            Double.parseDouble(form.get("gulaDarah")),
                            form.get("tekananDarah"),
                            Double.parseDouble(form.get("imt"))
                        );
                    }
                }
                sendJson(exchange, 200, "{\"ok\":true}");
            } else if ("hapus".equals(aksi) && "admin".equals(role)) {
                String id = form.get("idPasien");
                daftarPasien.removeIf(p -> p.getIdPasien().equals(id));
                sendJson(exchange, 200, "{\"ok\":true}");
            } else {
                sendJson(exchange, 403, "{\"ok\":false,\"message\":\"Akses ditolak.\"}");
            }
        });

        // Endpoint Proses Prediksi K-NN (Khusus User/Pasien)
        server.createContext("/api/prediksi", exchange -> {
            String role = getRoleFromHeader(exchange);
            if (!"user".equals(role)) {
                sendJson(exchange, 403, "{\"ok\":false,\"message\":\"Hanya User/Pasien yang dapat menjalankan prediksi.\"}");
                return;
            }
            Map<String, String> form = parseForm(exchange);
            String idPasien = form.get("idPasien");
            int nilaiK = Integer.parseInt(form.getOrDefault("nilaiK", "5"));

            Pasien target = null;
            for (Pasien p : daftarPasien) {
                if (p.getIdPasien().equals(idPasien)) {
                    target = p;
                    break;
                }
            }
            if (target == null) {
                sendJson(exchange, 404, "{\"ok\":false,\"message\":\"Pasien tidak ditemukan.\"}");
                return;
            }

            String idPred = String.format("PR%03d", daftarPrediksi.size() + 1);
            String tgl = LocalDate.now().toString();
            Prediksi pred = new Prediksi(idPred, target.getIdPasien(), tgl);
            pred.prosesPrediksi(target, datasetKNN, nilaiK);
            pred.simpan();
            daftarPrediksi.add(pred);

            String idRiw = String.format("R%03d", daftarRiwayat.size() + 1);
            RiwayatPrediksi riw = new RiwayatPrediksi(idRiw, target.getIdPasien(), tgl, pred.getHasil(), pred.getProbabilitas());
            riw.tambahRiwayat(daftarRiwayat);

            sendJson(exchange, 200, "{\"ok\":true,\"idPrediksi\":\"" + idPred + "\",\"hasil\":\"" + pred.getHasil() + "\",\"probabilitas\":" + pred.getProbabilitas() + ",\"catatan\":\"" + pred.getCatatan() + "\"}");
        });

        // Endpoint Hapus Riwayat Prediksi (User/Pasien)
        server.createContext("/api/riwayat/hapus", exchange -> {
            String role = getRoleFromHeader(exchange);
            if (!"user".equals(role)) {
                sendJson(exchange, 403, "{\"ok\":false}");
                return;
            }
            Map<String, String> form = parseForm(exchange);
            String idRiwayat = form.get("idRiwayat");
            daftarRiwayat.removeIf(r -> r.getIdRiwayat().equals(idRiwayat));
            sendJson(exchange, 200, "{\"ok\":true}");
        });

        // Endpoint Kelola Dataset K-NN (Khusus Admin)
        server.createContext("/api/dataset", exchange -> {
            String role = getRoleFromHeader(exchange);
            if (!"admin".equals(role)) {
                sendJson(exchange, 403, "{\"ok\":false,\"message\":\"Akses khusus Admin.\"}");
                return;
            }
            Map<String, String> form = parseForm(exchange);
            String aksi = form.getOrDefault("aksi", "tambah");
            if ("tambah".equals(aksi)) {
                double[] rec = new double[]{
                    Double.parseDouble(form.get("gulaDarah")),
                    Double.parseDouble(form.get("tekananDarah")),
                    Double.parseDouble(form.get("imt")),
                    Double.parseDouble(form.get("umur")),
                    Double.parseDouble(form.get("kelas"))
                };
                akunAdmin.kelolaDataset(datasetKNN, rec);
            } else if ("hapus".equals(aksi)) {
                int idx = Integer.parseInt(form.get("index"));
                datasetKNN.hapusDataset(idx);
            }
            sendJson(exchange, 200, "{\"ok\":true}");
        });

        server.start();
        System.out.println("====================================================");
        System.out.println("Server berjalan! Buka browser: http://localhost:8080");
        System.out.println("Login Admin       -> username: admin | pass: admin123");
        System.out.println("Login User/Pasien -> username: user  | pass: user123");
        System.out.println("====================================================");
    }

    private static String getRoleFromHeader(HttpExchange exchange) {
        String token = exchange.getRequestHeaders().getFirst("X-Auth-Token");
        return token != null ? sesiAktif.get(token) : null;
    }

    private static Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String buildStateJson(String role) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"role\":\"").append(role).append("\",");

        // Daftar Akun User (untuk Admin)
        sb.append("\"users\":[");
        for (int i = 0; i < daftarUser.size(); i++) {
            User u = daftarUser.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":\"%s\",\"nama\":\"%s\",\"username\":\"%s\",\"role\":\"%s\"}",
                esc(u.getIdUser()), esc(u.getNama()), esc(u.getUsername()), esc(u.getRole())));
        }
        sb.append("],");

        // Pasien
        sb.append("\"pasien\":[");
        for (int i = 0; i < daftarPasien.size(); i++) {
            Pasien p = daftarPasien.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":\"%s\",\"nik\":\"%s\",\"nama\":\"%s\",\"jk\":\"%s\",\"umur\":%d,\"gula\":%.1f,\"td\":\"%s\",\"imt\":%.1f}",
                esc(p.getIdPasien()), esc(p.getNik()), esc(p.getNama()), esc(p.getJenisKelamin()),
                p.getUmur(), p.getGulaDarah(), esc(p.getTekananDarah()), p.getIndeksMassaTubuh()));
        }
        sb.append("],");

        // Prediksi
        sb.append("\"prediksi\":[");
        for (int i = 0; i < daftarPrediksi.size(); i++) {
            Prediksi pr = daftarPrediksi.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":\"%s\",\"idPasien\":\"%s\",\"tanggal\":\"%s\",\"hasil\":\"%s\",\"prob\":%.2f,\"catatan\":\"%s\"}",
                esc(pr.getIdPrediksi()), esc(pr.getIdPasien()), esc(pr.getTanggalPrediksi()),
                esc(pr.getHasil()), pr.getProbabilitas(), esc(pr.getCatatan())));
        }
        sb.append("],");

        // Riwayat
        sb.append("\"riwayat\":[");
        for (int i = 0; i < daftarRiwayat.size(); i++) {
            RiwayatPrediksi r = daftarRiwayat.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":\"%s\",\"idPasien\":\"%s\",\"tanggal\":\"%s\",\"hasil\":\"%s\",\"prob\":%.2f}",
                esc(r.getIdRiwayat()), esc(r.getIdPasien()), esc(r.getTanggal()), esc(r.getHasil()), r.getProbabilitas()));
        }
        sb.append("],");

        // Dataset
        sb.append(String.format(Locale.US,
            "\"dataset\":{\"id\":\"%s\",\"namaFile\":\"%s\",\"sumber\":\"%s\",\"jumlahData\":%d,\"tanggalUpdate\":\"%s\",\"records\":[",
            esc(datasetKNN.getIdDataset()), esc(datasetKNN.getNamaFile()), esc(datasetKNN.getSumber()),
            datasetKNN.getJumlahData(), esc(datasetKNN.getTanggalUpdate())));
        List<double[]> recs = datasetKNN.getDataLatih();
        for (int i = 0; i < recs.size(); i++) {
            double[] d = recs.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US, "[%.1f,%.0f,%.1f,%.0f,%.0f]", d[0], d[1], d[2], d[3], d[4]));
        }
        sb.append("]},");

        // Laporan
        LaporanPrediksi lap = new LaporanPrediksi("L001", "Agustus 2025", LocalDate.now().toString());
        lap.generateLaporan(daftarRiwayat);
        sb.append(String.format(Locale.US,
            "\"laporan\":{\"id\":\"%s\",\"periode\":\"%s\",\"tanggal\":\"%s\",\"total\":%d,\"positif\":%d,\"negatif\":%d}",
            esc(lap.getIdLaporan()), esc(lap.getPeriode()), esc(lap.getTanggalGenerate()),
            lap.getTotalData(), lap.getJumlahPrediksiPositif(), lap.getJumlahPrediksiNegatif()));

        sb.append("}");
        return sb.toString();
    }
}