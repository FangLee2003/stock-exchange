package com.tcmarket.api.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "symbol_favourites",schema = "tcmarket")
public class SymbolFavourites implements Serializable {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "tran_id")
    private UUID transId;

    @Column(name = "symbol_id")
    private UUID symbolId;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "is_symbol_favourite")
    private Integer isSymbolFavourite;
}
