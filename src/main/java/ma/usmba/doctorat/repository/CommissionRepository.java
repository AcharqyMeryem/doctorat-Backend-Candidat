package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
    List<Commission> findByLaboId(Long laboId);
    List<Commission> findByProfesseursContaining(Professeur professeur);
}
