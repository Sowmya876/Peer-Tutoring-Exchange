package com.example.peertutoring.repository;

import com.example.peertutoring.model.BookingStatus;
import com.example.peertutoring.model.SessionRequest;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SessionRequestRepository extends JpaRepository<SessionRequest, Long> {
    List<SessionRequest> findByLearnerIdOrderByCreatedAtDesc(Long learnerId);
    List<SessionRequest> findByTutorIdOrderByCreatedAtDesc(Long tutorId);
    boolean existsByTimeSlotIdAndStatusIn(Long timeSlotId, Collection<BookingStatus> statuses);
    boolean existsByTimeSlotId(Long timeSlotId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from SessionRequest b where b.id = :id")
    java.util.Optional<SessionRequest> findByIdForUpdate(@Param("id") Long id);
}
