package edu.uph.m23si1.aplikasipertama.model;

import com.google.gson.annotations.SerializedName;

public class Kota {
    @SerializedName("code")
    private String code;

    @SerializedName("name")
    private String name;

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
