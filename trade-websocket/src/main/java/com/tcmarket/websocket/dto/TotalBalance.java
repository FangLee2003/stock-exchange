package com.tcmarket.websocket.dto;

public class TotalBalance {

    private Double balance;
    private Double credit;
    private Double equity;
    private Double freeFunds;
    private Double margin;
    private Double marginLevel;
    private Double profit;


    public TotalBalance(Double balance, Double credit, Double equity, Double freeFunds, Double margin, Double marginLevel, Double profit) {
        this.balance = balance;
        this.credit = credit;
        this.equity = equity;
        this.freeFunds = freeFunds;
        this.margin = margin;
        this.marginLevel = marginLevel;
        this.profit = profit;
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
    }

    public Double getCredit() {
        return credit;
    }

    public void setCredit(Double credit) {
        this.credit = credit;
    }


    @Override
    public String toString() {
        return "TotalBalance{" + "balance=" + balance + ", credit=" + credit + ", equity=" + equity + ", freeFunds=" + freeFunds + ", margin=" + margin + ", marginLevel=" + marginLevel + ", profit=" + profit + '}';
    }

    public void updateTotalBalance(Double balance, Double marginCurrent,Order order) {
        this.balance = balance;
        if(this.profit > 0){
            if(order.getProfit() >0){
                this.profit = this.profit - order.getProfit();
            }else {
                this.profit = this.profit + order.getProfit();
            }
        } else {
            if(order.getProfit() >0){
                this.profit = this.profit + order.getProfit();
            }else {
                this.profit = this.profit - order.getProfit();
            }
        }
        this.equity = balance + this.credit + Math.abs(this.profit);
        this.margin = marginCurrent;
        this.freeFunds = this.equity - this.margin;
        if (this.margin == 0.0) {
            this.marginLevel = 0.0;
        } else {
            this.marginLevel = (this.equity / this.margin) * 100;
        }
    }

    public void updateTotalProfit(Double profit) {
        this.profit = profit;
        this.equity = this.balance + this.credit + profit;
        this.freeFunds = this.equity - this.margin;
        if (this.margin == 0.0) {
            this.marginLevel = 0.0;
        } else {
            this.marginLevel = (this.equity / this.margin) * 100;
        }

    }
    public void updateTotalProfitNew(Double profit,Double margin) {
        this.profit = profit;
        this.equity = this.balance + this.credit + profit;
        this.freeFunds = this.equity - this.margin;
        if (this.margin == 0.0) {
            this.marginLevel = 0.0;
        } else {
            this.marginLevel = (this.equity / this.margin) * 100;
        }

    }
}
