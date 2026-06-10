package pl.net.abakus.eremiza;

import android.app.Fragment;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import pl.net.abakus.eremiza.framework.FontSizeAdapter;
import pl.net.abakus.eremiza.framework.FragmentContainer;
import pl.net.abakus.eremiza.framework.Operations;
import pl.net.abakus.eremiza.framework.Utils;
import pl.net.abakus.eremiza.model.BaseUser;
import pl.net.abakus.eremiza.model.enums.BsisKind;
import pl.net.abakus.eremiza.settings.SettingsFragment;

/* JADX INFO: loaded from: classes2.dex */
public class NavigationDrawerFragment extends Fragment {
    private static final String STATE_SELECTED_POSITION = "selected_navigation_drawer_position";
    private NavigationDrawerCallbacks activityCallbacks;
    private NavigationFragmentContainer container;
    private int currentSelectedPosition = 0;
    private DrawerLayout drawerLayout;
    private ListView drawerListView;
    private ActionBarDrawerToggle drawerToggle;
    private View fragmentContainerView;
    private boolean fromSavedInstanceState;
    private TextView textViewPassChangeDays;

    public interface NavigationDrawerCallbacks {
        void onCheckPermissions(boolean z);

        void onCloseApplication();

        int onGetFragmentPosition(int i);

        void onNavigationDrawerItemSelected(int i, boolean z, Integer num);

        void onShowAboutDialog();

        void onShowNewUser(BaseUser baseUser, Integer num);

        void onShowPreviousFragment();

        void onSynchronizeTask();
    }

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        NavigationFragmentContainer navigationFragmentContainer = new NavigationFragmentContainer();
        this.container = navigationFragmentContainer;
        navigationFragmentContainer.addFragment(MainMenuFragment.class, getString(R.string.title_section_menu));
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getBsisKind() == BsisKind.VEHICLE) {
            this.container.addFragment(StatusesFragment.class, getString(R.string.title_section_statuses));
        } else {
            this.container.addFragment(NotesFragment.class, getString(R.string.title_section_notes));
        }
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getCcOrgId() != null) {
            this.container.addFragment(NotificationsFragment.class, getString(R.string.title_section_notifications));
        }
        this.container.addFragment(SettingsFragment.class, getString(R.string.title_section_settings));
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getOrgAdmin()) {
            this.container.addFragment(AdminFragment.class, getString(R.string.title_section_admin));
        }
        this.container.addFragment(MapFragment.class, getString(R.string.title_section_map), false);
        this.container.addFragment(AlarmsFragment.class, getString(R.string.title_section_alarms), false);
        this.container.addFragment(ChatMessagesFragment.class, getString(R.string.title_section_chat_messages), false);
        this.container.addFragment(GpsInfoFragment.class, getString(R.string.title_section_gps_info), false);
        if (bundle != null) {
            this.fromSavedInstanceState = true;
            this.currentSelectedPosition = bundle.getInt(STATE_SELECTED_POSITION);
        }
    }

    @Override // android.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        View viewInflate = layoutInflater.inflate(R.layout.fragment_navigation_drawer, viewGroup, false);
        this.textViewPassChangeDays = (TextView) viewInflate.findViewById(R.id.textViewPassChangeDays);
        ListView listView = (ListView) viewInflate.findViewById(R.id.listViewDrawer);
        this.drawerListView = listView;
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: pl.net.abakus.eremiza.NavigationDrawerFragment.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
                if (NavigationDrawerFragment.this.currentSelectedPosition != j) {
                    NavigationDrawerFragment.this.internalSelectItem((int) j, true);
                } else if (NavigationDrawerFragment.this.drawerLayout != null) {
                    NavigationDrawerFragment.this.drawerLayout.closeDrawer(NavigationDrawerFragment.this.fragmentContainerView);
                }
            }
        });
        this.drawerListView.setAdapter((ListAdapter) new NavigationDrawerAdapter(this.container, getActivity(), android.R.layout.simple_list_item_activated_1, android.R.id.text1, (String[]) Utils.concatArrays(this.container.getDrawerNameArray(), new String[]{getString(R.string.action_about), getString(R.string.action_logout), getString(R.string.action_close)})));
        this.drawerListView.setItemChecked(this.currentSelectedPosition < this.container.getDrawerNameArray().length ? this.currentSelectedPosition : -1, true);
        return viewInflate;
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        setHasOptionsMenu(true);
        if (this.fromSavedInstanceState) {
            return;
        }
        internalSelectItem(this.currentSelectedPosition, false);
    }

    @Override // android.app.Fragment
    public void onStart() {
        super.onStart();
        if (Operations.getInstance().getCurrentUser() != null && Operations.getInstance().getCurrentUser().getPassChangeDays() != null) {
            this.textViewPassChangeDays.setVisibility(0);
            this.textViewPassChangeDays.setText(getString(R.string.pass_change_days, Operations.getInstance().getCurrentUser().getPassChangeDays()));
        } else {
            this.textViewPassChangeDays.setVisibility(8);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // android.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        try {
            this.activityCallbacks = (NavigationDrawerCallbacks) context;
        } catch (ClassCastException unused) {
            throw new ClassCastException("Activity must implement NavigationDrawerCallbacks.");
        }
    }

    @Override // android.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.activityCallbacks = null;
    }

    @Override // android.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt(STATE_SELECTED_POSITION, this.currentSelectedPosition);
    }

    @Override // android.app.Fragment, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        this.drawerToggle.onConfigurationChanged(configuration);
    }

    @Override // android.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        return this.drawerToggle.onOptionsItemSelected(menuItem) || super.onOptionsItemSelected(menuItem);
    }

    public NavigationFragmentContainer getContainer() {
        return this.container;
    }

    public void setUp(int i, Toolbar toolbar, DrawerLayout drawerLayout) {
        this.fragmentContainerView = getActivity().findViewById(i);
        this.drawerLayout = drawerLayout;
        drawerLayout.setDrawerShadow(R.drawable.drawer_shadow, GravityCompat.START);
        this.drawerToggle = new ActionBarDrawerToggle(getActivity(), this.drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        this.drawerLayout.post(new Runnable() { // from class: pl.net.abakus.eremiza.NavigationDrawerFragment.2
            @Override // java.lang.Runnable
            public void run() {
                NavigationDrawerFragment.this.drawerToggle.syncState();
            }
        });
        this.drawerLayout.addDrawerListener(this.drawerToggle);
    }

    public void addItem(Fragment fragment) {
        if (fragment != null) {
            this.container.addFragment(fragment);
        }
    }

    public void selectItem(String str, Fragment fragment) {
        selectItem(this.container.getFragmentPosition(str), fragment);
    }

    public void selectItem(int i, Fragment fragment) {
        if (i < this.container.getFragmentCount()) {
            this.currentSelectedPosition = i;
            addItem(fragment);
            ListView listView = this.drawerListView;
            if (listView != null) {
                if (i >= this.container.getDrawerNameArray().length) {
                    i = -1;
                }
                listView.setItemChecked(i, true);
            }
        } else {
            ListView listView2 = this.drawerListView;
            if (listView2 != null) {
                listView2.setItemChecked(this.currentSelectedPosition < this.container.getDrawerNameArray().length ? this.currentSelectedPosition : -1, true);
            }
        }
        DrawerLayout drawerLayout = this.drawerLayout;
        if (drawerLayout != null) {
            drawerLayout.closeDrawer(this.fragmentContainerView);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void internalSelectItem(int i, boolean z) {
        selectItem(i, (Fragment) null);
        int fragmentCount = this.container.getFragmentCount();
        NavigationDrawerCallbacks navigationDrawerCallbacks = this.activityCallbacks;
        if (navigationDrawerCallbacks != null) {
            if (i == fragmentCount) {
                navigationDrawerCallbacks.onShowAboutDialog();
                return;
            }
            if (i == fragmentCount + 1) {
                Operations.getInstance().logout(false, null);
            } else if (i == fragmentCount + 2) {
                navigationDrawerCallbacks.onCloseApplication();
            } else {
                navigationDrawerCallbacks.onNavigationDrawerItemSelected(i, z, null);
            }
        }
    }

    private class NavigationDrawerAdapter extends FontSizeAdapter<String> {
        private int drawablePadding;
        private int fragmentCount;
        private int nameArrayLength;

        public NavigationDrawerAdapter(NavigationFragmentContainer navigationFragmentContainer, Context context, int i, int i2, String[] strArr) {
            super(context, i, i2, strArr);
            this.fragmentCount = navigationFragmentContainer.getFragmentCount();
            this.nameArrayLength = navigationFragmentContainer.getDrawerNameArray().length;
            this.drawablePadding = (int) (context.getResources().getDisplayMetrics().density * 7.5f);
        }

        @Override // pl.net.abakus.eremiza.framework.FontSizeAdapter, android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            TextView textView = (TextView) super.getView(i, view, viewGroup);
            setIcon(textView);
            return textView;
        }

        @Override // pl.net.abakus.eremiza.framework.FontSizeAdapter, android.widget.ArrayAdapter, android.widget.BaseAdapter, android.widget.SpinnerAdapter
        public View getDropDownView(int i, View view, ViewGroup viewGroup) {
            TextView textView = (TextView) super.getDropDownView(i, view, viewGroup);
            setIcon(textView);
            return textView;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public long getItemId(int i) {
            return i < this.nameArrayLength ? i : i + (this.fragmentCount - r0);
        }

        public void setIcon(TextView textView) {
            textView.setCompoundDrawablePadding(this.drawablePadding);
            if (NavigationDrawerFragment.this.getString(R.string.title_section_menu).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_main, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_map).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_map, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_alarms).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_alarms, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_chat_messages).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_chat_messages, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_notes).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_notes, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_notifications).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_notifications, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_statuses).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_statuses, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_gps_info).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_gps, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_settings).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_settings, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.title_section_admin).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_admin, 0, 0, 0);
                return;
            }
            if (NavigationDrawerFragment.this.getString(R.string.action_about).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_about, 0, 0, 0);
            } else if (NavigationDrawerFragment.this.getString(R.string.action_logout).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_logout, 0, 0, 0);
            } else if (NavigationDrawerFragment.this.getString(R.string.action_close).contentEquals(textView.getText())) {
                textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.menu_close, 0, 0, 0);
            }
        }
    }

    public class NavigationFragmentContainer extends FragmentContainer<Fragment> {
        private FragmentContainer<Fragment>.FragmentEncapsulator noteEdit;

        public NavigationFragmentContainer() {
            this.noteEdit = new FragmentContainer.FragmentEncapsulator(this, NoteEditFragment.class, NotesFragment.class, NavigationDrawerFragment.this.getString(R.string.new_note));
        }

        @Override // pl.net.abakus.eremiza.framework.FragmentContainer
        public void addFragment(Fragment fragment) {
            if (!this.noteEdit.isInstantiated() && this.noteEdit.getPrototype().equals(fragment.getClass())) {
                this.noteEdit.setFragment(fragment);
            } else {
                super.addFragment(fragment);
            }
        }

        @Override // pl.net.abakus.eremiza.framework.FragmentContainer
        public int getFragmentPosition(String str) {
            if (this.noteEdit.getName().equals(str)) {
                for (int i = 0; i < this.fragmentList.size(); i++) {
                    if (this.noteEdit.isParent(this.fragmentList.get(i).getPrototype())) {
                        return i;
                    }
                }
            }
            return super.getFragmentPosition(str);
        }

        public Fragment getNoteEditFragment() {
            return this.noteEdit.getFragment();
        }

        public String getNoteEditName() {
            return this.noteEdit.getName();
        }
    }
}
