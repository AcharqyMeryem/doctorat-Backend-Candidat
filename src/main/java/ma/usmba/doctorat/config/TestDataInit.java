package ma.usmba.doctorat.config;

import ma.usmba.doctorat.model.*;
import ma.usmba.doctorat.repository.*;
import ma.usmba.doctorat.service.CalendrierService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

/**
 * DONNÉES DE TEST (partagées par toute l'équipe).
 * Créées une seule fois, si la table des professeurs est vide.
 * Pour tout recréer : vider la base (DROP DATABASE doctorat_db; CREATE DATABASE doctorat_db;) et relancer.
 *
 * Comptes (login : POST /api/login ou https://localhost:8443/login), mot de passe pour tous : test123
 *   prof1@test.ma     PROFESSEUR + DIRECTEUR_LABO (labo LIIAN)
 *   prof2@test.ma     PROFESSEUR (labo LIIAN)
 *   prof3@test.ma     PROFESSEUR (labo LIIAN)
 *   prof4@test.ma     PROFESSEUR + DIRECTEUR_LABO (labo LSIA, externe pour LIIAN)
 *   ced@test.ma       PROFESSEUR + DIRECTEUR_CED
 *   pole@test.ma      DIRECTEUR_POLE
 *   scolarite@test.ma SCOLARITE
 *   candidat1@test.ma CANDIDAT (moyenne 15.5)
 *   candidat2@test.ma CANDIDAT (moyenne 13.2)
 */
@Configuration
public class TestDataInit {

    private static final String PASSWORD = "test123";

    @Bean
    @Order(3)
    CommandLineRunner initTestData(AuthUserRepository userRepo, AuthGroupRepository groupRepo,
                                   ProfesseurRepository profRepo, LaboratoireRepository laboRepo,
                                   CedRepository cedRepo, EtablissementRepository etabRepo,
                                   FormationDoctoraleRepository formationRepo, SujetRepository sujetRepo,
                                   CandidatRepository candidatRepo, DiplomeRepository diplomeRepo,
                                   PaysRepository paysRepo, CalendrierRepository calendrierRepo,
                                   PasswordEncoder encoder) {
        return args -> {
            if (profRepo.count() > 0) {
                return; // déjà initialisé
            }

            // ---------- Établissement ----------
            Etablissement fst = new Etablissement();
            fst.setIdEtablissement("FST");
            fst.setNomEtablissement("Faculté des Sciences et Techniques de Fès");
            fst = etabRepo.save(fst);

            // ---------- Comptes ----------
            AuthUser uProf1 = user(userRepo, groupRepo, encoder, "prof1@test.ma", "Ahmed", "Alaoui", "PROFESSEUR", "DIRECTEUR_LABO");
            AuthUser uProf2 = user(userRepo, groupRepo, encoder, "prof2@test.ma", "Fatima", "Bennani", "PROFESSEUR");
            AuthUser uProf3 = user(userRepo, groupRepo, encoder, "prof3@test.ma", "Karim", "Idrissi", "PROFESSEUR");
            AuthUser uProf4 = user(userRepo, groupRepo, encoder, "prof4@test.ma", "Salma", "Tazi", "PROFESSEUR", "DIRECTEUR_LABO");
            AuthUser uCed = user(userRepo, groupRepo, encoder, "ced@test.ma", "Mohamed", "Fassi", "PROFESSEUR", "DIRECTEUR_CED");
            user(userRepo, groupRepo, encoder, "pole@test.ma", "Nadia", "Chraibi", "DIRECTEUR_POLE");
            user(userRepo, groupRepo, encoder, "scolarite@test.ma", "Said", "Amrani", "SCOLARITE");
            AuthUser uCand1 = user(userRepo, groupRepo, encoder, "candidat1@test.ma", "Sara", "Berrada", "CANDIDAT");
            AuthUser uCand2 = user(userRepo, groupRepo, encoder, "candidat2@test.ma", "Youssef", "Kettani", "CANDIDAT");

            // ---------- Professeurs (sans labo pour l'instant) ----------
            Professeur prof1 = prof(profRepo, uProf1, fst, "PES");
            Professeur prof2 = prof(profRepo, uProf2, fst, "PH");
            Professeur prof3 = prof(profRepo, uProf3, fst, "PA");
            Professeur prof4 = prof(profRepo, uProf4, fst, "PES");
            Professeur profCed = prof(profRepo, uCed, fst, "PES");

            // ---------- CED ----------
            Ced ced = new Ced();
            ced.setTitre("CED Sciences et Techniques");
            ced.setInitiale("CED-ST");
            ced.setDescription("Centre d'études doctorales de test");
            ced.setDirecteur(profCed);
            ced = cedRepo.save(ced);

            // ---------- Laboratoires ----------
            Laboratoire liian = labo(laboRepo, "Laboratoire d'Informatique et Applications", "LIIAN", ced, prof1, fst);
            Laboratoire lsia = labo(laboRepo, "Laboratoire des Systèmes Intelligents", "LSIA", ced, prof4, fst);

            prof1.setLaboId(liian.getId());
            prof2.setLaboId(liian.getId());
            prof3.setLaboId(liian.getId());
            prof4.setLaboId(lsia.getId());
            profCed.setLaboId(lsia.getId());
            profRepo.save(prof1);
            profRepo.save(prof2);
            profRepo.save(prof3);
            profRepo.save(prof4);
            profRepo.save(profCed);

            // ---------- Formation doctorale ----------
            FormationDoctorale formation = new FormationDoctorale();
            formation.setTitre("Informatique et Applications");
            formation.setInitiale("FD-IA");
            formation.setAxeDeRecherche("Intelligence artificielle, données, systèmes");
            formation.setCed(ced);
            formation.setEtablissement(fst);
            formation = formationRepo.save(formation);

            // ---------- Sujets ----------
            sujet(sujetRepo, "IA pour le diagnostic médical", "Apprentissage profond appliqué à l'imagerie médicale.", prof1, prof2, formation);
            sujet(sujetRepo, "Détection de fraudes bancaires", "Modèles de détection d'anomalies sur des transactions.", prof1, null, formation);
            sujet(sujetRepo, "Agriculture intelligente et IoT", "Capteurs connectés et prédiction de l'irrigation.", prof2, null, formation);
            sujet(sujetRepo, "Traitement automatique de la darija", "Modèles de langue pour l'arabe dialectal marocain.", prof4, null, formation);

            // ---------- Candidats ----------
            Pays maroc = new Pays();
            maroc.setNom("Maroc");
            maroc = paysRepo.save(maroc);

            Candidat c1 = candidat(candidatRepo, uCand1, maroc, "R130000001", "CD100001", "F", "Fès");
            Candidat c2 = candidat(candidatRepo, uCand2, maroc, "R130000002", "CD100002", "M", "Meknès");

            diplome(diplomeRepo, c1, "Baccalauréat Sciences Maths", "BAC", 16.8);
            diplome(diplomeRepo, c1, "Master Sciences des Données", "MASTER", 15.5);
            diplome(diplomeRepo, c2, "Baccalauréat Sciences Physiques", "BAC", 14.1);
            diplome(diplomeRepo, c2, "Master Systèmes Intelligents", "MASTER", 13.2);

            // ---------- Calendrier (périodes ouvertes pour pouvoir tester) ----------
            LocalDate today = LocalDate.now();
            calendrier(calendrierRepo, 1, CalendrierService.PROPOSER_SUJET, today.minusDays(10), today.plusDays(30), "prof");
            calendrier(calendrierRepo, 2, CalendrierService.POSTULER, today.minusDays(5), today.plusDays(60), "cand");
        };
    }

    private AuthUser user(AuthUserRepository userRepo, AuthGroupRepository groupRepo, PasswordEncoder encoder,
                          String email, String prenom, String nom, String... groupes) {
        AuthUser u = userRepo.findByUsername(email).orElseGet(() -> new AuthUser(email, encoder.encode(PASSWORD)));
        u.setEmail(email);
        u.setFirstName(prenom);
        u.setLastName(nom);
        u.setActive(true);
        for (String g : groupes) {
            AuthGroup group = groupRepo.findByName(g);
            if (group != null && !u.getGroups().contains(group)) {
                u.getGroups().add(group);
            }
        }
        return userRepo.save(u);
    }

    private Professeur prof(ProfesseurRepository repo, AuthUser u, Etablissement etab, String grade) {
        Professeur p = new Professeur();
        p.setUserId(u.getId());
        p.setEtablissement(etab);
        p.setGrade(grade);
        p.setNombreProposer(5);
        return repo.save(p);
    }

    private Laboratoire labo(LaboratoireRepository repo, String nom, String initial, Ced ced,
                             Professeur directeur, Etablissement etab) {
        Laboratoire l = new Laboratoire();
        l.setNomLaboratoire(nom);
        l.setInitial(initial);
        l.setCed(ced);
        l.setDirecteur(directeur);
        l.setEtablissement(etab);
        return repo.save(l);
    }

    private void sujet(SujetRepository repo, String titre, String description, Professeur prof,
                       Professeur coDirecteur, FormationDoctorale formation) {
        Sujet s = new Sujet();
        s.setTitre(titre);
        s.setDescription(description);
        s.setProfesseur(prof);
        s.setCoDirecteur(coDirecteur);
        s.setFormationDoctorale(formation);
        s.setPublier(true);
        repo.save(s);
    }

    private Candidat candidat(CandidatRepository repo, AuthUser u, Pays pays, String cne, String cin,
                              String sexe, String ville) {
        Candidat c = new Candidat();
        c.setUser(u);
        c.setPays(pays);
        c.setCne(cne);
        c.setCin(cin);
        c.setSexe(sexe);
        c.setVille(ville);
        c.setDateDeNaissance(LocalDate.of(1999, 5, 12));
        c.setTelCandidat("0600000000");
        c.setEtatDossier(0);
        return repo.save(c);
    }

    private void diplome(DiplomeRepository repo, Candidat c, String intitule, String type, double moyenne) {
        Diplome d = new Diplome();
        d.setCandidat(c);
        d.setIntitule(intitule);
        d.setType(type);
        d.setMoyenGenerale(moyenne);
        d.setPays("Maroc");
        d.setEtablissement("USMBA");
        d.setMention(moyenne >= 16 ? "Très bien" : moyenne >= 14 ? "Bien" : "Assez bien");
        repo.save(d);
    }

    private void calendrier(CalendrierRepository repo, int id, String action, LocalDate debut,
                            LocalDate fin, String pour) {
        Calendrier c = new Calendrier();
        c.setId(id);
        c.setAction(action);
        c.setDateDebut(debut);
        c.setDateFin(fin);
        c.setPour(pour);
        repo.save(c);
    }
}
