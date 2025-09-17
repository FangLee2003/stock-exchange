package com.tcmarket.websocket.dto;

import lombok.Data;

@Data
public class VolumeTotal implements Comparable<VolumeTotal>{
    private String symbol;
    private Double volume;
    private Double margin;

    @Override
    public int compareTo(VolumeTotal o) {
        return this.symbol.compareTo(o.getSymbol());
    }
}
