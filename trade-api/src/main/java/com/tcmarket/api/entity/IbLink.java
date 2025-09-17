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
@Table(name = "ib_link",schema = "tcmarket")
public class IbLink {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "user_gen_id")
    private UUID userGenId;


    @Column(name = "created_time")
    private Timestamp createdDate;

    @Column(name = "deleted_time")
    private Timestamp deletedDate;

    @Column(name = "expried_date")
    private Timestamp expriedDate;

}
