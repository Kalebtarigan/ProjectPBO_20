/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package layarkaca.DAO;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import layarkaca.Controller.TiketController;
import layarkaca.DAO.jdbc.FilmDaoJdbc;
import layarkaca.DAO.jdbc.PembayaranDaoJdbc;
import layarkaca.DAO.jdbc.PemesanDaoJdbc;
import layarkaca.DAO.jdbc.TiketDaoJdbc;
import layarkaca.DAO.jdbc.TransaksiJdbc;
import layarkaca.Model.Film;
import layarkaca.Model.Pembayaran;
import layarkaca.Model.Pemesan;
import layarkaca.Model.Tiket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
/**
 *
 * @author ASUS
 */
public class DaoJDBCTest {

    private static final String URL = "jdbc:postgresql://localhost:5432/LayarKaca_test";
    private static final String USER = "postgres";
    private static final String PASSWORD = ""; // isi password PostgreSQL di laptopmu

    private Connection conn;

    @BeforeEach
    void siapkan() throws Exception {
        String url = System.getenv().getOrDefault("LAYARKACA_TEST_DB_URL", URL);
        // Pengaman: jangan sampai tabel di database asli ikut terhapus
        assertTrue(url.endsWith("_test"), "Nama database uji harus berakhiran _test");

        conn = DriverManager.getConnection(url,
                System.getenv().getOrDefault("LAYARKACA_DB_USER", USER),
                System.getenv().getOrDefault("LAYARKACA_DB_PASSWORD", PASSWORD));
        try (Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS pembayaran, tiket, film, pemesan");
            st.execute(Files.readString(Path.of("src/main/java/LayarKaca.sql")));
        }
    }

    @AfterEach
    void tutup() throws Exception {
        if (conn != null) {
            conn.close();
        }
    }

    private TiketController controller() {
        return new TiketController(new FilmDaoJdbc(conn), new TiketDaoJdbc(conn),
                new PembayaranDaoJdbc(conn), new TransaksiJdbc(conn));
    }

    private Pemesan kaleb() {
        return new PemesanDaoJdbc(conn).cariByEmail("KALEB@del.ac.id").orElseThrow();
    }

    private int kuota(int idFilm) {
        return new FilmDaoJdbc(conn).cariById(idFilm).orElseThrow().getKuota();
    }

    @Test
    void pesanDanBayarTersimpanDiDatabase() {
        Tiket t = controller().pesan(kaleb(), 1, 2, "Transfer");
        controller().bayar(kaleb(), t.getIdTiket());

        assertEquals(98, kuota(1));
        assertEquals(1, new TiketDaoJdbc(conn).semuaMilik(1).size());
        assertEquals(Pembayaran.Status.TELAH_DIBAYAR, new PembayaranDaoJdbc(conn)
                .cariByIdTiket(t.getIdTiket()).orElseThrow().getStatusPembayaran());
    }

    @Test
    void batalMengembalikanKuotaTanpaMenghapusTiket() {
        Tiket t = controller().pesan(kaleb(), 1, 3, "Kartu");
        controller().batalkan(kaleb(), t.getIdTiket());

        assertEquals(100, kuota(1));
        assertFalse(new TiketDaoJdbc(conn).cariById(t.getIdTiket()).orElseThrow().isAktif());
    }

    @Test
    void filmHabisTetapBisaDibaca() {
        FilmDaoJdbc dao = new FilmDaoJdbc(conn);
        Film film = dao.cariById(1).orElseThrow();
        film.kurangiKuota(film.getKuota());
        dao.ubah(film);

        assertEquals(0, kuota(1));
        assertEquals(1, dao.cari("laskar").size());
        assertEquals(2, controller().filmTersedia().size());
    }

    @Test
    void metodeBayarSalahTidakMengubahData() {
        assertThrows(IllegalArgumentException.class,
                () -> controller().pesan(kaleb(), 1, 1, "Tunai"));
        assertEquals(100, kuota(1));
        assertTrue(new TiketDaoJdbc(conn).semuaMilik(1).isEmpty());
    }

    @Test
    void cariTiketBerdasarkanNamaFilm() {
        controller().pesan(kaleb(), 2, 1, "E-Wallet");
        assertEquals(1, controller().cariTiket(kaleb(), "petualangan").size());
    }
}