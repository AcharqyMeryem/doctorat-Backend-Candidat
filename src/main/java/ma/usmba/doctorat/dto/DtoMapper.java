package ma.usmba.doctorat.dto;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.model.Professeur;
import ma.usmba.doctorat.model.Sujet;
import ma.usmba.doctorat.repository.AuthUserRepository;
import org.springframework.stereotype.Component;

/** Conversions entité -> DTO PARTAGÉES par les 4 controllers. */
@Component
@RequiredArgsConstructor
public class DtoMapper {

    private final AuthUserRepository authUserRepository;

    public ProfesseurDto toDto(Professeur p) {
        if (p == null) return null;
        AuthUser u = p.getUserId() == null ? null : authUserRepository.findById(p.getUserId()).orElse(null);
        return new ProfesseurDto(p.getId(),
                u == null ? null : u.getLastName(),
                u == null ? null : u.getFirstName(),
                p.getGrade(), p.getLaboId());
    }

    public SujetDto toDto(Sujet s) {
        if (s == null) return null;
        return new SujetDto(s.getId(), toDto(s.getProfesseur()), toDto(s.getCoDirecteur()),
                s.getTitre(), s.getDescription(), s.getFormationDoctorale(), s.isPublier());
    }
}
