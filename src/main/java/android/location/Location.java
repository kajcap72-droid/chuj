package android.location;

public class Location {
    private double latitude;
    private double longitude;
    private float accuracy;
    private float speed;
    private float bearing;
    private long time;

    public Location(String provider) {}

    public double getLatitude() { return latitude; }
    public void setLatitude(double lat) { this.latitude = lat; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double lon) { this.longitude = lon; }
    public float getAccuracy() { return accuracy; }
    public void setAccuracy(float acc) { this.accuracy = acc; }
    public float getSpeed() { return speed; }
    public void setSpeed(float spd) { this.speed = spd; }
    public float getBearing() { return bearing; }
    public void setBearing(float brg) { this.bearing = brg; }
    public long getTime() { return time; }
    public void setTime(long t) { this.time = t; }
    public float distanceTo(Location dest) { return 0f; }
}
