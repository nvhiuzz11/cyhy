package com.github.gzuliyujiang.wheelpicker.utility;

import android.text.TextUtils;
import com.github.gzuliyujiang.dialog.DialogLog;
import com.github.gzuliyujiang.wheelpicker.contract.AddressParser;
import com.github.gzuliyujiang.wheelpicker.entity.CityEntity;
import com.github.gzuliyujiang.wheelpicker.entity.CountyEntity;
import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AddressJsonParser implements AddressParser {
    private final Builder builder;

    public AddressJsonParser() {
        this(new Builder());
    }

    public AddressJsonParser(Builder builder) {
        this.builder = builder;
    }

    @Override // com.github.gzuliyujiang.wheelpicker.contract.AddressParser
    public List<ProvinceEntity> parseData(String text) {
        try {
            return parseProvince(new JSONArray(text));
        } catch (JSONException e) {
            DialogLog.print(e);
            return new ArrayList();
        }
    }

    private List<ProvinceEntity> parseProvince(JSONArray provinceArray) {
        ArrayList arrayList = new ArrayList();
        int length = provinceArray.length();
        for (int i = 0; i < length; i++) {
            ProvinceEntity provinceEntity = new ProvinceEntity();
            JSONObject jSONObjectOptJSONObject = provinceArray.optJSONObject(i);
            provinceEntity.setCode(jSONObjectOptJSONObject.optString(this.builder.provinceCodeField));
            provinceEntity.setName(jSONObjectOptJSONObject.optString(this.builder.provinceNameField));
            provinceEntity.setCityList(new ArrayList());
            parseCity(provinceEntity, jSONObjectOptJSONObject.optJSONArray(this.builder.provinceChildField));
            arrayList.add(provinceEntity);
        }
        return arrayList;
    }

    private void parseCity(ProvinceEntity provinceEntity, JSONArray cityArray) {
        if (cityArray == null || cityArray.length() == 0) {
            return;
        }
        int length = cityArray.length();
        for (int i = 0; i < length; i++) {
            CityEntity cityEntity = new CityEntity();
            JSONObject jSONObjectOptJSONObject = cityArray.optJSONObject(i);
            cityEntity.setCode(jSONObjectOptJSONObject.optString(this.builder.cityCodeField));
            cityEntity.setName(jSONObjectOptJSONObject.optString(this.builder.cityNameField));
            cityEntity.setCountyList(new ArrayList());
            provinceEntity.getCityList().add(cityEntity);
            parseCounty(cityEntity, jSONObjectOptJSONObject.optJSONArray(this.builder.cityChildField));
        }
    }

    private void parseCounty(CityEntity cityEntity, JSONArray countyArray) {
        if (countyArray == null || countyArray.length() == 0) {
            return;
        }
        int length = countyArray.length();
        for (int i = 0; i < length; i++) {
            CountyEntity countyEntity = new CountyEntity();
            JSONObject jSONObjectOptJSONObject = countyArray.optJSONObject(i);
            countyEntity.setCode(jSONObjectOptJSONObject.optString(this.builder.countyCodeField));
            countyEntity.setName(jSONObjectOptJSONObject.optString(this.builder.countyNameField));
            cityEntity.getCountyList().add(countyEntity);
        }
    }

    public static class Builder {
        private String provinceCodeField = "code";
        private String provinceNameField = "name";
        private String provinceChildField = "cityList";
        private String cityCodeField = "code";
        private String cityNameField = "name";
        private String cityChildField = "areaList";
        private String countyCodeField = "code";
        private String countyNameField = "name";

        public Builder provinceCodeField(String provinceCodeField) {
            if (TextUtils.isEmpty(provinceCodeField)) {
                return this;
            }
            this.provinceCodeField = provinceCodeField;
            return this;
        }

        public Builder provinceNameField(String provinceNameField) {
            if (TextUtils.isEmpty(provinceNameField)) {
                return this;
            }
            this.provinceNameField = provinceNameField;
            return this;
        }

        public Builder provinceChildField(String provinceChildField) {
            if (TextUtils.isEmpty(provinceChildField)) {
                return this;
            }
            this.provinceChildField = provinceChildField;
            return this;
        }

        public Builder cityCodeField(String cityCodeField) {
            if (TextUtils.isEmpty(cityCodeField)) {
                return this;
            }
            this.cityCodeField = cityCodeField;
            return this;
        }

        public Builder cityNameField(String cityNameField) {
            if (TextUtils.isEmpty(cityNameField)) {
                return this;
            }
            this.cityNameField = cityNameField;
            return this;
        }

        public Builder cityChildField(String cityChildField) {
            if (TextUtils.isEmpty(cityChildField)) {
                return this;
            }
            this.cityChildField = cityChildField;
            return this;
        }

        public Builder countyCodeField(String countyCodeField) {
            if (TextUtils.isEmpty(countyCodeField)) {
                return this;
            }
            this.countyCodeField = countyCodeField;
            return this;
        }

        public Builder countyNameField(String countyNameField) {
            if (TextUtils.isEmpty(countyNameField)) {
                return this;
            }
            this.countyNameField = countyNameField;
            return this;
        }

        public AddressJsonParser build() {
            return new AddressJsonParser(this);
        }
    }
}
