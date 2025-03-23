package com.sap.charging.server.api.v1;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import static java.lang.Math.max;

public class PriceRange {
    public double startPrice;
    public double maxKW;
    @JsonCreator
    public PriceRange(@JsonProperty(value = "startPrice",required = true) double startPrice, @JsonProperty(value = "maxKW",required = true) double maxKW) {
        this.startPrice = startPrice;
        this.maxKW = max(maxKW,0);
    }
}


