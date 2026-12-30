package ssau.kuznetsov.autotests.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ssau.kuznetsov.autotests.model.IssuingDivision;

@Repository
public interface IssuingDivisionRepository extends JpaRepository<IssuingDivision, Long> {
}
