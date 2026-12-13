package ma.usmba.doctorat.controller;

import ma.usmba.doctorat.dto.*;
import ma.usmba.doctorat.model.Laboratoire;
import ma.usmba.doctorat.model.Pays;
import ma.usmba.doctorat.service.CandidatService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import ma.usmba.doctorat.dto.SujetDto;
import ma.usmba.doctorat.dto.UserInfoDto;
import ma.usmba.doctorat.model.AuthGroup;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.security.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import ma.usmba.doctorat.model.Etablissement;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Le controller unique de l'application.
 * Chacune écrit seulement dans sa section.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private CurrentUserService currentUserService;

    // ========== COMMUN : utilisateur connecté ==========

    @GetMapping("/get-user-info/")
    public UserInfoDto userInfo() {
        AuthUser u = currentUserService.getAuthUser();
        List<String> groups = u.getGroups()
                .stream()
                .map(AuthGroup::getName)
                .collect(Collectors.toList());
        return new UserInfoDto(u.getLastName(), u.getFirstName(), u.getEmail(), groups);
    }

    // ========== P1 Boutayna : PROFESSEUR ==========

    // ========== P2 Meryem : CANDIDAT ==========
    @Autowired
    private CandidatService candidatService;

    // --- Créer un compte (public : pas besoin d'être connecté) ---
    @PostMapping("/public/register")
    public void register(@RequestBody CandidatRegisterDto dto) {
        candidatService.register(dto);
    }

    @GetMapping("/public/pays")
    public List<Pays> listePays() {
        return candidatService.listePays();
    }

    // --- Informations personnelles ---
    @GetMapping("/candidat/profil")
    public CandidatDto getProfil() {
        return candidatService.getProfil();
    }

    @PutMapping("/candidat/profil")
    public CandidatDto modifierProfil(@RequestBody CandidatDto dto) {
        return candidatService.modifierProfil(dto);
    }

    // --- CV (PDF) ---
    @PostMapping("/candidat/cv")
    public CandidatDto uploadCv(@RequestParam("fichier") MultipartFile fichier) {
        return candidatService.uploadCv(fichier);
    }

    @GetMapping("/candidat/cv")
    public ResponseEntity<byte[]> getCv() {
        FichierDto f = candidatService.getCv();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(f.getType())).body(f.getContenu());
    }

    // --- Photo (jpg, png) ---
    @PostMapping("/candidat/photo")
    public CandidatDto uploadPhoto(@RequestParam("fichier") MultipartFile fichier) {
        return candidatService.uploadPhoto(fichier);
    }

    @GetMapping("/candidat/photo")
    public ResponseEntity<byte[]> getPhoto() {
        FichierDto f = candidatService.getPhoto();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(f.getType())).body(f.getContenu());
    }

    // --- Parcours : interface 1 (Bac) ---
    @GetMapping("/candidat/bac")
    public BacDto getBac() {
        return candidatService.getBac();
    }

    @PutMapping("/candidat/bac")
    public BacDto enregistrerBac(@RequestBody BacDto dto) {
        return candidatService.enregistrerBac(dto);
    }

    // --- Parcours : interface 2 (diplome / licence / master) ---
    @GetMapping("/candidat/parcours")
    public ParcoursDto getParcours() {
        return candidatService.getParcours();
    }

    @PutMapping("/candidat/parcours/{niveau}")
    public DiplomeDto enregistrerNiveau(@PathVariable String niveau, @RequestBody DiplomeDto dto) {
        return candidatService.enregistrerNiveau(niveau, dto);
    }

    // --- Relevé de notes (PDF) : niveau = bac, diplome, licence ou master ---
    @PostMapping("/candidat/releve/{niveau}")
    public void uploadReleve(@PathVariable String niveau, @RequestParam("fichier") MultipartFile fichier) {
        candidatService.uploadReleve(niveau, fichier);
    }

    @GetMapping("/candidat/releve/{niveau}")
    public ResponseEntity<byte[]> getReleve(@PathVariable String niveau) {
        FichierDto f = candidatService.getReleve(niveau);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(f.getType())).body(f.getContenu());
    }

    // --- Recherche des sujets (filtres + pagination) ---
    @GetMapping("/candidat/sujets")
    public SujetPageDto rechercherSujets(@RequestParam(required = false) String etablissementId,
                                         @RequestParam(required = false) String titre,
                                         @RequestParam(required = false) Long laboId,
                                         @RequestParam(required = false) Long profId,
                                         @RequestParam(required = false) String motCle,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int taille) {
        return candidatService.rechercherSujets(etablissementId, titre, laboId, profId, motCle, page, taille);
    }

    @GetMapping("/candidat/etablissements")
    public List<Etablissement> listeEtablissements() {
        return candidatService.listeEtablissements();
    }

    @GetMapping("/candidat/labos")
    public List<LaboDto> listeLabos(@RequestParam(required = false) String etablissementId) {
        return candidatService.listeLabos(etablissementId);
    }
    @GetMapping("/candidat/professeurs")
    public List<ProfesseurDto> listeProfesseurs() {
        return candidatService.listeProfesseurs();
    }

    // --- Postuler (3 sujets max) ---
    @GetMapping("/candidat/postulations")
    public List<PostulerDto> mesPostulations() {
        return candidatService.mesPostulations();
    }

    @PostMapping("/candidat/postuler/{sujetId}")
    public PostulerDto postuler(@PathVariable Long sujetId) {
        return candidatService.postuler(sujetId);
    }

    @DeleteMapping("/candidat/postulations/{id}")
    public void annulerPostulation(@PathVariable Long id) {
        candidatService.annulerPostulation(id);
    }

    // --- Notifications (entretiens, résultats) ---
    @GetMapping("/candidat/notifications")
    public List<NotificationDto> mesNotifications() {
        return candidatService.mesNotifications();
    }
    @GetMapping("/candidat/resultats")
    public List<ResultatDto> mesResultats() {
        return candidatService.mesResultats();
    }

    @PostMapping("/candidat/inscription/{sujetId}")
    public InscriptionDto sInscrire(@PathVariable Long sujetId) {
        return candidatService.sInscrire(sujetId);
    }

    @GetMapping("/candidat/inscription")
    public InscriptionDto monInscription() {
        return candidatService.monInscription();
    }

    // ========== P3 Nour el Houda : DIRECTEUR DE LABO ==========

    // ========== P4 Hiba : POLE / CED / SCOLARITE ==========
}