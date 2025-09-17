package com.tcmarket.websocket.dto;


import com.tcmarket.websocket.enums.TransactionTradeSideEnum;

import java.sql.Timestamp;


public class Order implements Comparable<Order> {

    private String id; // TC + transaction_account + System.nanoTime();
    private String transId;
    private String symbol;
    private Double volume;

    private String side;
    private Double openPrice;
    private Double currentPrice;

    private Double stopLoss;
    private Double takeProfit;
    private Double swap;
    private Double commission;

    private Double profit;
    private Double activationPrice;
    private String reason;

    private Long openTime;
    private Long closeTime;

    private Double margin;

    private Double contractSize;
    private Double leverage;

    private String sideBefore;

    public Order() {
    }


    public Order(String id, String transId, String symbol, Double volume, String side, Double openPrice, Double currentPrice, Double stopLoss, Double takeProfit, Double swap, Double commission, Double profit, Double activationPrice, String reason, Long openTime, Long closeTime, Double margin, Double contractSize, Double leverage, String sideBefore) {
        this.id = id;
        this.transId = transId;
        this.symbol = symbol;
        this.volume = volume;
        this.side = side;
        this.openPrice = openPrice;
        this.currentPrice = currentPrice;
        this.stopLoss = stopLoss;
        this.takeProfit = takeProfit;
        this.swap = swap;
        this.commission = commission;
        this.profit = profit;
        this.activationPrice = activationPrice;
        this.reason = reason;
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.margin = margin;
        this.contractSize = contractSize;
        this.leverage = leverage;
        this.sideBefore = sideBefore;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Double getProfit() {

        return profit;
    }

    public void setProfit(Double profit) {
        this.profit = (double) Math.round(profit * 100) / 100;
    }

    public String getTransId() {
        return transId;
    }

    public void setTransId(String transId) {
        this.transId = transId;
    }

    public String getCode() {
        return symbol;
    }

    public void setCode(String code) {
        this.symbol = code;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Double getVolume() {
        return volume;
    }

    public void setVolume(Double volume) {
        this.volume = volume;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public Double getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(Double openPrice) {
        this.openPrice = openPrice;
    }

    public Double getStopLoss() {
        return stopLoss;
    }

    public void setStopLoss(Double stopLoss) {
        this.stopLoss = stopLoss;
    }

    public Double getTakeProfit() {
        return takeProfit;
    }

    public void setTakeProfit(Double takeProfit) {
        this.takeProfit = takeProfit;
    }

    public Double getSwap() {
        return swap;
    }

    public void setSwap(Double swap) {
        this.swap = swap;
    }

    public Double getCommission() {
        return commission;
    }

    public void setCommission(Double commission) {
        this.commission = commission;
    }

    public Double getActivationPrice() {
        return activationPrice;
    }

    public void setActivationPrice(Double activationPrice) {
        this.activationPrice = activationPrice;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getOpenTime() {

        return openTime;
    }

    public void setOpenTime(Long openTime) {
        this.openTime = openTime;
    }

    public Long getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(Long closeTime) {
        this.closeTime = closeTime;
    }

    public Double getMargin() {
        return margin;
    }

    public void setMargin(Double margin) {
        this.margin = margin;
    }

    public Double getContractSize() {
        return contractSize;
    }

    public void setContractSize(Double contractSize) {
        this.contractSize = contractSize;
    }

    public Double getLeverage() {
        return leverage;
    }

    public void setLeverage(Double leverage) {
        this.leverage = leverage;
    }

    public String getSideBefore() {
        return sideBefore;
    }

    public void setSideBefore(String sideBefore) {
        this.sideBefore = sideBefore;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", transId='" + transId + '\'' +
                ", symbol='" + symbol + '\'' +
                ", volume=" + volume +
                ", side='" + side + '\'' +
                ", openPrice=" + openPrice +
                ", currentPrice=" + currentPrice +
                ", stopLoss=" + stopLoss +
                ", takeProfit=" + takeProfit +
                ", swap=" + swap +
                ", commission=" + commission +
                ", profit=" + profit +
                ", activationPrice=" + activationPrice +
                ", reason='" + reason + '\'' +
                ", openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", margin=" + margin +
                ", contractSize=" + contractSize +
                ", leverage=" + leverage +
                ", sideBefore='" + sideBefore + '\'' +
                '}';
    }

    @Override
    public int compareTo(Order o) {
        return this.getId().compareTo(o.getId());
    }

    public void updatePrice(double currentPrice) {
        if (currentPrice != this.currentPrice) {
            System.out.println("Updating order for " + transId + " on " + symbol + " at currentPrice: " + this.currentPrice + " at new price: " + currentPrice + ", Profit: " + (currentPrice - openPrice));
            this.currentPrice = currentPrice;
            if (TransactionTradeSideEnum.BUY.getSide().equals(this.getSide().toUpperCase())) {
                this.profit = (currentPrice - this.openPrice) * this.volume * this.contractSize;
            }
            if (TransactionTradeSideEnum.SELL.getSide().equals(this.getSide().toUpperCase())) {
                this.profit = (this.openPrice - currentPrice) * this.volume * this.contractSize;
            }

        }
    }
}
