package com.aib.allindianbullion.data.network;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class ExchangeRateResponse {

    // open.er-api.com/v6/latest/USD returns:
    // { "result":"success", "base_code":"USD", "rates":{"INR":84.5, ...} }

    @SerializedName("result")
    public String result;

    @SerializedName("base_code")
    public String baseCode;

    @SerializedName("rates")
    public Map<String, Double> rates;
}
