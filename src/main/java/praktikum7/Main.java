package praktikum7;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import praktikum7.dao.BukuDAO;
import praktikum7.dao.PelangganDAO;
import praktikum7.dao.PenjualanDAO;
import praktikum7.model.Buku;
import praktikum7.model.Pelanggan;
import praktikum7.model.Penjualan;

import java.sql.SQLException;
import java.time.LocalDate;

public class Main extends Application {

    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final BukuDAO bukuDAO = new BukuDAO();
    private final PenjualanDAO penjualanDAO = new PenjualanDAO();

    private final ObservableList<Pelanggan> pelangganList = FXCollections.observableArrayList();
    private final ObservableList<Buku> bukuList = FXCollections.observableArrayList();
    private final ObservableList<Penjualan> penjualanList = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane(
                new Tab("Data Pelanggan", buildPelangganTab()),
                new Tab("Data Buku", buildBukuTab()),
                new Tab("Data Penjualan", buildPenjualanTab()));
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> muatSemua());

        muatSemua();

        stage.setTitle("PRAKTIKUM 7 - Toko Buku (JavaFX + JDBC MySQL)");
        stage.setScene(new Scene(tabPane, 800, 520));
        stage.show();
    }

    private void muatSemua() {
        muatPelanggan();
        muatBuku();
        muatPenjualan();
    }

    private void muatPelanggan() {
        try { pelangganList.setAll(pelangganDAO.getAll()); }
        catch (SQLException e) { error(e); }
    }

    private void muatBuku() {
        try { bukuList.setAll(bukuDAO.getAll()); }
        catch (SQLException e) { error(e); }
    }

    private void muatPenjualan() {
        try { penjualanList.setAll(penjualanDAO.getAll()); }
        catch (SQLException e) { error(e); }
    }

    private VBox buildPelangganTab() {
        TextField tfNama = new TextField();
        TextField tfEmail = new TextField();
        TextField tfTelepon = new TextField();

        GridPane form = buatForm();
        form.addRow(0, new Label("Nama"), tfNama);
        form.addRow(1, new Label("Email"), tfEmail);
        form.addRow(2, new Label("Telepon"), tfTelepon);

        Button btnAdd = new Button("Add");
        Button btnEdit = new Button("Edit");
        Button btnDelete = new Button("Delete");

        TableView<Pelanggan> table = new TableView<>(pelangganList);
        table.getColumns().add(Main.<Pelanggan>kolom("ID", "pelangganId"));
        table.getColumns().add(Main.<Pelanggan>kolom("Nama", "nama"));
        table.getColumns().add(Main.<Pelanggan>kolom("Email", "email"));
        table.getColumns().add(Main.<Pelanggan>kolom("Telepon", "telepon"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener((o, a, sel) -> {
            if (sel != null) {
                tfNama.setText(sel.getNama());
                tfEmail.setText(sel.getEmail());
                tfTelepon.setText(sel.getTelepon());
            }
        });

        btnAdd.setOnAction(e -> {
            if (tfNama.getText().isBlank()) { peringatan("Nama wajib diisi!"); return; }
            try {
                pelangganDAO.insert(new Pelanggan(0, tfNama.getText().trim(),
                        tfEmail.getText().trim(), tfTelepon.getText().trim()));
                muatPelanggan();
                tfNama.clear(); tfEmail.clear(); tfTelepon.clear();
            } catch (SQLException ex) { error(ex); }
        });

        btnEdit.setOnAction(e -> {
            Pelanggan sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { peringatan("Pilih data di tabel dulu!"); return; }
            if (tfNama.getText().isBlank()) { peringatan("Nama wajib diisi!"); return; }
            try {
                sel.setNama(tfNama.getText().trim());
                sel.setEmail(tfEmail.getText().trim());
                sel.setTelepon(tfTelepon.getText().trim());
                pelangganDAO.update(sel);
                muatPelanggan();
            } catch (SQLException ex) { error(ex); }
        });

        btnDelete.setOnAction(e -> {
            Pelanggan sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { peringatan("Pilih data di tabel dulu!"); return; }
            if (!konfirmasi("Hapus pelanggan \"" + sel.getNama() + "\"?\n(Data penjualannya ikut terhapus)")) return;
            try {
                pelangganDAO.delete(sel.getPelangganId());
                muatPelanggan();
                tfNama.clear(); tfEmail.clear(); tfTelepon.clear();
            } catch (SQLException ex) { error(ex); }
        });

        return susunTab(form, new HBox(10, btnAdd, btnEdit, btnDelete), table);
    }

    private VBox buildBukuTab() {
        TextField tfJudul = new TextField();
        TextField tfPenulis = new TextField();
        TextField tfHarga = new TextField();
        TextField tfStok = new TextField();

        GridPane form = buatForm();
        form.addRow(0, new Label("Judul"), tfJudul);
        form.addRow(1, new Label("Penulis"), tfPenulis);
        form.addRow(2, new Label("Harga"), tfHarga);
        form.addRow(3, new Label("Stok"), tfStok);

        Button btnAdd = new Button("Add");
        Button btnEdit = new Button("Edit");
        Button btnDelete = new Button("Delete");

        TableView<Buku> table = new TableView<>(bukuList);
        table.getColumns().add(Main.<Buku>kolom("ID", "bukuId"));
        table.getColumns().add(Main.<Buku>kolom("Judul", "judul"));
        table.getColumns().add(Main.<Buku>kolom("Penulis", "penulis"));
        table.getColumns().add(Main.<Buku>kolom("Harga", "harga"));
        table.getColumns().add(Main.<Buku>kolom("Stok", "stok"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener((o, a, sel) -> {
            if (sel != null) {
                tfJudul.setText(sel.getJudul());
                tfPenulis.setText(sel.getPenulis());
                tfHarga.setText(String.valueOf(sel.getHarga()));
                tfStok.setText(String.valueOf(sel.getStok()));
            }
        });

        btnAdd.setOnAction(e -> {
            if (tfJudul.getText().isBlank()) { peringatan("Judul wajib diisi!"); return; }
            try {
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());
                bukuDAO.insert(new Buku(0, tfJudul.getText().trim(), tfPenulis.getText().trim(), harga, stok));
                muatBuku();
                tfJudul.clear(); tfPenulis.clear(); tfHarga.clear(); tfStok.clear();
            } catch (NumberFormatException ex) {
                peringatan("Harga dan stok harus berupa angka!");
            } catch (SQLException ex) { error(ex); }
        });

        btnEdit.setOnAction(e -> {
            Buku sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { peringatan("Pilih data di tabel dulu!"); return; }
            try {
                sel.setJudul(tfJudul.getText().trim());
                sel.setPenulis(tfPenulis.getText().trim());
                sel.setHarga(Double.parseDouble(tfHarga.getText().trim()));
                sel.setStok(Integer.parseInt(tfStok.getText().trim()));
                bukuDAO.update(sel);
                muatBuku();
            } catch (NumberFormatException ex) {
                peringatan("Harga dan stok harus berupa angka!");
            } catch (SQLException ex) { error(ex); }
        });

        btnDelete.setOnAction(e -> {
            Buku sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { peringatan("Pilih data di tabel dulu!"); return; }
            if (!konfirmasi("Hapus buku \"" + sel.getJudul() + "\"?\n(Data penjualannya ikut terhapus)")) return;
            try {
                bukuDAO.delete(sel.getBukuId());
                muatBuku();
                tfJudul.clear(); tfPenulis.clear(); tfHarga.clear(); tfStok.clear();
            } catch (SQLException ex) { error(ex); }
        });

        return susunTab(form, new HBox(10, btnAdd, btnEdit, btnDelete), table);
    }


    private VBox buildPenjualanTab() {
        ComboBox<Pelanggan> cbPelanggan = new ComboBox<>(pelangganList);
        ComboBox<Buku> cbBuku = new ComboBox<>(bukuList);
        cbPelanggan.setPromptText("Pilih pelanggan");
        cbBuku.setPromptText("Pilih buku");
        cbPelanggan.setPrefWidth(250);
        cbBuku.setPrefWidth(250);
        TextField tfJumlah = new TextField();
        DatePicker dpTanggal = new DatePicker(LocalDate.now());

        GridPane form = buatForm();
        form.addRow(0, new Label("Pelanggan"), cbPelanggan);
        form.addRow(1, new Label("Buku"), cbBuku);
        form.addRow(2, new Label("Jumlah"), tfJumlah);
        form.addRow(3, new Label("Tanggal"), dpTanggal);

        Button btnAdd = new Button("Add");
        Button btnEdit = new Button("Edit");
        Button btnDelete = new Button("Delete");

        TableView<Penjualan> table = new TableView<>(penjualanList);
        table.getColumns().add(Main.<Penjualan>kolom("ID", "penjualanId"));
        table.getColumns().add(Main.<Penjualan>kolom("Pelanggan", "namaPelanggan"));
        table.getColumns().add(Main.<Penjualan>kolom("Buku", "judulBuku"));
        table.getColumns().add(Main.<Penjualan>kolom("Jumlah", "jumlah"));
        table.getColumns().add(Main.<Penjualan>kolom("Total Harga", "totalHarga"));
        table.getColumns().add(Main.<Penjualan>kolom("Tanggal", "tanggal"));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getSelectionModel().selectedItemProperty().addListener((o, a, sel) -> {
            if (sel != null) {
                cbPelanggan.setValue(pelangganList.stream()
                        .filter(p -> p.getPelangganId() == sel.getPelanggan().getPelangganId())
                        .findFirst().orElse(null));
                cbBuku.setValue(bukuList.stream()
                        .filter(b -> b.getBukuId() == sel.getBuku().getBukuId())
                        .findFirst().orElse(null));
                tfJumlah.setText(String.valueOf(sel.getJumlah()));
                dpTanggal.setValue(sel.getTanggal());
            }
        });

        btnAdd.setOnAction(e -> {
            if (!formValid(cbPelanggan, cbBuku, dpTanggal)) return;
            try {
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                if (jumlah <= 0) { peringatan("Jumlah harus lebih dari 0!"); return; }
                Buku buku = cbBuku.getValue();
                double total = buku.getHarga() * jumlah; // total_harga dihitung otomatis
                penjualanDAO.insert(new Penjualan(0, jumlah, total, dpTanggal.getValue(),
                        cbPelanggan.getValue(), buku));
                muatPenjualan();
                tfJumlah.clear();
            } catch (NumberFormatException ex) {
                peringatan("Jumlah harus berupa angka!");
            } catch (SQLException ex) { error(ex); }
        });

        btnEdit.setOnAction(e -> {
            Penjualan sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { peringatan("Pilih data di tabel dulu!"); return; }
            if (!formValid(cbPelanggan, cbBuku, dpTanggal)) return;
            try {
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());
                if (jumlah <= 0) { peringatan("Jumlah harus lebih dari 0!"); return; }
                sel.setPelanggan(cbPelanggan.getValue());
                sel.setBuku(cbBuku.getValue());
                sel.setJumlah(jumlah);
                sel.setTotalHarga(cbBuku.getValue().getHarga() * jumlah);
                sel.setTanggal(dpTanggal.getValue());
                penjualanDAO.update(sel);
                muatPenjualan();
            } catch (NumberFormatException ex) {
                peringatan("Jumlah harus berupa angka!");
            } catch (SQLException ex) { error(ex); }
        });

        btnDelete.setOnAction(e -> {
            Penjualan sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { peringatan("Pilih data di tabel dulu!"); return; }
            if (!konfirmasi("Hapus data penjualan ID " + sel.getPenjualanId() + "?")) return;
            try {
                penjualanDAO.delete(sel.getPenjualanId());
                muatPenjualan();
                tfJumlah.clear();
            } catch (SQLException ex) { error(ex); }
        });

        return susunTab(form, new HBox(10, btnAdd, btnEdit, btnDelete), table);
    }

    private boolean formValid(ComboBox<Pelanggan> cbPel, ComboBox<Buku> cbBuku, DatePicker dp) {
        if (cbPel.getValue() == null || cbBuku.getValue() == null || dp.getValue() == null) {
            peringatan("Pelanggan, buku, dan tanggal wajib diisi!");
            return false;
        }
        return true;
    }

    private static <S> TableColumn<S, Object> kolom(String judul, String properti) {
        TableColumn<S, Object> col = new TableColumn<>(judul);
        col.setCellValueFactory(new PropertyValueFactory<>(properti));
        return col;
    }

    private GridPane buatForm() {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        return g;
    }

    private VBox susunTab(GridPane form, HBox tombol, TableView<?> table) {
        VBox box = new VBox(12, form, tombol, table);
        box.setPadding(new Insets(15));
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
        return box;
    }

    private void peringatan(String pesan) {
        new Alert(Alert.AlertType.WARNING, pesan).showAndWait();
    }

    private void error(Exception e) {
        new Alert(Alert.AlertType.ERROR, "Terjadi kesalahan database:\n" + e.getMessage()).showAndWait();
    }

    private boolean konfirmasi(String pesan) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, pesan, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    public static void main(String[] args) {
        launch(args);
    }
}