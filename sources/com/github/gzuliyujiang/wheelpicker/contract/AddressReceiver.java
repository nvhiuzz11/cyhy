package com.github.gzuliyujiang.wheelpicker.contract;

import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity;
import java.util.List;

/* loaded from: classes.dex */
public interface AddressReceiver {
    void onAddressReceived(List<ProvinceEntity> data);
}
