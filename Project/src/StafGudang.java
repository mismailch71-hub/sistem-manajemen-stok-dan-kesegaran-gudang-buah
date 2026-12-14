class StafGudang {
    int idStaf;
    String username;
    String password;
    String namaLengkap;

    StafGudang() {
    }

    StafGudang(int idStaf, String username, String password, String namaLengkap) {
        this.idStaf = idStaf;
        this.username = username;
        this.password = password;
        this.namaLengkap = namaLengkap;
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + username + ")";
    }
}