package com.example.pa_pbo.session;

import com.example.pa_pbo.model.Akun;
import com.example.pa_pbo.model.AlatCamping;
import com.example.pa_pbo.model.KatalogAlat;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class DataStore {

    public static ObservableList<Akun> daftarAkun =
            FXCollections.observableArrayList();

    public static ObservableList<KatalogAlat> katalogAlat =
            FXCollections.observableArrayList();

    public static ObservableList<AlatCamping> daftarSewa =
            FXCollections.observableArrayList();

    public static javafx.beans.property.SimpleBooleanProperty triggerRefreshKatalog =
            new javafx.beans.property.SimpleBooleanProperty(false);

    static {
        daftarAkun.add(new Akun("superadmin", "super123", "SUPER_ADMIN"));
        daftarAkun.add(new Akun("admin1", "admin123", "ADMIN"));

        // parameter terakhir = stok
        katalogAlat.add(new KatalogAlat("Tenda Rei Half Dome 2",       "Tenda",        "2 orang",       75000, 3));
        katalogAlat.add(new KatalogAlat("Tenda Consina Falcon",        "Tenda",        "4 orang",       100000, 2));
        katalogAlat.add(new KatalogAlat("Carrier Deuter 60L",          "Carrier",      "60 liter",      50000, 4));
        katalogAlat.add(new KatalogAlat("Carrier Eiger 45L",           "Carrier",      "45 liter",      40000, 3));
        katalogAlat.add(new KatalogAlat("Sleeping Bag Naturehike",     "Sleeping Bag", "Katun",         30000, 5));
        katalogAlat.add(new KatalogAlat("Sleeping Bag Consina Down",   "Sleeping Bag", "Bulu Angsa",    50000, 2));
    }
}