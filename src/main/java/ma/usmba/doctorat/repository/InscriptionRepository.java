package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    List<Inscription> findByCandidat(Candidat candidat);
    List<Inscription> findBySujetProfesseur(Professeur professeur);
}
