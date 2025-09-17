package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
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
@Table(name = "group_map_symbol",schema = "tcmarket")
//@JsonSerialize(include=JsonSerialize.Inclusion.NON_NULL)
//@JsonIgnoreProperties(ignoreUnknown = true)
public class GroupMapSymbol {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "symbol_id")
    private Symbol symbol;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "group_symbol_id")
    private GroupSymbol groupSymbol;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "deleted_date")
    private Timestamp deletedDate;
}
