package com.hiresmart.repository;
import com.hiresmart.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ApplicationRepository extends JpaRepository<JobApplication,Long> {
 boolean existsByJob_IdAndCandidate_Id(Long job,Long candidate);
 List<JobApplication> findByCandidate_IdOrderByAppliedAtDesc(Long id);
 List<JobApplication> findByJob_Recruiter_IdOrderByAppliedAtDesc(Long id);
 boolean existsByCandidate_IdAndJob_Recruiter_Id(Long candidateId,Long recruiterId);
}
