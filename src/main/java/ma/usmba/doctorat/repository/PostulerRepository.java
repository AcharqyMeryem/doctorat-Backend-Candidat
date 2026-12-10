package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PostulerRepository extends JpaRepository<Postuler, Long> {
    List<Postuler> findByCandidat(Candidat candidat);
    List<Postuler> findBySujet(Sujet sujet);
    List<Postuler> findBySujetProfesseur(Professeur professeur);
    boolean existsByCandidatAndSujet(Candidat candidat, Sujet sujet);
}
