package com.aib.allindianbullion.data.network;

import com.google.gson.annotations.SerializedName;

public class MetalsLiveResponse {

    // metals.live/api/spot returns array of objects:
    // [ {"metal":"gold","price":3200.5}, {"metal":"silver","price":32.5} ]

    @SerializedName("metal")
    public String metal;

    @SerializedName("price")
    public double price;   // price in USD per troy oz
}
