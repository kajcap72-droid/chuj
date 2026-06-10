package pl.net.abakus.eremiza.model;

/* JADX INFO: loaded from: classes2.dex */
public class UserSecurityLevel {
    private boolean has2Fa;
    private boolean hasCrypt;

    public UserSecurityLevel() {
    }

    public UserSecurityLevel(boolean z, boolean z2) {
        this.hasCrypt = z;
        this.has2Fa = z2;
    }

    public boolean getHasCrypt() {
        return this.hasCrypt;
    }

    public void setHasCrypt(boolean z) {
        this.hasCrypt = z;
    }

    public boolean getHas2Fa() {
        return this.has2Fa;
    }

    public void setHas2Fa(boolean z) {
        this.has2Fa = z;
    }
}
