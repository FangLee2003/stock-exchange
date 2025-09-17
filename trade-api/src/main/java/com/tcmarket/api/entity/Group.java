package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.tcmarket.api.enums.BankAccountEnum;
import com.tcmarket.api.enums.GroupEnum;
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
@Table(name = "group",schema = "tcmarket")
@JsonSerialize(include=JsonSerialize.Inclusion.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Group implements Serializable{
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "group_name")
    private String groupName;

    @Column(name = "initial_deposit")
    private String initialDeposit;

    @Column(name = "description")
    private String description;

    //1 : Live, 2 Demo
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private GroupEnum type;

    @Column(name = "icon")
    private String icon;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Column(name = "deleted_date")
    private Timestamp deletedDate;

    @JsonIgnore
//    @JsonManagedReference
    @OneToMany(mappedBy = "group")
    private Set<AccountTransaction> accountTransactions;
}
