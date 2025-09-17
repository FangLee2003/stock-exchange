package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Set;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "symbol",schema = "tcmarket")
//@JsonSerialize(include=JsonSerialize.Inclusion.NON_NULL)
//@JsonIgnoreProperties(ignoreUnknown = true)
public class Symbol implements Serializable {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "symbol_code")
    private String symbol;

    @Column(name = "exchange")
    private String exchange;

    @Column(name = "logo_id")
    private String logoId;

    @Column(name = "base_currency_logo_id")
    private String baseCurrencyLogoId;

    @Column(name = "currency_logo_id")
    private String currencyLogoId;

    @Column(name = "description")
    private String description;

    @Column(name = "type")
    private String type;

    @Column(name = "sub_type")
    private String subType;

    @Column(name = "contract_size")
    private Integer contractSize;

    @Column(name = "ask")
    private Integer ask;

    @Column(name = "bid")
    private Integer bid;

    @Column(name = "spread")
    private Integer spread;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @JsonManagedReference
    @OneToMany(mappedBy = "symbol")
    private Set<GroupMapSymbol> groupMapSymbolSet;
}
