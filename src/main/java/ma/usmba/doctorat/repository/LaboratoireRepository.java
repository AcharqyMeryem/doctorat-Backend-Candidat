package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LaboratoireRepository extends JpaRepository<Laboratoire, Long> {
    Optional<Laboratoire> findByDirecteur(Professeur directeur);
    List<Laboratoire> findByCedId(Long cedId);
}
