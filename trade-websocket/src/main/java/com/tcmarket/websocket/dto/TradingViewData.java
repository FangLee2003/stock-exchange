package com.tcmarket.websocket.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TradingViewData {
    private String symbol;
    private String exchange;
    private Double bid;
    private Double ask;
    private Double volume;
    private Double chp;
    private Double ch;

    public TradingViewData(String symbol, String exchange, Double bid, Double ask, Double volume, Double chp, Double ch) {
        this.symbol = symbol;
        this.exchange = exchange;
        this.bid = bid;
        this.ask = ask;
        this.volume = volume;
        this.chp = chp;
        this.ch = ch;
    }

    @Override
    public String toString() {
        return "{" +
                "symbol='" + symbol + '\'' +
                ", exchange='" + exchange + '\'' +
                ", bid=" + bid +
                ", ask=" + ask +
                ", volume=" + volume +
                ", chp=" + chp +
                ", ch=" + ch +
                '}';
    }
}
