package minimarketapp1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== INPUT DATA BARANG ===");
        System.out.print("ID Barang    : ");
        String idBarang = sc.nextLine().trim();

        System.out.print("Nama Barang  : ");
        String namaBarang = sc.nextLine().trim();

        System.out.print("Harga        : ");
        double harga = Double.parseDouble(sc.nextLine().trim());

        System.out.print("Stok         : ");
        int stok = Integer.parseInt(sc.nextLine().trim());

        Barang barang = new Barang(idBarang, namaBarang, harga, stok);
        simpanBarang(barang);
        System.out.println("Data barang berhasil disimpan!\n");

        System.out.println("=== TRANSAKSI PENJUALAN ===");
        System.out.print("Kode Member (kosong jika non-member): ");
        String kodeMember = sc.nextLine().trim();

        System.out.print("Pilih Paket Bundling? (Y/T): ");
        String bundling = sc.nextLine().trim();

        double totalBelanja = barang.getHarga();
        int jumlahItem = 1;

        if (bundling.equalsIgnoreCase("Y")) {
            System.out.println("Pilih Paket: 1. Hemat Sehat (Aqua + Roti) - Rp 8.000");
            System.out.print("Pilih nomor paket: ");
            String paket = sc.nextLine().trim();
            if (paket.equals("1")) {
                totalBelanja = 8000;
                jumlahItem = 1;
            }
        } else {
            System.out.print("Jumlah beli: ");
            jumlahItem = Integer.parseInt(sc.nextLine().trim());
            totalBelanja = barang.getHarga() * jumlahItem;
        }

        try {
            barang.kurangiStok(jumlahItem);
            updateStok(barang);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            sc.close();
            return;
        }

        double diskon = !kodeMember.isEmpty() ? totalBelanja * 0.10 : 0;
        double totalBayar = totalBelanja - diskon;

        System.out.println("Total Belanja : Rp " + formatRupiah(totalBelanja));
        System.out.println("Diskon Member : Rp " + formatRupiah(diskon));
        System.out.println("Total Bayar   : Rp " + formatRupiah(totalBayar));

        System.out.print("Metode Bayar  : ");
        String metodeBayar = sc.nextLine().trim();

        System.out.println();
        Transaksi transaksi = !kodeMember.isEmpty()
                ? new PenjualanMember()
                : new PenjualanReguler();
        transaksi.prosesTransaksi();

        System.out.println("=== STRUK TRANSAKSI ===");
        System.out.println("No. Transaksi : TRS001");
        System.out.println("Tanggal       : 24-05-2025 10:30:15");
        System.out.println("Item          : " + barang.getNamaBarang() + " x " + jumlahItem);
        System.out.println("Total         : Rp " + formatRupiah(totalBelanja));
        System.out.println("Diskon        : Rp " + formatRupiah(diskon));
        System.out.println("Bayar         : Rp " + formatRupiah(totalBayar));
        System.out.println("Terima Kasih...");

        sc.close();
    }

    private static String formatRupiah(double angka) {
        return String.format("%,d", Math.round(angka)).replace(',', '.');
    }

    private static void simpanBarang(Barang barang) {
        String sql = "INSERT INTO barang (id_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE nama_barang = VALUES(nama_barang), harga = VALUES(harga), stok = VALUES(stok)";
        Connection conn = KoneksiDB.getConnection();
        if (conn == null) return;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getIdBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setDouble(3, barang.getHarga());
            ps.setInt(4, barang.getStok());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Gagal simpan barang: " + e.getMessage());
        }
    }

    private static void updateStok(Barang barang) {
        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";
        Connection conn = KoneksiDB.getConnection();
        if (conn == null) return;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, barang.getStok());
            ps.setString(2, barang.getIdBarang());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Gagal update stok: " + e.getMessage());
        }
    }
}