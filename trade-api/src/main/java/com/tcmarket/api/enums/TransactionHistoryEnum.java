package com.tcmarket.api.enums;

import lombok.Getter;

@Getter
public enum TransactionHistoryEnum {


    //deposit,widthdraw, buy,sell,internal,bonus
    DEPOSIT("DEPOSIT","nạp tiền"),
    WITHDRAW("WITHDRAW","rút tiền"),
    BUY("BUY","lệnh mua"),
    SELL("SELL","lệnh bán"),
    INTERNAL("INTERNAL","chuyển tiền nội bộ"),
    BONUS("BONUS","Cộng tiền / Trừ tiền")
    ;
    private String type;
    private String description;
    TransactionHistoryEnum(String type, String description){
        this.type = type;
        this.description = description;
    }
}
