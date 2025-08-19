package com.github.gzuliyujiang.wheelpicker.contract;

import com.github.gzuliyujiang.wheelpicker.entity.CityEntity;
import com.github.gzuliyujiang.wheelpicker.entity.CountyEntity;
import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity;

/* loaded from: classes.dex */
public interface OnAddressPickedListener {
    void onAddressPicked(ProvinceEntity province, CityEntity city, CountyEntity county);
}
