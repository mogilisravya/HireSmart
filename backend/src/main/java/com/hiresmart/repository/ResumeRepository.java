package com.hiresmart.repository;
import com.hiresmart.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ResumeRepository extends JpaRepository<Resume,Long> {
 Optional<Resume> findByCandidate_Id(Long id);
}
