package com.github.gzuliyujiang.wheelpicker.impl;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import com.github.gzuliyujiang.wheelpicker.contract.AddressLoader;
import com.github.gzuliyujiang.wheelpicker.contract.AddressParser;
import com.github.gzuliyujiang.wheelpicker.contract.AddressReceiver;
import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

/* loaded from: classes.dex */
public class AssetAddressLoader implements AddressLoader {
    private final Context context;
    private final String path;

    public AssetAddressLoader(Context context, String path) {
        this.context = context;
        this.path = path;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.AddressLoader
    public void loadJson(final AddressReceiver receiver, final AddressParser parser) {
        Executors.newSingleThreadExecutor().execute(new Runnable() { // from class: com.github.gzuliyujiang.wheelpicker.impl.AssetAddressLoader.1
            @Override // java.lang.Runnable
            public void run() throws IOException {
                final List<ProvinceEntity> data;
                String strLoadFromAssets = AssetAddressLoader.this.loadFromAssets();
                if (TextUtils.isEmpty(strLoadFromAssets)) {
                    data = new ArrayList<>();
                } else {
                    data = parser.parseData(strLoadFromAssets);
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.github.gzuliyujiang.wheelpicker.impl.AssetAddressLoader.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        receiver.onAddressReceived(data);
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String loadFromAssets() throws IOException {
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(this.context.getAssets().open(this.path)));
            while (true) {
                try {
                    String line = bufferedReader.readLine();
                    if (line != null) {
                        sb.append(line);
                    } else {
                        bufferedReader.close();
                        return sb.toString();
                    }
                } finally {
                }
            }
        } catch (IOException unused) {
            return "";
        }
    }
}
