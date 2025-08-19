package com.github.gzuliyujiang.wheelpicker.entity;

import com.github.gzuliyujiang.wheelview.contract.TextProvider;
import java.io.Serializable;
import java.util.Objects;

/* loaded from: classes.dex */
class AddressEntity implements TextProvider, Serializable {
    private String code;
    private String name;

    AddressEntity() {
    }

    public String getCode() {
        return this.code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override // com.github.gzuliyujiang.wheelview.contract.TextProvider
    public String provideText() {
        return this.name;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        AddressEntity addressEntity = (AddressEntity) o;
        return Objects.equals(this.code, addressEntity.code) && Objects.equals(this.name, addressEntity.name);
    }

    public int hashCode() {
        return Objects.hash(this.code, this.name);
    }

    public String toString() {
        return "AddressEntity{code='" + this.code + "', name='" + this.name + "'}";
    }
}
