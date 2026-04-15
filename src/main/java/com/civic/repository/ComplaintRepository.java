package com.civic.repository;

import com.civic.model.Complaint;
import com.civic.model.ComplaintCategory;
import com.civic.model.ComplaintStatus;
import com.civic.model.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByCitizen(User citizen);

    List<Complaint> findByCitizen(User citizen, Sort sort);

    List<Complaint> findByStatus(ComplaintStatus status);

    List<Complaint> findByStatus(ComplaintStatus status, Sort sort);

    List<Complaint> findByCategory(ComplaintCategory category);

    List<Complaint> findByCategory(ComplaintCategory category, Sort sort);

    List<Complaint> findByStatusAndCategory(ComplaintStatus status, ComplaintCategory category);

    List<Complaint> findByCitizenAndStatus(User citizen, ComplaintStatus status);

    long countByStatus(ComplaintStatus status);

    long countByCategory(ComplaintCategory category);

    long countByCitizen(User citizen);
}
