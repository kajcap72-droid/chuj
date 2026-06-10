package pl.net.abakus.eremiza.model.enums;

import androidx.core.view.PointerIconCompat;

/* JADX INFO: loaded from: classes2.dex */
public enum Permission {
    MAP_VEHICLE_POSITION(PointerIconCompat.TYPE_HAND),
    MAP_FIREMAN_POSITION(PointerIconCompat.TYPE_HELP),
    ALARM_REPORT(5002),
    ALARM_ADD_ALARM(5011),
    ALARM_ADD_TEST(5012),
    SHOW_DESCRIPTION(4022),
    GALLERY_ADD(7011);

    private final int number;

    Permission(int i) {
        this.number = i;
    }

    public int getNumber() {
        return this.number;
    }

    public static Permission fromNumber(int i) {
        for (Permission permission : values()) {
            if (permission.getNumber() == i) {
                return permission;
            }
        }
        return null;
    }
}
