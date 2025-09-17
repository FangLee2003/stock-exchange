//package com.tcmarket.api.entity;
//
//import lombok.AllArgsConstructor;
//import lombok.Getter;
//import lombok.NoArgsConstructor;
//import lombok.Setter;
//import org.hibernate.annotations.GenericGenerator;
//
//import javax.persistence.*;
//import java.sql.Date;
//import java.util.Locale;
//import java.util.UUID;
//
//@Entity
//@NoArgsConstructor
//@AllArgsConstructor
//@Getter
//@Setter
//@Table(name = "Notification")
//public class Notification {
//    @Id
//    @Column(name = "id")
//    @GeneratedValue(generator = "uuid2")
//    @GenericGenerator(name = "uuid2", strategy = "uuid2")
//    private UUID id;
//
//    @Column(name = "code")
//    private String code;
//
//    @Column(name = "title")
//    private String title;
//
//    @Column(name = "messageVi")
//    private String messageVi;
//
//    @Column(name = "messageEn")
//    private String messageEn;
//
//    @Column(name = "created_date")
//    private Date createdDate;
//
//    @Column(name = "updated_date")
//    private Date updatedDate;
//
//}
