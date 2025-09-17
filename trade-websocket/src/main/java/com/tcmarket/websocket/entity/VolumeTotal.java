package com.tcmarket.websocket.entity;


import com.tcmarket.websocket.enums.RequestMasterEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "volume_total", schema = "tcmarket")
public class VolumeTotal implements Serializable {
    @Id
    @Column(name = "symbol")
    private String symbol;

    @Column(name = "trans_id")
    private UUID transId;

    @Column(name = "volume")
    private Double volume;

    @Column(name = "margin")
    private Double margin;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Override
    public String toString() {
        return "VolumeTotal{" +
                "symbol='" + symbol + '\'' +
                ", transId=" + transId +
                ", volume=" + volume +
                ", margin=" + margin +
                ", updatedDate=" + updatedDate +
                '}';
    }
}
