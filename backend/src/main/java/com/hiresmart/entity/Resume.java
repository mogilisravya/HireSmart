package com.hiresmart.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="resumes")
public class Resume {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @OneToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="candidate_id",unique=true,nullable=false) public User candidate;
 @Column(nullable=false,length=180) public String filename;
 @Lob @Column(nullable=false) public String extractedText;
 @Lob @Column(nullable=false,columnDefinition="LONGBLOB") public byte[] pdf;
 @Column(nullable=false) public Instant updatedAt=Instant.now();
}
