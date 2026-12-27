package com.hiresmart.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="notifications")
public class Notification {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="user_id") public User user;
 @Column(nullable=false,length=500) public String message;
 @Column(nullable=false) public boolean seen;
 @Column(nullable=false) public Instant createdAt=Instant.now();
}
