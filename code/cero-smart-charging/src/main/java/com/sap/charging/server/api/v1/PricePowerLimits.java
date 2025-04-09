package com.sap.charging.server.api.v1;

import com.sap.charging.model.EnergyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

public class PricePowerLimits
{
    private static final Logger log = LoggerFactory.getLogger(PricePowerLimits.class);
    public double[] fuseLimits;
    public double[] maxKWLimits;
    private int slots;
    public PricePowerLimits(PriceSettings ps, List<Double> actualPrices, int slots){
        fuseLimits = new double[slots];
        maxKWLimits = new double[slots];
        for (int i = 0; i < slots; i++) {
            maxKWLimits[i] = Double.POSITIVE_INFINITY; // Assign infinity by default
            fuseLimits[i] = Double.POSITIVE_INFINITY;
        }
        for(int i=0;i<Math.min(actualPrices.size(),slots);i++){
            double price = actualPrices.get(i);
            for(PriceRange pr: ps.ranges){
                if(price > pr.startPrice){
                    maxKWLimits[i] = pr.maxKW;
                    break;
                }
            }
        }
        for(int i=0;i<slots;i++){
            fuseLimits[i] = EnergyUtil.calculateIFromP(maxKWLimits[i],3);
        }
        this.slots = slots;
        System.out.println("PricePowerLimits: " + Arrays.toString(maxKWLimits) + " slots, " + Arrays.toString(fuseLimits) + " fuse limits");
    }
    public PricePowerLimits(){
        fuseLimits = new double[96];
        maxKWLimits = new double[96];
        for (int i = 0; i < 96; i++) {
            maxKWLimits[i] = Double.POSITIVE_INFINITY; // Assign infinity by default
            fuseLimits[i] = Double.POSITIVE_INFINITY;
        }
    }
    public double getMaxPhaseCurrent(int slot){
        if(slot<0||slot>=slots)
            return Double.POSITIVE_INFINITY;
        return fuseLimits[slot];
    }
}
