package ma.usmba.doctorat.config;

import ma.usmba.doctorat.model.AuthGroup;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.repository.AuthGroupRepository;
import ma.usmba.doctorat.repository.AuthUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataInit {

    @Bean
    @Order(1)
    CommandLineRunner initUsers(AuthUserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByUsername("master").isEmpty()) {
                AuthUser u = new AuthUser("master", encoder.encode("master"));
                u.setEmail("master@test.ma");
                u.setFirstName("Master");
                u.setLastName("Test");
                repo.save(u);
            }
        };
    }
    @Bean
    @Order(2)
    CommandLineRunner initData(AuthGroupRepository groupRepo,
                               AuthUserRepository userRepo,
                               PasswordEncoder encoder) {
        return args -> {
            for (String name : List.of("CANDIDAT", "PROFESSEUR", "DIRECTEUR_LABO",
                    "DIRECTEUR_CED", "DIRECTEUR_POLE", "SCOLARITE")) {
                if (groupRepo.findByName(name) == null) {
                    AuthGroup g = new AuthGroup();
                    g.setName(name);
                    groupRepo.save(g);
                }
            }
            AuthUser master = userRepo.findByUsername("master").orElse(null);
            if (master != null && master.getGroups().isEmpty()) {
                master.getGroups().add(groupRepo.findByName("CANDIDAT"));
                userRepo.save(master);
            }
        };
    }
}