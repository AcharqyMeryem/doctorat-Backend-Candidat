package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.BaseConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BaseConfigRepository extends JpaRepository<BaseConfig, String> {
}