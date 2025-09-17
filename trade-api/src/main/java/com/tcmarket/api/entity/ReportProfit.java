package com.tcmarket.api.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "report_profit",schema = "tcmarket")
public class ReportProfit {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "trans_id")
    private UUID transId;

    @Column(name = "balance")
    private Double balance;

    @Column(name = "credit")
    private Double credit;

    @Column(name = "equity")
    private Double equity;

    @Column(name = "free_funds")
    private Double freeFunds;

    @Column(name = "margin")
    private Double margin;

    @Column(name = "margin_level")
    private Double marginLevel;

    @Column(name = "profit")
    private Double profit;

    @Column(name = "profit_day")
    private Double profitDay;

    @Column(name = "created_date")
    private Timestamp createdDate;
}

