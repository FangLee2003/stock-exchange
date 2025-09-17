package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.tcmarket.api.enums.AccountLockEnum;
import com.tcmarket.api.enums.GroupEnum;
import com.tcmarket.api.enums.IbRequestEnum;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "user", schema = "tcmarket")
//@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
//@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @Id
    @Column(name = "user_id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @Column(name = "user_ib")
    private UUID userIb;

    @Column(name = "name")
    private String name;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "email")
    private String email;

    @JsonIgnore
    @Column(name = "password")
    private String password;

    @Column(name = "verify_otp")
    private Timestamp verifyOTP;

    //1 : Live, 2 Demo
    @Enumerated(EnumType.STRING)
    @Column(name = "request_ib")
    private IbRequestEnum requestIb;

    //0 :User, 1: Admin
    @Column(name = "is_admin")
    private Integer isAdmin;

    @Column(name = "link_avatar")
    private String linkAvatar;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private AccountLockEnum status;

    @JsonManagedReference
    @OneToMany(mappedBy = "user")
    private Set<UserProfile> userProfile;

    @JsonManagedReference
    @OneToMany(mappedBy = "user")
    private Set<BankAccount> bankAccounts;

    @JsonManagedReference
    @OneToMany(mappedBy = "user")
    private Set<AccountTransaction> accountTransactions;
}
