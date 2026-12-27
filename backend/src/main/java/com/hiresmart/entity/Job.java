package com.hiresmart.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="jobs")
public class Job {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="recruiter_id",nullable=false) public User recruiter;
 @Column(nullable=false,length=150) public String title;
 @Column(nullable=false,length=150) public String location;
 @Column(nullable=false,length=60) public String type;
 @Column(nullable=false,length=100) public String salary;
 @Column(nullable=false,length=60) public String level;
 @Column(nullable=false,length=1500) public String skills;
 @Column(nullable=false,length=6000) public String description;
 @Column(nullable=false) public boolean active=true;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
