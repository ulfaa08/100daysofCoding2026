package rataratamahasiswa;

import java.util.Scanner;

public class RataRataMahasiswa {

    // Thread untuk menghitung subtotal dari sebagian data
    static class HitungNilai extends Thread {
        private final double[] nilai;
        private final int mulai;
        private final int akhir;
        public double subtotal = 0;

        public HitungNilai(double[] nilai, int mulai, int akhir) {
            this.nilai = nilai;
            this.mulai = mulai;
            this.akhir = akhir;
        }

        
        @Override
        public void run() {
            for (int i = mulai; i < akhir; i++) {
                subtotal += nilai[i];
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        try (Scanner input = new Scanner(System.in)) {
            System.out.print("Masukkan jumlah mahasiswa: ");
            int n = input.nextInt();
            
            if (n <= 0) {
                System.out.println("Jumlah mahasiswa harus lebih dari 0.");
                input.close();
                return;
            }
            
            double[] nilai = new double[n];
            
            for (int i = 0; i < n; i++) {
                System.out.print("Masukkan nilai mahasiswa ke-" + (i + 1) + ": ");
                nilai[i] = input.nextDouble();
            }
            
            // 1. Perhitungan secara sekuensial
            long mulaiSekuensial = System.nanoTime();
            double totalSekuensial = 0;
            
            for (int i = 0; i < n; i++) {
                totalSekuensial += nilai[i];
            }
            
            double rataSekuensial = totalSekuensial / n;
            long selesaiSekuensial = System.nanoTime();
            
            double waktuSekuensial =
                    (selesaiSekuensial - mulaiSekuensial) / 1_000_000.0;
            
            // 2. Perhitungan secara paralel dengan 4 thread
            int jumlahThread = 4;
            HitungNilai[] tugas = new HitungNilai[jumlahThread];
            
            long mulaiParalel = System.nanoTime();
            
            for (int i = 0; i < jumlahThread; i++) {
                int awal = i * n / jumlahThread;
                int akhir = (i + 1) * n / jumlahThread;
                
                tugas[i] = new HitungNilai(nilai, awal, akhir);
                tugas[i].start();
            }
            
            // Menunggu semua thread selesai
            for (int i = 0; i < jumlahThread; i++) {
                tugas[i].join();
            }
            
            // Menggabungkan subtotal dari semua thread
            double totalParalel = 0;
            for (int i = 0; i < jumlahThread; i++) {
                totalParalel += tugas[i].subtotal;
            }
            
            double rataParalel = totalParalel / n;
            long selesaiParalel = System.nanoTime();
            
            double waktuParalel =
                    (selesaiParalel - mulaiParalel) / 1_000_000.0;
            
            // 3. Menampilkan hasil
            System.out.println("\n=== HASIL PERHITUNGAN ===");
            System.out.println("Jumlah mahasiswa : " + n);
            System.out.println("Total sekuensial : " + totalSekuensial);
            System.out.println("Rata-rata sekuensial : " + rataSekuensial);
            System.out.println("Waktu sekuensial : " + waktuSekuensial + " ms");
            
            System.out.println("Total paralel : " + totalParalel);
            System.out.println("Rata-rata paralel : " + rataParalel);
            System.out.println("Waktu paralel : " + waktuParalel + " ms");
            
            if (Math.abs(rataSekuensial - rataParalel) < 0.000001) {
                System.out.println("Pemeriksaan : Hasil kedua metode sama.");
            } else {
                System.out.println("Pemeriksaan : Hasil kedua metode berbeda.");
            }
        }
    }
}
