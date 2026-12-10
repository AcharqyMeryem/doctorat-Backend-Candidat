package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.AuthGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthGroupRepository extends JpaRepository<AuthGroup, Integer> {
    AuthGroup findByName(String name);
}