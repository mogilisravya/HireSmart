package com.hiresmart.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="applications",uniqueConstraints=@UniqueConstraint(columnNames={"job_id","candidate_id"}))
public class JobApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="job_id") public Job job;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="candidate_id") public User candidate;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public ApplicationStatus status=ApplicationStatus.APPLIED;
 @Column(length=2000) public String coverLetter="";
 @Column(nullable=false) public Instant appliedAt=Instant.now();
 @Column(nullable=false) public Instant updatedAt=Instant.now();
 public Instant interviewAt;
 @Column(length=500) public String meetingLink;
 @Column(length=500) public String interviewNotes;
 @Version public long version;
}
