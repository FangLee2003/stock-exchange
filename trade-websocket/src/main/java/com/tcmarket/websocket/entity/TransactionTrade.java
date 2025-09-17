package com.tcmarket.websocket.entity;

import com.tcmarket.websocket.enums.TransactionTradeSideEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "transaction_trade", schema = "tcmarket")
public class TransactionTrade {
    @Id
    @Column(name = "id")
//    @GeneratedValue(generator = "uuid2")
//    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private String id;

    @Column(name = "trans_id")
    private UUID transId;

    @Column(name = "symbol")
    private String symbol;

    @Column(name = "volume")
    private Double volume;

    @Enumerated(EnumType.STRING)
    @Column(name = "side")
    private TransactionTradeSideEnum side;

    @Column(name = "open_price")
    private Double openPrice;

    @Column(name = "current_price")
    private Double currentPrice;
    //Cat lo
    @Column(name = "stop_loss")
    private Double stopLoss;

    //Chot loi
    @Column(name = "take_profit")
    private Double takeProfit;

    // Phi thue san qua dem
    @Column(name = "swap")
    private Double swap;

    // Hoa hong
    @Column(name = "commission")
    private Double commission;

    @Column(name = "profit")
    private Double profit;

    @Column(name = "activation_price")
    private Double activationPrice;

    @Column(name = "open_time")
    private Timestamp openTime;

    @Column(name = "close_time")
    private Timestamp closeTime;

    @Column(name = "reason")
    private String reason;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Column(name = "deleted_date")
    private Timestamp deletedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "side_before")
    private TransactionTradeSideEnum sideBefore;


}
