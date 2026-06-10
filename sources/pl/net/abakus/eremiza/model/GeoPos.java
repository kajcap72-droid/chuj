package pl.net.abakus.eremiza.model;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes2.dex */
public class GeoPos implements Parcelable {
    public static final Parcelable.Creator<GeoPos> CREATOR = new Parcelable.Creator<GeoPos>() { // from class: pl.net.abakus.eremiza.model.GeoPos.1
        @Override // android.os.Parcelable.Creator
        public GeoPos createFromParcel(Parcel parcel) {
            return new GeoPos(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public GeoPos[] newArray(int i) {
            return new GeoPos[i];
        }
    };
    private String description;
    private double latitude;
    private double longitude;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public GeoPos() {
    }

    public GeoPos(double d, double d2) {
        this.latitude = d;
        this.longitude = d2;
        this.description = "";
    }

    public GeoPos(double d, double d2, String str) {
        this.latitude = d;
        this.longitude = d2;
        this.description = str;
    }

    public GeoPos(Parcel parcel) {
        setLatitude(parcel.readDouble());
        setLongitude(parcel.readDouble());
        setDescription(parcel.readString());
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeDouble(getLatitude());
        parcel.writeDouble(getLongitude());
        parcel.writeString(getDescription());
    }

    public double getLatitude() {
        return this.latitude;
    }

    public void setLatitude(double d) {
        this.latitude = d;
    }

    public double getLongitude() {
        return this.longitude;
    }

    public void setLongitude(double d) {
        this.longitude = d;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String str) {
        this.description = str;
    }

    public boolean locationEquals(GeoPos geoPos) {
        return geoPos != null && geoPos.getLatitude() == this.latitude && geoPos.getLongitude() == this.longitude;
    }
}
