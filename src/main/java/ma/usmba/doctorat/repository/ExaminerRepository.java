package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExaminerRepository extends JpaRepository<Examiner, Long> {
    List<Examiner> findByCommission(Commission commission);
    List<Examiner> findBySujet(Sujet sujet);
    List<Examiner> findByCandidat(Candidat candidat);
    List<Examiner> findBySujetProfesseur(Professeur professeur);
}
