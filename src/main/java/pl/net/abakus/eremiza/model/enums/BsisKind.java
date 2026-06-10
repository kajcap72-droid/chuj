package pl.net.abakus.eremiza.model.enums;

/* JADX INFO: loaded from: classes2.dex */
public enum BsisKind {
    PERSON("Osoba", 1),
    VEHICLE("Pojazd", 2),
    EQUIPMENT("Sprzęt", 3);

    private final String description;
    private final int number;

    BsisKind(String str, int i) {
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

    public static BsisKind fromNumber(int i) {
        for (BsisKind bsisKind : values()) {
            if (bsisKind.getNumber() == i) {
                return bsisKind;
            }
        }
        return null;
    }
}
