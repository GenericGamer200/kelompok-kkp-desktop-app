package Model;

public class Siswa {
    private String idPendaftaran;
    // Tab 1: Data Pribadi
    private String namaLengkap;
    private String noTelp;
    private String nik;
    private String alamat;
    private String tempatLahir;
    private String tanggalLahir;
    private String noKk;
    private String jenisKelamin;
    private String agama;
    // Tab 2: Riwayat Pendidikan
    private String namaSekolah;
    private String jenjangPendidikan;
    private String jurusan;
    private String noIjazah;
    private String nisn;
    private String tanggalIjazah;
    private String tahunLulus;
    private String alamatSekolah;
    // Tab 3: Data Orang Tua/Wali - Ibu
    private String namaIbu;
    private String telpIbu;
    private String emailIbu;
    private String alamatIbu;
    private String statusIbu;
    private String tglLahirIbu;
    private String kkIbu;
    private String pekerjaanIbu;
    private String penghasilanIbu;
    // Tab 3: Data Orang Tua/Wali - Ayah
    private String namaAyah;
    private String telpAyah;
    private String emailAyah;
    private String alamatAyah;
    private String statusAyah;
    private String tglLahirAyah;
    private String kkAyah;
    private String pekerjaanAyah;
    private String penghasilanAyah;
    // Tab 4: Data Pendidikan (Program LPK)
    private String jenisPendaftaran;
    private String namaLpkSebelumnya;
    private String pendidikanSebelumnya;
    private String paketPembelajaran;
    private String program;
    private String ukuranBaju;
    private String fasilitas;
    // Tab 5: Dokumen
    private String pathSkbn;
    private String pathSks;
    private String pathKtp;
    private String pathIjazah;
    private String pathKk;
    private String pathAkta;
    // Status Sistem
    private String statusSeleksi;
    private String statusPembayaran;
    private String createdAt;

    public String getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(String idPendaftaran) { this.idPendaftaran = idPendaftaran; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getTempatLahir() { return tempatLahir; }
    public void setTempatLahir(String tempatLahir) { this.tempatLahir = tempatLahir; }

    public String getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(String tanggalLahir) { this.tanggalLahir = tanggalLahir; }

    public String getNoKk() { return noKk; }
    public void setNoKk(String noKk) { this.noKk = noKk; }

    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    public String getAgama() { return agama; }
    public void setAgama(String agama) { this.agama = agama; }

    public String getNamaSekolah() { return namaSekolah; }
    public void setNamaSekolah(String namaSekolah) { this.namaSekolah = namaSekolah; }

    public String getJenjangPendidikan() { return jenjangPendidikan; }
    public void setJenjangPendidikan(String jenjangPendidikan) { this.jenjangPendidikan = jenjangPendidikan; }

    public String getJurusan() { return jurusan; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }

    public String getNoIjazah() { return noIjazah; }
    public void setNoIjazah(String noIjazah) { this.noIjazah = noIjazah; }

    public String getNisn() { return nisn; }
    public void setNisn(String nisn) { this.nisn = nisn; }

    public String getTanggalIjazah() { return tanggalIjazah; }
    public void setTanggalIjazah(String tanggalIjazah) { this.tanggalIjazah = tanggalIjazah; }

    public String getTahunLulus() { return tahunLulus; }
    public void setTahunLulus(String tahunLulus) { this.tahunLulus = tahunLulus; }

    public String getAlamatSekolah() { return alamatSekolah; }
    public void setAlamatSekolah(String alamatSekolah) { this.alamatSekolah = alamatSekolah; }

    public String getNamaIbu() { return namaIbu; }
    public void setNamaIbu(String namaIbu) { this.namaIbu = namaIbu; }

    public String getTelpIbu() { return telpIbu; }
    public void setTelpIbu(String telpIbu) { this.telpIbu = telpIbu; }

    public String getEmailIbu() { return emailIbu; }
    public void setEmailIbu(String emailIbu) { this.emailIbu = emailIbu; }

    public String getAlamatIbu() { return alamatIbu; }
    public void setAlamatIbu(String alamatIbu) { this.alamatIbu = alamatIbu; }

    public String getStatusIbu() { return statusIbu; }
    public void setStatusIbu(String statusIbu) { this.statusIbu = statusIbu; }

    public String getTglLahirIbu() { return tglLahirIbu; }
    public void setTglLahirIbu(String tglLahirIbu) { this.tglLahirIbu = tglLahirIbu; }

    public String getKkIbu() { return kkIbu; }
    public void setKkIbu(String kkIbu) { this.kkIbu = kkIbu; }

    public String getPekerjaanIbu() { return pekerjaanIbu; }
    public void setPekerjaanIbu(String pekerjaanIbu) { this.pekerjaanIbu = pekerjaanIbu; }

    public String getPenghasilanIbu() { return penghasilanIbu; }
    public void setPenghasilanIbu(String penghasilanIbu) { this.penghasilanIbu = penghasilanIbu; }

    public String getNamaAyah() { return namaAyah; }
    public void setNamaAyah(String namaAyah) { this.namaAyah = namaAyah; }

    public String getTelpAyah() { return telpAyah; }
    public void setTelpAyah(String telpAyah) { this.telpAyah = telpAyah; }

    public String getEmailAyah() { return emailAyah; }
    public void setEmailAyah(String emailAyah) { this.emailAyah = emailAyah; }

    public String getAlamatAyah() { return alamatAyah; }
    public void setAlamatAyah(String alamatAyah) { this.alamatAyah = alamatAyah; }

    public String getStatusAyah() { return statusAyah; }
    public void setStatusAyah(String statusAyah) { this.statusAyah = statusAyah; }

    public String getTglLahirAyah() { return tglLahirAyah; }
    public void setTglLahirAyah(String tglLahirAyah) { this.tglLahirAyah = tglLahirAyah; }

    public String getKkAyah() { return kkAyah; }
    public void setKkAyah(String kkAyah) { this.kkAyah = kkAyah; }

    public String getPekerjaanAyah() { return pekerjaanAyah; }
    public void setPekerjaanAyah(String pekerjaanAyah) { this.pekerjaanAyah = pekerjaanAyah; }

    public String getPenghasilanAyah() { return penghasilanAyah; }
    public void setPenghasilanAyah(String penghasilanAyah) { this.penghasilanAyah = penghasilanAyah; }

    public String getJenisPendaftaran() { return jenisPendaftaran; }
    public void setJenisPendaftaran(String jenisPendaftaran) { this.jenisPendaftaran = jenisPendaftaran; }

    public String getNamaLpkSebelumnya() { return namaLpkSebelumnya; }
    public void setNamaLpkSebelumnya(String namaLpkSebelumnya) { this.namaLpkSebelumnya = namaLpkSebelumnya; }

    public String getPendidikanSebelumnya() { return pendidikanSebelumnya; }
    public void setPendidikanSebelumnya(String pendidikanSebelumnya) { this.pendidikanSebelumnya = pendidikanSebelumnya; }

    public String getPaketPembelajaran() { return paketPembelajaran; }
    public void setPaketPembelajaran(String paketPembelajaran) { this.paketPembelajaran = paketPembelajaran; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getUkuranBaju() { return ukuranBaju; }
    public void setUkuranBaju(String ukuranBaju) { this.ukuranBaju = ukuranBaju; }

    public String getFasilitas() { return fasilitas; }
    public void setFasilitas(String fasilitas) { this.fasilitas = fasilitas; }

    public String getPathSkbn() { return pathSkbn; }
    public void setPathSkbn(String pathSkbn) { this.pathSkbn = pathSkbn; }

    public String getPathSks() { return pathSks; }
    public void setPathSks(String pathSks) { this.pathSks = pathSks; }

    public String getPathKtp() { return pathKtp; }
    public void setPathKtp(String pathKtp) { this.pathKtp = pathKtp; }

    public String getPathIjazah() { return pathIjazah; }
    public void setPathIjazah(String pathIjazah) { this.pathIjazah = pathIjazah; }

    public String getPathKk() { return pathKk; }
    public void setPathKk(String pathKk) { this.pathKk = pathKk; }

    public String getPathAkta() { return pathAkta; }
    public void setPathAkta(String pathAkta) { this.pathAkta = pathAkta; }

    public String getStatusSeleksi() { return statusSeleksi; }
    public void setStatusSeleksi(String statusSeleksi) { this.statusSeleksi = statusSeleksi; }

    public String getStatusPembayaran() { return statusPembayaran; }
    public void setStatusPembayaran(String statusPembayaran) { this.statusPembayaran = statusPembayaran; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}