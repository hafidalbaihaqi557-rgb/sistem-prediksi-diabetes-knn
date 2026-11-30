public class User {
    protected String idUser;
    protected String nama;
    protected String username;
    protected String password;
    protected String role;

    public User(String idUser, String nama, String username, String password, String role) {
        this.idUser = idUser;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public boolean login(String inputUsername, String inputPassword) {
        return this.username.equals(inputUsername) && this.password.equals(inputPassword);
    }

    public void logout() {
        System.out.println("User " + this.nama + " berhasil logout.");
    }

    public String getIdUser() { return idUser; }
    public String getNama() { return nama; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}