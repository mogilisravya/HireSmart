package com.hiresmart.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=120) public String name;
 @Column(nullable=false,unique=true,length=180) public String email;
 @Column(nullable=false) public String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public Role role;
 @Column(nullable=false) public boolean verified;
 @Column(length=150) public String company="";
 @Column(length=150) public String location="";
 @Column(length=1000) public String bio="";
 @Column(length=500) public String education="";
 @Column(length=1500) public String skills="";
 public int experienceYears;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
