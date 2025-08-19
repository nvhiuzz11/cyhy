package com.gjiazhe.wavesidebar;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class LeftPositionActivity extends AppCompatActivity {
    private ArrayList<Contact> contacts = new ArrayList<>();
    private RecyclerView rvContacts;
    private WaveSideBar sideBar;

    private void initView() {
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        initData();
        initView();
    }

    private void initData() {
        this.contacts.addAll(Contact.getChineseContacts());
    }
}
