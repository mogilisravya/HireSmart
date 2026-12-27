package com.hiresmart.repository;
import com.hiresmart.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification,Long> {
 List<Notification> findTop50ByUser_IdOrderByCreatedAtDesc(Long id);
}
