package pl.net.abakus.eremiza.framework;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.EventListener;

/* JADX INFO: loaded from: classes2.dex */
public class EventListenerList implements Serializable {
    private static final long serialVersionUID = -1794807300727759687L;
    protected transient Object[] listenerList = new Object[0];

    public synchronized <T extends EventListener> void remove(Class<T> cls, T t) {
        int i;
        if (t == null) {
            return;
        }
        int length = this.listenerList.length - 1;
        while (true) {
            if (length <= 0) {
                i = -1;
                break;
            }
            Object[] objArr = this.listenerList;
            i = length - 1;
            if (cls == objArr[i] && t.equals(objArr[length])) {
                break;
            } else {
                length -= 2;
            }
        }
        if (i >= 0) {
            int oldLen = this.listenerList.length;
            Object[] objArr2 = new Object[oldLen - 2];
            System.arraycopy(this.listenerList, 0, objArr2, 0, i);
            System.arraycopy(this.listenerList, i + 2, objArr2, i, (oldLen - i) - 2);
            this.listenerList = objArr2;
        }
    }

    public synchronized <T extends EventListener> void add(Class<T> cls, T t) {
        if (t == null) {
            return;
        }
        Object[] objArr = this.listenerList;
        Object[] objArr2 = new Object[objArr.length + 2];
        System.arraycopy(objArr, 0, objArr2, 0, objArr.length);
        Object[] objArr3 = this.listenerList;
        objArr2[objArr3.length] = cls;
        objArr2[objArr3.length + 1] = t;
        this.listenerList = objArr2;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T extends EventListener> T[] getListeners(Class<T> cls) {
        int listenerCount = getListenerCount(cls);
        T[] tArr = (T[]) ((EventListener[]) Array.newInstance((Class<?>) cls, listenerCount));
        if (listenerCount > 0) {
            int i = 0;
            int i2 = 0;
            while (i < listenerCount) {
                Object[] objArr = this.listenerList;
                if (objArr[i2] == cls) {
                    @SuppressWarnings("unchecked")
                    T listener = (T) objArr[i2 + 1];
                    tArr[(listenerCount - 1) - i] = listener;
                    i++;
                }
                i2 += 2;
            }
        }
        return tArr;
    }

    public String toString() {
        String str = "EventListenerList: " + getListenerCount() + " listeners:";
        for (int i = 0; i < this.listenerList.length; i += 2) {
            str = str + " type " + ((Class) this.listenerList[i]).getName() + " listener " + this.listenerList[i + 1].toString();
        }
        return str;
    }

    public Object[] getListenerList() {
        return this.listenerList;
    }

    public int getListenerCount(Class<?> cls) {
        int i = 0;
        int i2 = 0;
        while (true) {
            Object[] objArr = this.listenerList;
            if (i >= objArr.length) {
                return i2;
            }
            if (objArr[i] == cls) {
                i2++;
            }
            i += 2;
        }
    }

    public int getListenerCount() {
        return this.listenerList.length >> 1;
    }

    private void writeObject(ObjectOutputStream objectOutputStream) throws IOException {
        objectOutputStream.defaultWriteObject();
        int i = 0;
        while (true) {
            Object[] objArr = this.listenerList;
            if (i < objArr.length) {
                Object obj = objArr[i + 1];
                if (obj != null && (obj instanceof Serializable)) {
                    objectOutputStream.writeObject(objArr[i]);
                    objectOutputStream.writeObject(obj);
                }
                i += 2;
            } else {
                objectOutputStream.writeObject(null);
                return;
            }
        }
    }

    private void readObject(ObjectInputStream objectInputStream) throws ClassNotFoundException, IOException {
        objectInputStream.defaultReadObject();
        ArrayList arrayList = new ArrayList();
        while (true) {
            Object object = objectInputStream.readObject();
            if (object != null) {
                arrayList.add(object);
                arrayList.add(objectInputStream.readObject());
            } else {
                this.listenerList = arrayList.toArray();
                return;
            }
        }
    }
}
