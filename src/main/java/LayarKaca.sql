SELECT current_database(), current_user, pg_backend_pid();

CREATE TABLE pemesan (
    id_pemesan    integer      PRIMARY KEY,
    nama_pemesan  varchar(100) NOT NULL,
    no_telp       varchar(12)  NOT NULL CHECK (no_telp ~ '^[0-9]{11,12}$'),
    email         varchar(100) NOT NULL UNIQUE,
    password      varchar(255) NOT NULL
);

CREATE TABLE film (
    id_film        integer       PRIMARY KEY,
    nama_film      varchar(150)  NOT NULL,
    harga_tiket    numeric(12,2) NOT NULL CHECK (harga_tiket > 0),
    kategori       varchar(50)   NOT NULL,
    kuota          integer       NOT NULL CHECK (kuota >= 0),
    tanggal_tayang date          NOT NULL
);

CREATE TABLE tiket (
    id_tiket          varchar(10)   PRIMARY KEY,
    id_pemesan        integer       NOT NULL REFERENCES pemesan(id_pemesan),
    id_film           integer       NOT NULL REFERENCES film(id_film),
    jumlah_tiket      integer     NOT NULL CHECK (jumlah_tiket > 0),
    tanggal_pemesanan date          NOT NULL,
    harga             numeric(12,2) NOT NULL CHECK (harga > 0),
    status            varchar(20)   NOT NULL DEFAULT 'AKTIF'
                      CHECK (status IN ('AKTIF', 'DIBATALKAN'))
);

CREATE TABLE pembayaran (
    id_pembayaran     varchar(10)   PRIMARY KEY,
    id_tiket          varchar(10)   NOT NULL UNIQUE REFERENCES tiket(id_tiket),
    tanggal_bayar     timestamp     NOT NULL,
    metode_bayar      varchar(20)   NOT NULL
                      CHECK (metode_bayar IN ('Transfer', 'E-Wallet', 'Kartu')),
    status_pembayaran varchar(20)   NOT NULL DEFAULT 'BELUM'
                      CHECK (status_pembayaran IN ('BELUM', 'TELAH_DIBAYAR')),
    total_pembayaran  numeric(12,2) NOT NULL CHECK (total_pembayaran > 0)
);

INSERT INTO pemesan VALUES (1, 'Kaleb', '081234567890', 'kaleb@del.ac.id', '12345');
INSERT INTO film VALUES
    (1, 'Laskar Pelangi 2', 50000, 'Drama',       100, CURRENT_DATE + 7),
    (2, 'Petualangan Del',  45000, 'Petualangan',  80, CURRENT_DATE + 10),
    (3, 'Malam Jumat',      40000, 'Horor',        60, CURRENT_DATE + 14);


