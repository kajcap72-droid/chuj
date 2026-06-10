package pl.net.abakus.eremiza.model.enums;

import java.util.Locale;

/* JADX INFO: loaded from: classes2.dex */
public enum HydrantKinds {
    PILLAR("Naziemny"),
    UNDERGROUND("Podziemny"),
    WALL("Naścienny"),
    OTHER("Inny");

    private final String description;

    HydrantKinds(String str) {
        this.description = str;
    }

    @Override // java.lang.Enum
    public String toString() {
        return this.description;
    }

    public static HydrantKinds fromString(String str) {
        for (HydrantKinds hydrantKinds : values()) {
            if (str != null && hydrantKinds.toString().toLowerCase(Locale.getDefault()).equals(str.toLowerCase(Locale.getDefault()))) {
                return hydrantKinds;
            }
        }
        return OTHER;
    }
}
