package week_05;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.cert.X509Certificate;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Bộ kiểm thử tự động 10/10 cho LAB 5 (LAB 14) - Hàm băm, X.509 & BCrypt.
 */
public class Lab5TestSuite {

    @FunctionalInterface
    interface ThrowingRunnable {
        void run() throws Exception;
    }

    private static int total = 0;
    private static int passed = 0;
    private static int failed = 0;

    private static void test(String name, ThrowingRunnable r) {
        total++;
        try {
            r.run();
            passed++;
            System.out.println("  [PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  [FAIL] " + name + " -> " + t);
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    public static void main(String[] args) {
        String dbPass = null;
        for (String a : args) {
            if (a.startsWith("--db-pass=")) {
                dbPass = a.substring("--db-pass=".length());
            }
        }

        System.out.println("==================================================================");
        System.out.println("   BO KIEM THU TOAN BAI - LAB 5 / LAB 14 (HAM BAM - X.509 - BCRYPT)");
        System.out.println("   Sinh vien: Nguyen Anh Khoi | MSSV: 1150080141 | Lop: CNPM2");
        System.out.println("==================================================================");

        System.out.println("\n--- 1. Bai 5.1 - Ham bam MD5 ---");
        test("MD5(\"abc\"), MD5(\"\") khop gia tri chuan & hieu ung tuyet lo voi \"abd\"", () -> {
            assertEquals("900150983cd24fb0d6963f7d28e17f72", MD5Util.md5("abc"), "MD5(abc)");
            assertEquals("d41d8cd98f00b204e9800998ecf8427e", MD5Util.md5(""), "MD5('')");
            String hAbd = MD5Util.md5("abd");
            assertEquals(32, hAbd.length(), "MD5 length");
            assertTrue(!hAbd.equals(MD5Util.md5("abc")), "Avalanche effect");
        });

        System.out.println("\n--- 2. Bai 5.2 - Ho ham bam SHA (SHA-1, SHA-256, SHA-512) ---");
        test("SHA-1 (40), SHA-256 (64), SHA-512 (128) cua \"abc\" khop gia tri chuan", () -> {
            assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", SHAUtil.sha1("abc"), "SHA-1(abc)");
            assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                    SHAUtil.sha256("abc"), "SHA-256(abc)");
            String s512 = SHAUtil.sha512("abc");
            assertEquals(128, s512.length(), "SHA-512 length");
            assertTrue(s512.startsWith("ddaf35a193617aba"), "SHA-512(abc) prefix");
        });

        System.out.println("\n--- 3. Bai 5.3 - Kiem tra tinh toan ven tep tin (FileHashUtil) ---");
        test("FileHashUtil: saveHash -> MATCH -> sua 1 chu so -> MISMATCH -> khoi phuc -> MATCH", () -> {
            Path tmp = Files.createTempFile("hopdong_", ".txt");
            Path side = FileHashUtil.sidecar(tmp);
            try {
                String orig = "Hợp đồng số 01/2026. Bên A trả cho bên B 10.000.000 đồng.";
                Files.writeString(tmp, orig, StandardCharsets.UTF_8);
                FileHashUtil.saveHash(tmp);
                assertTrue(Files.exists(side), "File .sha256 ton tai");
                assertTrue(FileHashUtil.verify(tmp), "Nguyen ven -> MATCH");

                Files.writeString(tmp, orig.replace("10.000.000", "90.000.000"), StandardCharsets.UTF_8);
                assertTrue(!FileHashUtil.verify(tmp), "Sua 1 chu so -> MISMATCH");

                Files.writeString(tmp, orig, StandardCharsets.UTF_8);
                assertTrue(FileHashUtil.verify(tmp), "Khoi phuc -> MATCH");
            } finally {
                Files.deleteIfExists(tmp);
                Files.deleteIfExists(side);
            }
        });

        System.out.println("\n--- 4. Bai 5.4 - Tao chung chi so X.509 (SSLUtil - BouncyCastle) ---");
        final X509Certificate[] certBox = new X509Certificate[1];
        test("SSLUtil.generate tao chung chi X.509 RSA-2048 SHA256withRSA, PEM & chan CN trong", () -> {
            X509Certificate cert = SSLUtil.generate("lab5.local", "Truong Dai hoc", "Khoa CNTT",
                    "Ho Chi Minh", "Ho Chi Minh", "VN");
            certBox[0] = cert;
            String pem = SSLUtil.toPem(cert);
            assertTrue(pem.startsWith("-----BEGIN CERTIFICATE-----"), "PEM header");
            assertTrue(pem.trim().endsWith("-----END CERTIFICATE-----"), "PEM footer");
            assertEquals(64, SSLUtil.fingerprint(cert).length(), "SHA-256 fingerprint 64 hex");
            assertTrue(SSLUtil.describe(cert).contains("SHA256withRSA"), "Signature alg");

            boolean rejected = false;
            try {
                SSLUtil.generate("   ", "O", "OU", "L", "ST", "VN");
            } catch (IllegalArgumentException expected) {
                rejected = true;
            }
            assertTrue(rejected, "CN trong phai bi chan");
        });

        System.out.println("\n--- 5. Bai 5.5 - Bam mat khau bang BCrypt (BCryptUtil) ---");
        test("BCryptUtil: 2 lan bam ra 2 salt khac nhau, verify dung/sai & chan mat khau < 8 ky tu", () -> {
            String h1 = BCryptUtil.hash("MatKhau@123");
            String h2 = BCryptUtil.hash("MatKhau@123");
            assertEquals(60, h1.length(), "BCrypt 60 ky tu");
            assertTrue(h1.startsWith("$2a$12$"), "Cost 12 prefix");
            assertTrue(!h1.equals(h2), "Moi lan bam sinh salt khac nhau");
            assertTrue(BCryptUtil.verify("MatKhau@123", h1), "Verify h1 dung");
            assertTrue(BCryptUtil.verify("MatKhau@123", h2), "Verify h2 dung");
            assertTrue(!BCryptUtil.verify("MatKhau@124", h1), "Verify sai mat khau -> false");

            boolean shortRejected = false;
            try {
                BCryptUtil.hash("123");
            } catch (IllegalArgumentException expected) {
                shortRejected = true;
            }
            assertTrue(shortRejected, "Mat khau < 8 ky tu phai bi chan");
        });

        System.out.println("\n--- 6. Giao dien Swing (Khoi tao an toan ca 8 JFrame forms) ---");
        test("Khoi tao & dispose sach 8 JFrame (Menu, KetNoiSQL, LichSu, MD5, SHA, FileHash, SSL, BCrypt)", () -> {
            AtomicReference<Throwable> err = new AtomicReference<>();
            SwingUtilities.invokeAndWait(() -> {
                try {
                    JFrame[] frames = new JFrame[]{
                            new frm_Menu(),
                            new frm_KetNoiSQL(),
                            new frm_LichSu(),
                            new frm_MD5(),
                            new frm_SHA(),
                            new frm_FileHash(),
                            new frm_SSL(),
                            new frm_BCrypt()
                    };
                    for (JFrame f : frames) {
                        f.pack();
                        f.dispose();
                    }
                } catch (Throwable t) {
                    err.set(t);
                }
            });
            if (err.get() != null) throw new RuntimeException(err.get());
        });

        System.out.println("\n--- 7. Tich hop SQL Server (LAB5_HamBam: 3 bang) ---");
        final String finalPass = dbPass;
        test("DbConfig ket noi thanh cong den LAB5_HamBam", () -> {
            assertTrue(finalPass != null && !finalPass.isEmpty(), "Can truyen --db-pass=LabUser@2026");
            DbConfig.set("127.0.0.1", 14333, "LAB5_HamBam", "lab5_user", finalPass.toCharArray());
            String info = DbConfig.test();
            assertTrue(info.contains("LAB5_HamBam"), "Catalog phai la LAB5_HamBam: " + info);
        });

        test("HistoryDao ghi & doc dbo.HashHistory (MD5, SHA-256, FILE)", () -> {
            assertTrue(HistoryDao.tryInsertDigest("MD5", "TEXT", null, MD5Util.md5("abc")).contains("Đã lưu"), "MD5");
            assertTrue(HistoryDao.tryInsertDigest("SHA-256", "TEXT", null, SHAUtil.sha256("abc")).contains("Đã lưu"), "SHA256");
            DefaultTableModel model = HistoryDao.loadLatest(20);
            assertTrue(model.getRowCount() >= 2, "Doc lai HashHistory >= 2 dong");
        });

        test("HistoryDao ghi chung chi X.509 vao dbo.CertificateHistory", () -> {
            String msg = HistoryDao.tryInsertCertificate(certBox[0]);
            assertTrue(msg.contains("Đã lưu"), "Insert CertificateHistory: " + msg);
        });

        test("UserDao dang ky & dang nhap BCrypt voi dbo.PasswordUsers (dung/sai mat khau)", () -> {
            String u = "sv_test_" + (System.currentTimeMillis() % 100000);
            UserDao.register(u, "MatKhau@123");
            assertTrue(UserDao.login(u, "MatKhau@123"), "Login dung mat khau");
            assertTrue(!UserDao.login(u, "MatKhau@124"), "Login sai mat khau");
        });

        System.out.println("\n==================================================================");
        System.out.println("TONG KET JAVA TEST: Tong = " + total + " | Dat (PASS) = " + passed
                + " | Loi (FAIL) = " + failed + " | Bo qua (SKIP) = 0");
        System.out.println("==================================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
