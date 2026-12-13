package ma.usmba.doctorat.repository;

import ma.usmba.doctorat.model.Professeur;
import ma.usmba.doctorat.model.Sujet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SujetRepository extends JpaRepository<Sujet, Long> {

    List<Sujet> findByProfesseur(Professeur professeur);

    List<Sujet> findByPublierTrue();

    List<Sujet> findByProfesseurLaboId(Long laboId);

    List<Sujet> findByFormationDoctoraleCedId(Long cedId);

    /** Recherche des sujets publiés avec filtres (null = pas de filtre) + pagination. */
    @Query("SELECT s FROM Sujet s WHERE s.publier = true "
            + "AND (:etablissementId IS NULL OR s.professeur.etablissement.idEtablissement = :etablissementId) "
            + "AND (:titre IS NULL OR LOWER(s.titre) LIKE LOWER(CONCAT('%', :titre, '%'))) "
            + "AND (:laboId IS NULL OR s.professeur.laboId = :laboId) "
            + "AND (:profId IS NULL OR s.professeur.id = :profId) "
            + "AND (:motCle IS NULL OR LOWER(s.titre) LIKE LOWER(CONCAT('%', :motCle, '%')) "
            + "     OR LOWER(s.description) LIKE LOWER(CONCAT('%', :motCle, '%')))")
    Page<Sujet> rechercher(@Param("etablissementId") String etablissementId,
                           @Param("titre") String titre,
                           @Param("laboId") Long laboId,
                           @Param("profId") Long profId,
                           @Param("motCle") String motCle,
                           Pageable pageable);
}