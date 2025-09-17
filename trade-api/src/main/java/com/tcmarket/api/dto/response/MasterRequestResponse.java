package com.tcmarket.api.dto.response;
import lombok.Getter;
import lombok.Setter;

import java.sql.Time;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class MasterRequestResponse{
    private UUID id;
    private String user;
    private String transactionAccount;
    private String requestMaster;
    private String createdDate;
    private String updatedDate;

    private String name;
    private String email;
    private String linkAvatar;

    List<Map<String, Double>> profitDate;
    private Double profitMonthly;
}
