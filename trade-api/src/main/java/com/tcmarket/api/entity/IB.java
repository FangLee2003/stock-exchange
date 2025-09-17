package com.tcmarket.api.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "ib",schema = "tcmarket")
public class IB {
    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "id_parent")
    private UUID idParent;

    @Column(name = "level")
    private Integer level;

    @Column(name = "price")
    private Integer price;
}
