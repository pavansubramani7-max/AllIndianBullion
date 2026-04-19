package com.aib.allindianbullion.data.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class GoldPriceOrgResponse {

    // data-asg.goldprice.org/dbXRates/USD returns:
    // { "ts":1234567890, "tsj":1234567890, "date":"...",
    //   "items": [ {"curr":"USD","xauPrice":3200.5,"xagPrice":32.5,"usdPrice":1.0}, ... ] }

    @SerializedName("ts")
    public long timestamp;

    @SerializedName("items")
    public List<Item> items;

    public static class Item {
        @SerializedName("curr")
        public String currency;

        @SerializedName("xauPrice")
        public double xauPrice;   // gold price in this currency per oz

        @SerializedName("xagPrice")
        public double xagPrice;   // silver price in this currency per oz

        @SerializedName("usdPrice")
        public double usdPrice;   // how many USD = 1 unit of this currency
    }
}
