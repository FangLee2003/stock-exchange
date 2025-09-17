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
@Table(name = "bank_code",schema = "tcmarket")
public class BankCode {
    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "name")
    private String name;

    @Column(name = "code")
    private String code;

    @Column(name = "bin")
    private String bin;

    @Column(name = "short_name")
    private String short_name;

    @Column(name = "logo")
    private String logo;

    @Column(name = "transfer_supported")
    private Integer transferSupported;

    @Column(name = "lookup_supported")
    private Integer lookupSupported;

    @Column(name = "is_transfer")
    private Integer isTransfer;

    @Column(name = "swift_code")
    private String swiftCode;

    @Column(name = "support")
    private Integer support;
}
