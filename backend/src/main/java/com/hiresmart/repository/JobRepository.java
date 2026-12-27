package com.hiresmart.repository;
import com.hiresmart.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface JobRepository extends JpaRepository<Job,Long> {
 List<Job> findByActiveTrueAndRecruiter_VerifiedTrueOrderByCreatedAtDesc();
 List<Job> findByRecruiter_IdOrderByCreatedAtDesc(Long id);
 List<Job> findAllByOrderByCreatedAtDesc();
}
