package pl.net.abakus.eremiza.framework;

import android.app.Fragment;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class FragmentContainer<T extends Fragment> {
    protected String[] drawerNameArray;
    protected List<FragmentContainer<T>.FragmentEncapsulator> fragmentList = new ArrayList();

    public void addFragment(T t) {
        for (FragmentContainer<T>.FragmentEncapsulator fragmentEncapsulator : this.fragmentList) {
            if (!fragmentEncapsulator.isInstantiated() && fragmentEncapsulator.getPrototype().equals(t.getClass())) {
                fragmentEncapsulator.setFragment(t);
            }
        }
    }

    public void addFragment(Class<? extends T> cls, String str) {
        addFragment(cls, str, true);
    }

    public void addFragment(Class<? extends T> cls, String str, boolean z) {
        this.fragmentList.add(new FragmentEncapsulator(cls, str, z));
    }

    public T getFragment(int i) {
        if (i < this.fragmentList.size()) {
            return (T) this.fragmentList.get(i).getFragment();
        }
        return null;
    }

    public T getFragment(String str) {
        return (T) getFragment(getFragmentPosition(str));
    }

    public String getName(int i) {
        if (i < this.fragmentList.size()) {
            return this.fragmentList.get(i).getName();
        }
        return "";
    }

    public int getFragmentPosition(String str) {
        for (int i = 0; i < this.fragmentList.size(); i++) {
            if (this.fragmentList.get(i).getName().equals(str)) {
                return i;
            }
        }
        return 0;
    }

    public int getFragmentCount() {
        return this.fragmentList.size();
    }

    public String[] getDrawerNameArray() {
        String[] strArr = this.drawerNameArray;
        if (strArr == null || strArr.length == 0) {
            ArrayList arrayList = new ArrayList();
            for (FragmentContainer<T>.FragmentEncapsulator fragmentEncapsulator : this.fragmentList) {
                if (fragmentEncapsulator.isDrawerVisible()) {
                    arrayList.add(fragmentEncapsulator.getName());
                }
            }
            this.drawerNameArray = (String[]) arrayList.toArray(new String[0]);
        }
        return this.drawerNameArray;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public class FragmentEncapsulator {
        private boolean drawerVisible;
        private T fragment;
        private String name;
        private Class<? extends T> parentPrototype;
        private Class<? extends T> prototype;

        public FragmentEncapsulator(Class<? extends T> cls, String str, boolean z) {
            this.name = str;
            this.prototype = cls;
            this.drawerVisible = z;
        }

        public FragmentEncapsulator(FragmentContainer fragmentContainer, Class<? extends T> cls, Class<? extends T> cls2, String str) {
            this((Class) cls, str, false);
            this.parentPrototype = cls2;
        }

        public String getName() {
            return this.name;
        }

        public boolean isDrawerVisible() {
            return this.drawerVisible;
        }

        public Class<? extends T> getPrototype() {
            return this.prototype;
        }

        public T getFragment() {
            T t = this.fragment;
            if (t == null || t.getActivity() == null) {
                try {
                    this.fragment = this.prototype.newInstance();
                } catch (Exception e) {
                    Utils.log(e);
                }
            }
            return this.fragment;
        }

        public void setFragment(T t) {
            this.fragment = t;
        }

        public boolean isInstantiated() {
            return this.fragment != null;
        }

        public boolean isParent(Class<? extends T> cls) {
            Class<? extends T> cls2 = this.parentPrototype;
            return cls2 != null && cls2.equals(cls);
        }
    }
}
