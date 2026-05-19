package com.internship.tool.repository;

import java.util.List;
import java.util.Optional;

import com.internship.tool.entity.Incident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Optional<Incident> findByIdAndDeletedFalse(Long id);

    boolean existsByIncidentNumber(String incidentNumber);

    long countByDeletedFalse();

    long countByDeletedFalseAndStatusIgnoreCase(String status);

    List<Incident> findAllByDeletedFalseOrderByCreatedAtDesc();

    List<Incident> findTop5ByDeletedFalseOrderByCreatedAtDesc();

    @Query("""
        select i from Incident i
        where i.deleted = false
          and (:status is null or :status = '' or lower(i.status) = lower(:status))
          and (
                :q is null or :q = ''
                or lower(i.incidentNumber) like lower(concat('%', :q, '%'))
                or lower(i.title) like lower(concat('%', :q, '%'))
                or lower(coalesce(i.description, '')) like lower(concat('%', :q, '%'))
                or lower(coalesce(i.category, '')) like lower(concat('%', :q, '%'))
                or lower(coalesce(i.location, '')) like lower(concat('%', :q, '%'))
                or lower(coalesce(i.reporterName, '')) like lower(concat('%', :q, '%'))
                or lower(coalesce(i.assignedTo, '')) like lower(concat('%', :q, '%'))
          )
        order by i.createdAt desc
    """)
    Page<Incident> search(@Param("q") String q, @Param("status") String status, Pageable pageable);
}
