package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SujetRepository extends JpaRepository<Sujet, Long> {
    List<Sujet> findByProfesseur(Professeur professeur);
    List<Sujet> findByPublierTrue();
    List<Sujet> findByProfesseurLaboId(Long laboId);
    List<Sujet> findByFormationDoctoraleCedId(Long cedId);
}
