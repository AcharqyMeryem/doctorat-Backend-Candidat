package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CedRepository extends JpaRepository<Ced, Long> {
    Optional<Ced> findByDirecteur(Professeur directeur);
}
