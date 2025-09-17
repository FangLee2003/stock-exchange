package com.tcmarket.api.dto.request;

public class TotalBalance {

    private Double balance;
    private Double credit;
    private Double equity;
    private Double freeFunds;
    private Double margin;
    private Double marginLevel;
    private Double profit;
//    private Double volume;

    public TotalBalance(Double balance, Double credit, Double equity, Double freeFunds, Double margin, Double marginLevel, Double profit) {
        this.balance = balance;
        this.credit = credit;
        this.equity = equity;
        this.freeFunds = freeFunds;
        this.margin = margin;
        this.marginLevel = marginLevel;
        this.profit = profit;
//        this.volume = volume;
    }

    public TotalBalance() {

    }


    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public Double getEquity() {
        return equity;
    }

    public void setEquity(Double equity) {
        this.equity = equity;
    }

    public Double getFreeFunds() {
        return freeFunds;
    }

    public void setFreeFunds(Double freeFunds) {
        this.freeFunds = freeFunds;
    }

    public Double getMargin() {
        return margin;
    }

    public void setMargin(Double margin) {
        this.margin = margin;
    }

    public Double getMarginLevel() {
        return marginLevel;
    }

    public void setMarginLevel(Double marginLevel) {
        this.marginLevel = marginLevel;
    }

    public Double getProfit() {
        return profit;
    }

    public void setProfit(Double profit) {
        this.profit = profit;
        ;
    }

    public Double getCredit() {
        return credit;
    }

    public void setCredit(Double credit) {
        this.credit = credit;
    }



    @Override
    public String toString() {
        return "TotalBalance{" +
                "balance=" + balance +
                ", credit=" + credit +
                ", equity=" + equity +
                ", freeFunds=" + freeFunds +
                ", margin=" + margin +
                ", marginLevel=" + marginLevel +
                ", profit=" + profit +
//                ", volume=" + volume +
                '}';
    }

    public void updateTotalBalance(Double balance) {
        this.balance = balance;
        this.equity = balance + this.credit + this.profit;
        this.freeFunds = this.equity - this.margin;
        if (this.equity == 0.0) {
            this.marginLevel = 0.0;
        } else {
            this.marginLevel = (this.equity / this.margin) * 100;
        }

    }
}
