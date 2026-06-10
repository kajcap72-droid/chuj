package pl.net.abakus.eremiza.framework;

/* JADX INFO: loaded from: classes2.dex */
public class Encapsulator<T> {
    private T object;

    public Encapsulator() {
    }

    public Encapsulator(T t) {
        this.object = t;
    }

    public T getObject() {
        return this.object;
    }

    public void setObject(T t) {
        this.object = t;
    }
}
