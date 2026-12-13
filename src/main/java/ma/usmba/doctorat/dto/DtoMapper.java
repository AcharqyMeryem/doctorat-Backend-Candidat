package ma.usmba.doctorat.dto;

import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.model.Professeur;
import ma.usmba.doctorat.model.Sujet;
import ma.usmba.doctorat.repository.AuthUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    @Autowired
    private AuthUserRepository authUserRepository;

    public ProfesseurDto toDto(Professeur p) {
        if (p == null) return null;
        AuthUser u = authUserRepository.findById(p.getUserId()).orElse(null);
        return new ProfesseurDto(
                p.getId(),
                u == null ? null : u.getLastName(),
                u == null ? null : u.getFirstName(),
                p.getGrade());
    }

    public SujetDto toDto(Sujet s) {
        return new SujetDto(
                s.getId(),
                s.getTitre(),
                s.getDescription(),
                s.getFormationDoctorale() == null ? null : s.getFormationDoctorale().getTitre(),
                s.isPublier(),
                toDto(s.getProfesseur()),
                toDto(s.getCoDirecteur()));
    }
}