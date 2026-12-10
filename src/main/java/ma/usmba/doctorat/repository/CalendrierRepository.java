package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CalendrierRepository extends JpaRepository<Calendrier, Integer> {
    Optional<Calendrier> findByAction(String action);
}
