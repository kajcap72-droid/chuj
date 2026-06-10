package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum LocationAccuracy {
    UNKNOWN("Nieznana", 0),
    COUNTRY("Kraj", 1),
    VOIVODESHIP("Województwo", 2),
    DISTRICT("Powiat", 3),
    MUNICIPALITY("Gmina", 4),
    LOCALITY("Miejscowość", 5),
    STREET("Ulica", 6),
    NEAREST_ADDRESS_POINT("Najbliższy punkt adresowy", 7),
    ADDRESS_POINT_OSM("Punkt adresowy z OSM", 8),
    ADDRESS_POINT_EMUIA("Punkt adresowy z EMUiA", 9),
    MANUAL("Wpisane ręcznie", 10),
    TERMINAL("Ustawione przez urządzenie (terminal)", 11),
    ADDRESS_POINT_SIWCPR("Punkt adresowy z SI WCPR", 12);

    private final String description;
    private final int number;

    LocationAccuracy(String str, int i) {
        this.description = str;
        this.number = i;
    }

    public int getNumber() {
        return this.number;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.description;
    }

    public static LocationAccuracy fromNumber(int i) {
        for (LocationAccuracy locationAccuracy : values()) {
            if (locationAccuracy.getNumber() == i) {
                return locationAccuracy;
            }
        }
        return null;
    }
}
