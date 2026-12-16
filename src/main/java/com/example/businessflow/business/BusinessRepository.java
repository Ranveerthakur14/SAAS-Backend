package com.example.businessflow.business;





import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BusinessRepository extends JpaRepository<Business, Long> {

    Optional<Business> findByOwnerId(Long ownerId);
    long countByType(String type);
    long countByStatus(BusinessStatus status);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime from, LocalDateTime to);

    List<Business> findTop5ByOrderByIdDesc();

    @Query("select b.type, count(b) from Business b group by b.type")
    List<Object[]> countGroupedByType();

    @Query(value = """
            select b from Business b, User u
            where u.id = b.ownerId
              and (:status is null or b.status = :status)
              and (:type is null or b.type = :type)
              and (lower(b.name) like lower(concat('%', :search, '%'))
                   or lower(u.name) like lower(concat('%', :search, '%'))
                   or lower(u.email) like lower(concat('%', :search, '%')))
            order by b.id desc
            """,
            countQuery = """
            select count(b) from Business b, User u
            where u.id = b.ownerId
              and (:status is null or b.status = :status)
              and (:type is null or b.type = :type)
              and (lower(b.name) like lower(concat('%', :search, '%'))
                   or lower(u.name) like lower(concat('%', :search, '%'))
                   or lower(u.email) like lower(concat('%', :search, '%')))
            """)
    Page<Business> search(@Param("status") BusinessStatus status,
                          @Param("type") String type,
                          @Param("search") String search,
                          Pageable pageable);
}