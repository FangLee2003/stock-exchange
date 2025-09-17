package com.tcmarket.websocket.dto;

import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;
//@Getter
//@Setter
public class TransactionTradeRequest {
    private String id;
    private UUID tranAccId;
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
    private Timestamp openTime;
    private Timestamp closeTime;
    private String reason;
//    private Timestamp createdDate;
//    private Timestamp updatedDate;
//    private Timestamp deletedDate;

    public TransactionTradeRequest(String id, UUID tranAccId, String symbol, Double volume, String side, Double openPrice, Double currentPrice, Double stopLoss, Double takeProfit, Double swap, Double commission, Double profit, Double activationPrice, Timestamp openTime, Timestamp closeTime, String reason) {
        this.id = id;
        this.tranAccId = tranAccId;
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
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.reason = reason;
    }

    @Override
    public String toString() {
        return "TransactionTradeRequest{" +
                "id='" + id + '\'' +
                ", tranAccId=" + tranAccId +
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
                ", openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", reason='" + reason + '\'' +
                '}';
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public UUID getTranAccId() {
        return tranAccId;
    }

    public void setTranAccId(UUID tranAccId) {
        this.tranAccId = tranAccId;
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

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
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

    public Double getProfit() {
        return profit;
    }

    public void setProfit(Double profit) {
        this.profit = profit;
    }

    public Double getActivationPrice() {
        return activationPrice;
    }

    public void setActivationPrice(Double activationPrice) {
        this.activationPrice = activationPrice;
    }

    public Timestamp getOpenTime() {
        return openTime;
    }

    public void setOpenTime(Timestamp openTime) {
        this.openTime = openTime;
    }

    public Timestamp getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(Timestamp closeTime) {
        this.closeTime = closeTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
