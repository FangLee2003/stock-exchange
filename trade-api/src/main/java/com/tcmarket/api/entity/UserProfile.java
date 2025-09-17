package com.tcmarket.api.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.tcmarket.api.enums.UserProfilEnum;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "user_profile", schema = "tcmarket")
//@JsonSerialize(include=JsonSerialize.Inclusion.NON_NULL)
//@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfile  {

    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    private UUID id;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Column(name = "country")
    private String country;

    @Column(name = "city")
    private String city;

    @Column(name = "district")
    private String district;

    @Column(name = "address")
    private String address;

    //1 : CCCD, 2 CMND,3 GTX,4 PASSPORT
    @Enumerated(EnumType.STRING)
    @Column(name = "type_identity")
    private UserProfilEnum typeIdentity;

    @Column(name = "identify_number")
    private String identifyNumber;

    @Column(name = "identify_name")
    private String identifyName;


    @Column(name = "issue_place")
    private String issuePlace;

    @Column(name = "issue_date")
    private String issueDate;

    @Column(name = "front_identity_image")
    private String frontIdentityImage;

    @Column(name = "behide_identity_image")
    private String behideIdentityImage;

    //0: pending, 1 approve, 2. Reject
    @Enumerated(EnumType.STRING)
    @Column(name = "verify_identity")
    private UserProfilEnum verifyIdentity;

    @Column(name = "created_date")
    private Timestamp createdDate;

    @Column(name = "updated_date")
    private Timestamp updatedDate;
}
