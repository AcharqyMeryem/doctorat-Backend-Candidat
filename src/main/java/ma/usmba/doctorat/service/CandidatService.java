package ma.usmba.doctorat.service;

import ma.usmba.doctorat.dto.*;
import ma.usmba.doctorat.model.*;
import ma.usmba.doctorat.repository.*;
import ma.usmba.doctorat.security.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * P2 Meryem : la logique métier de la partie Candidat.
 */
@Service
public class CandidatService {

    // Les 4 types de diplômes (colonne "type" de candidat_diplome)
    public static final String BAC = "BAC";
    public static final String DIPLOME = "DIPLOME";
    public static final String LICENCE = "LICENCE";
    public static final String MASTER = "MASTER";

    // Type d'annexe pour un relevé de notes (colonne "typeAnnexe" de candidat_annexe)
    public static final String RELEVE = "RELEVE";

    // Décision de la commission qui permet de s'inscrire (colonne "decision" de professeur_examiner)
    public static final String LISTE_PRINCIPALE = "Liste principale";

    /** Dossier où on enregistre les fichiers (application.properties : app.upload-dir). */
    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Autowired
    private CurrentUserService currentUserService;

    @Autowired
    private AuthUserRepository authUserRepository;

    @Autowired
    private AuthGroupRepository authGroupRepository;

    @Autowired
    private CandidatRepository candidatRepository;

    @Autowired
    private PaysRepository paysRepository;

    @Autowired
    private DiplomeRepository diplomeRepository;

    @Autowired
    private AnnexeRepository annexeRepository;

    @Autowired
    private SujetRepository sujetRepository;

    @Autowired
    private LaboratoireRepository laboratoireRepository;

    @Autowired
    private ProfesseurRepository professeurRepository;

    @Autowired
    private PostulerRepository postulerRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private BaseConfigRepository baseConfigRepository;

    @Autowired
    private EtablissementRepository etablissementRepository;

    @Autowired
    private ExaminerRepository examinerRepository;

    @Autowired
    private InscriptionRepository inscriptionRepository;

    @Autowired
    private CalendrierService calendrierService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DtoMapper dtoMapper;

    // =========================================================
    // 1. CRÉER UN COMPTE (email, mot de passe) -> rôle CANDIDAT
    // =========================================================

    public void register(CandidatRegisterDto dto) {
        if (dto.getEmail() == null || dto.getPassword() == null
                || dto.getNom() == null || dto.getPrenom() == null) {
            throw new RuntimeException("Nom, prénom, email et mot de passe sont obligatoires");
        }
        if (authUserRepository.findByUsername(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé");
        }

        AuthUser user = new AuthUser(dto.getEmail(), passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setLastName(dto.getNom());
        user.setFirstName(dto.getPrenom());
        user.getGroups().add(authGroupRepository.findByName("CANDIDAT"));

        authUserRepository.save(user);
    }

    // =========================================================
    // 2. INFORMATIONS PERSONNELLES + CV + PHOTO
    // =========================================================

    public CandidatDto getProfil() {
        AuthUser user = currentUserService.getAuthUser();

        CandidatDto dto = new CandidatDto();
        dto.setNom(user.getLastName());
        dto.setPrenom(user.getFirstName());
        dto.setEmail(user.getEmail());

        Candidat c = candidatRepository.findByUser(user).orElse(null);
        if (c != null) {
            dto.setCne(c.getCne());
            dto.setCin(c.getCin());
            dto.setNomCandidatAr(c.getNomCandidatAr());
            dto.setPrenomCandidatAr(c.getPrenomCandidatAr());
            dto.setAdresse(c.getAdresse());
            dto.setAdresseAr(c.getAdresseAr());
            dto.setSexe(c.getSexe());
            dto.setVilleDeNaissance(c.getVilleDeNaissance());
            dto.setVilleDeNaissanceAr(c.getVilleDeNaissanceAr());
            dto.setVille(c.getVille());
            dto.setDateDeNaissance(c.getDateDeNaissance());
            dto.setTypeDeHandiCape(c.getTypeDeHandiCape());
            dto.setTelCandidat(c.getTelCandidat());
            dto.setSituationFamiliale(c.getSituationFamiliale());
            dto.setPaysId(c.getPays() == null ? null : c.getPays().getId());
            dto.setFonctionaire(c.isFonctionaire());
            dto.setCvDepose(c.getPathCv() != null);
            dto.setPhotoDeposee(c.getPathPhoto() != null);
        }
        return dto;
    }

    public CandidatDto modifierProfil(CandidatDto dto) {
        if (dto.getCne() == null || dto.getCin() == null || dto.getAdresse() == null
                || dto.getVilleDeNaissance() == null || dto.getVille() == null
                || dto.getDateDeNaissance() == null || dto.getPaysId() == null) {
            throw new RuntimeException("CNE, CIN, adresse, villes, date de naissance et pays sont obligatoires");
        }

        AuthUser user = currentUserService.getAuthUser();
        Pays pays = paysRepository.findById(dto.getPaysId())
                .orElseThrow(() -> new RuntimeException("Pays introuvable"));

        // Première fois : on crée le candidat. Sinon : on le modifie.
        Candidat c = candidatRepository.findByUser(user).orElse(new Candidat());
        c.setUser(user);
        c.setPays(pays);
        c.setCne(dto.getCne());
        c.setCin(dto.getCin());
        c.setNomCandidatAr(dto.getNomCandidatAr());
        c.setPrenomCandidatAr(dto.getPrenomCandidatAr());
        c.setAdresse(dto.getAdresse());
        c.setAdresseAr(dto.getAdresseAr());
        c.setSexe(dto.getSexe());
        c.setVilleDeNaissance(dto.getVilleDeNaissance());
        c.setVilleDeNaissanceAr(dto.getVilleDeNaissanceAr());
        c.setVille(dto.getVille());
        c.setDateDeNaissance(dto.getDateDeNaissance());
        c.setTypeDeHandiCape(dto.getTypeDeHandiCape());
        c.setTelCandidat(dto.getTelCandidat());
        c.setSituationFamiliale(dto.getSituationFamiliale());
        c.setFonctionaire(dto.isFonctionaire());
        // pathCv et pathPhoto ne sont PAS touchés ici : ils changent seulement par upload
        if (c.getEtatDossier() == null) {
            c.setEtatDossier(0);
        }

        candidatRepository.save(c);
        return getProfil();
    }

    public List<Pays> listePays() {
        return paysRepository.findAll();
    }

    /** Upload du CV (PDF seulement). */
    public CandidatDto uploadCv(MultipartFile fichier) {
        Candidat c = getCandidatConnecte();
        String chemin = enregistrerFichier(fichier, "cv", c.getId(), List.of("pdf"));
        supprimerFichier(c.getPathCv()); // on remplace l'ancien CV
        c.setPathCv(chemin);
        candidatRepository.save(c);
        return getProfil();
    }

    /** Upload de la photo (jpg, jpeg ou png). */
    public CandidatDto uploadPhoto(MultipartFile fichier) {
        Candidat c = getCandidatConnecte();
        String chemin = enregistrerFichier(fichier, "photos", c.getId(), List.of("jpg", "jpeg", "png"));
        supprimerFichier(c.getPathPhoto()); // on remplace l'ancienne photo
        c.setPathPhoto(chemin);
        candidatRepository.save(c);
        return getProfil();
    }

    public FichierDto getCv() {
        return lireFichier(getCandidatConnecte().getPathCv());
    }

    public FichierDto getPhoto() {
        return lireFichier(getCandidatConnecte().getPathPhoto());
    }

    // =========================================================
    // 3. PARCOURS - INTERFACE 1 : LE BAC
    // =========================================================

    public BacDto getBac() {
        Candidat c = getCandidatConnecte();
        BacDto dto = new BacDto();
        dto.setAcademie(c.getAcademie());

        Diplome bac = trouverDiplome(c, BAC);
        if (bac != null) {
            dto.setSerie(bac.getSpecialite());
            dto.setAnneeBac(bac.getDateCommission() == null ? null : bac.getDateCommission().getYear());
            dto.setMention(bac.getMention());
            dto.setMoyenne(bac.getMoyenGenerale());
            dto.setLycee(bac.getEtablissement());
            dto.setVille(bac.getVille());
            dto.setProvince(bac.getProvince());
            dto.setPays(bac.getPays());
            dto.setReleveDepose(trouverReleve(bac) != null);
        }
        return dto;
    }

    public BacDto enregistrerBac(BacDto dto) {
        if (dto.getSerie() == null || dto.getAnneeBac() == null || dto.getMention() == null
                || dto.getLycee() == null || dto.getVille() == null
                || dto.getProvince() == null || dto.getPays() == null) {
            throw new RuntimeException("Toutes les informations du bac sont obligatoires");
        }

        Candidat c = getCandidatConnecte();

        // Un seul bac par candidat : on le crée la première fois, sinon on le modifie
        Diplome bac = trouverDiplome(c, BAC);
        if (bac == null) {
            bac = new Diplome();
            bac.setCandidat(c);
            bac.setType(BAC);
        }
        bac.setIntitule("Baccalauréat " + dto.getSerie());
        bac.setSpecialite(dto.getSerie());
        bac.setDateCommission(LocalDate.of(dto.getAnneeBac(), 1, 1)); // on garde seulement l'année
        bac.setMention(dto.getMention());
        bac.setMoyenGenerale(dto.getMoyenne());
        bac.setEtablissement(dto.getLycee());
        bac.setVille(dto.getVille());
        bac.setProvince(dto.getProvince());
        bac.setPays(dto.getPays());
        diplomeRepository.save(bac);

        // L'académie est une colonne de la table candidat
        c.setAcademie(dto.getAcademie());
        candidatRepository.save(c);

        return getBac();
    }

    // =========================================================
    // 4. PARCOURS - INTERFACE 2 : DIPLÔME, LICENCE, MASTER
    // =========================================================

    public ParcoursDto getParcours() {
        Candidat c = getCandidatConnecte();
        return new ParcoursDto(
                toDtoOuNull(trouverDiplome(c, DIPLOME)),
                toDtoOuNull(trouverDiplome(c, LICENCE)),
                toDtoOuNull(trouverDiplome(c, MASTER)));
    }

    /** niveau = DIPLOME, LICENCE ou MASTER */
    public DiplomeDto enregistrerNiveau(String niveau, DiplomeDto dto) {
        String type = niveau.toUpperCase();
        if (!type.equals(DIPLOME) && !type.equals(LICENCE) && !type.equals(MASTER)) {
            throw new RuntimeException("Niveau inconnu : " + niveau);
        }
        if (dto.getIntitule() == null || dto.getDateCommission() == null || dto.getMention() == null
                || dto.getEtablissement() == null || dto.getVille() == null
                || dto.getProvince() == null || dto.getPays() == null) {
            throw new RuntimeException("Toutes les informations du diplôme sont obligatoires");
        }

        Candidat c = getCandidatConnecte();

        Diplome d = trouverDiplome(c, type);
        if (d == null) {
            d = new Diplome();
            d.setCandidat(c);
            d.setType(type);
        }
        d.setIntitule(dto.getIntitule());
        d.setDateCommission(dto.getDateCommission());
        d.setMention(dto.getMention());
        d.setPays(dto.getPays());
        d.setEtablissement(dto.getEtablissement());
        d.setSpecialite(dto.getSpecialite());
        d.setVille(dto.getVille());
        d.setProvince(dto.getProvince());
        d.setMoyenGenerale(dto.getMoyenGenerale());

        return toDto(diplomeRepository.save(d));
    }

    // =========================================================
    // 5. RELEVÉ DE NOTES (PDF) pour BAC, DIPLOME, LICENCE, MASTER
    // =========================================================

    public void uploadReleve(String niveau, MultipartFile fichier) {
        Candidat c = getCandidatConnecte();
        String type = verifierNiveau(niveau);

        Diplome d = trouverDiplome(c, type);
        if (d == null) {
            throw new RuntimeException("Enregistrez d'abord les informations du " + type);
        }

        String chemin = enregistrerFichier(fichier, "releves", c.getId(), List.of("pdf"));

        // Un seul relevé par diplôme : on supprime l'ancien s'il existe
        Annexe ancien = trouverReleve(d);
        if (ancien != null) {
            supprimerFichier(ancien.getPathFile());
            annexeRepository.delete(ancien);
        }

        Annexe releve = new Annexe();
        releve.setTypeAnnexe(RELEVE);
        releve.setTitre("Relevé de notes " + type);
        releve.setPathFile(chemin);
        releve.setDiplome(d);
        annexeRepository.save(releve);
    }

    public FichierDto getReleve(String niveau) {
        Candidat c = getCandidatConnecte();
        Diplome d = trouverDiplome(c, verifierNiveau(niveau));
        Annexe releve = (d == null) ? null : trouverReleve(d);
        if (releve == null) {
            throw new RuntimeException("Aucun relevé de notes pour ce niveau");
        }
        return lireFichier(releve.getPathFile());
    }

    // =========================================================
    // 6. RECHERCHE DES SUJETS (filtres + pagination)
    // =========================================================

    public SujetPageDto rechercherSujets(String etablissementId, String titre, Long laboId, Long profId,
                                         String motCle, int page, int taille) {
        Page<Sujet> resultat = sujetRepository.rechercher(
                videVersNull(etablissementId), videVersNull(titre), laboId, profId, videVersNull(motCle),
                PageRequest.of(page, taille));

        List<SujetDto> sujets = new ArrayList<>();
        for (Sujet s : resultat.getContent()) {
            sujets.add(dtoMapper.toDto(s));
        }
        return new SujetPageDto(sujets, page, resultat.getTotalPages(), resultat.getTotalElements());
    }

    /** Liste déroulante "Université / Établissement" du filtre. */
    public List<Etablissement> listeEtablissements() {
        return etablissementRepository.findAll();
    }

    /** Liste déroulante "Laboratoire" : tous, ou seulement ceux de l'établissement choisi. */
    /** Liste déroulante "Laboratoire" : tous, ou seulement ceux de l'établissement choisi. */
    public List<LaboDto> listeLabos(String etablissementId) {
        List<LaboDto> liste = new ArrayList<>();
        for (Laboratoire l : laboratoireRepository.findAll()) {
            if (etablissementId == null || etablissementId.isBlank()
                    || (l.getEtablissement() != null
                    && etablissementId.equals(l.getEtablissement().getIdEtablissement()))) {
                liste.add(new LaboDto(l.getId(), l.getNomLaboratoire(), l.getInitial()));
            }
        }
        return liste;
    }

    /** Pour remplir la liste déroulante "Professeur" du filtre. */
    public List<ProfesseurDto> listeProfesseurs() {
        List<ProfesseurDto> liste = new ArrayList<>();
        for (Professeur p : professeurRepository.findAll()) {
            liste.add(dtoMapper.toDto(p));
        }
        return liste;
    }

    // =========================================================
    // 7. POSTULER (3 sujets maximum, pendant le délai)
    // =========================================================

    public List<PostulerDto> mesPostulations() {
        List<PostulerDto> liste = new ArrayList<>();
        for (Postuler p : postulerRepository.findByCandidat(getCandidatConnecte())) {
            liste.add(new PostulerDto(p.getId(), dtoMapper.toDto(p.getSujet())));
        }
        return liste;
    }

    public PostulerDto postuler(Long sujetId) {
        calendrierService.verifierOuvert(CalendrierService.POSTULER);

        Candidat c = getCandidatConnecte();
        if (trouverDiplome(c, BAC) == null) {
            throw new RuntimeException("Remplissez d'abord les informations du bac");
        }

        Sujet s = sujetRepository.findById(sujetId)
                .orElseThrow(() -> new RuntimeException("Sujet introuvable"));
        if (!s.isPublier()) {
            throw new RuntimeException("Ce sujet n'est pas publié");
        }
        if (postulerRepository.existsByCandidatAndSujet(c, s)) {
            throw new RuntimeException("Vous avez déjà choisi ce sujet");
        }

        int max = getMaxSujets();
        if (postulerRepository.findByCandidat(c).size() >= max) {
            throw new RuntimeException("Vous ne pouvez pas choisir plus de " + max + " sujets");
        }

        Postuler p = new Postuler();
        p.setCandidat(c);
        p.setSujet(s);
        p = postulerRepository.save(p);

        return new PostulerDto(p.getId(), dtoMapper.toDto(s));
    }

    public void annulerPostulation(Long id) {
        calendrierService.verifierOuvert(CalendrierService.POSTULER);

        Postuler p = postulerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Choix introuvable"));
        if (!p.getCandidat().getId().equals(getCandidatConnecte().getId())) {
            throw new RuntimeException("Ce choix ne vous appartient pas");
        }
        postulerRepository.delete(p);
    }

    // =========================================================
    // 8. NOTIFICATIONS (entretien, résultat)
    // =========================================================

    public List<NotificationDto> mesNotifications() {
        List<NotificationDto> liste = new ArrayList<>();
        for (Notification n : notificationRepository.findByCandidat(getCandidatConnecte())) {
            NotificationDto dto = new NotificationDto();
            dto.setId(n.getId());
            dto.setType(n.getType());
            if (n.getSujet() != null) {
                dto.setSujetTitre(n.getSujet().getTitre());
            }
            if (n.getCommission() != null) {
                dto.setDateCommission(n.getCommission().getDateCommission());
                dto.setLieu(n.getCommission().getLieu());
                dto.setHeure(n.getCommission().getHeure());
            }
            liste.add(dto);
        }
        return liste;
    }

    // =========================================================
    // 9. RÉSULTATS + INSCRIPTION DANS UN SEUL SUJET
    // =========================================================

    /** Les résultats PUBLIÉS du candidat. Après l'inscription, seul le sujet choisi reste. */
    public List<ResultatDto> mesResultats() {
        Candidat c = getCandidatConnecte();
        Inscription inscription = trouverInscription(c);

        List<ResultatDto> liste = new ArrayList<>();
        for (Examiner e : examinerRepository.findByCandidat(c)) {
            if (!e.isPublier()) {
                continue; // pas encore publié par le pôle
            }
            if (inscription != null && !inscription.getSujet().getId().equals(e.getSujet().getId())) {
                continue; // inscrit ailleurs : les autres sujets disparaissent
            }
            liste.add(new ResultatDto(e.getId(), dtoMapper.toDto(e.getSujet()), e.getDecision()));
        }
        return liste;
    }

    /** Le candidat choisit UN sujet où il est en liste principale. */
    public InscriptionDto sInscrire(Long sujetId) {
        Candidat c = getCandidatConnecte();

        if (trouverInscription(c) != null) {
            throw new RuntimeException("Vous êtes déjà inscrit dans un sujet");
        }

        Examiner admis = null;
        for (Examiner e : examinerRepository.findByCandidat(c)) {
            if (e.isPublier() && e.getSujet().getId().equals(sujetId)
                    && LISTE_PRINCIPALE.equals(e.getDecision())) {
                admis = e;
            }
        }
        if (admis == null) {
            throw new RuntimeException("Vous n'êtes pas admis en liste principale dans ce sujet");
        }

        Inscription i = new Inscription();
        i.setCandidat(c);
        i.setSujet(admis.getSujet());
        i.setDateDiposeDossier(LocalDate.now());
        i.setValider(false); // la scolarité validera
        return toDto(inscriptionRepository.save(i));
    }

    /** L'inscription du candidat, ou null s'il n'est pas encore inscrit. */
    public InscriptionDto monInscription() {
        Inscription i = trouverInscription(getCandidatConnecte());
        return i == null ? null : toDto(i);
    }

    // =========================================================
    // MÉTHODES PRIVÉES
    // =========================================================

    /** L'inscription du candidat, ou null. */
    private Inscription trouverInscription(Candidat c) {
        List<Inscription> inscriptions = inscriptionRepository.findByCandidat(c);
        return inscriptions.isEmpty() ? null : inscriptions.get(0);
    }

    private InscriptionDto toDto(Inscription i) {
        return new InscriptionDto(i.getId(), dtoMapper.toDto(i.getSujet()),
                i.getDateDiposeDossier(), i.isValider(), i.getRemarque());
    }

    /** Le candidat connecté (depuis la session). Erreur s'il n'a pas rempli ses infos. */
    private Candidat getCandidatConnecte() {
        return candidatRepository.findByUser(currentUserService.getAuthUser())
                .orElseThrow(() -> new RuntimeException("Complétez d'abord vos informations personnelles"));
    }

    /** Le diplôme d'un type donné (BAC, DIPLOME, LICENCE, MASTER), ou null s'il n'existe pas. */
    private Diplome trouverDiplome(Candidat c, String type) {
        for (Diplome d : diplomeRepository.findByCandidat(c)) {
            if (type.equals(d.getType())) {
                return d;
            }
        }
        return null;
    }

    /** Le relevé de notes d'un diplôme, ou null. */
    private Annexe trouverReleve(Diplome d) {
        for (Annexe a : annexeRepository.findByDiplome(d)) {
            if (RELEVE.equals(a.getTypeAnnexe())) {
                return a;
            }
        }
        return null;
    }

    private String verifierNiveau(String niveau) {
        String type = niveau.toUpperCase();
        if (!type.equals(BAC) && !type.equals(DIPLOME) && !type.equals(LICENCE) && !type.equals(MASTER)) {
            throw new RuntimeException("Niveau inconnu : " + niveau);
        }
        return type;
    }

    private DiplomeDto toDto(Diplome d) {
        DiplomeDto dto = new DiplomeDto();
        dto.setId(d.getId());
        dto.setIntitule(d.getIntitule());
        dto.setType(d.getType());
        dto.setDateCommission(d.getDateCommission());
        dto.setMention(d.getMention());
        dto.setPays(d.getPays());
        dto.setEtablissement(d.getEtablissement());
        dto.setSpecialite(d.getSpecialite());
        dto.setVille(d.getVille());
        dto.setProvince(d.getProvince());
        dto.setMoyenGenerale(d.getMoyenGenerale());
        dto.setReleveDepose(trouverReleve(d) != null);
        return dto;
    }

    private DiplomeDto toDtoOuNull(Diplome d) {
        return d == null ? null : toDto(d);
    }

    /** Un filtre vide ("") compte comme pas de filtre (null). */
    private String videVersNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    /** Le maximum de sujets vient de la table base_config. 3 par défaut. */
    private int getMaxSujets() {
        List<BaseConfig> configs = baseConfigRepository.findAll();
        if (configs.isEmpty()) {
            return 3;
        }
        return configs.get(0).getMaxSujetPostuler();
    }

    /**
     * Enregistre un fichier envoyé dans uploads/<dossier>/ et renvoie son chemin.
     * Le nom est fabriqué par nous (id du candidat + heure) : jamais le nom envoyé.
     */
    private String enregistrerFichier(MultipartFile fichier, String dossier,
                                      Long candidatId, List<String> extensionsAcceptees) {
        if (fichier == null || fichier.isEmpty()) {
            throw new RuntimeException("Aucun fichier envoyé");
        }

        String nomOriginal = fichier.getOriginalFilename();
        String extension = "";
        if (nomOriginal != null && nomOriginal.contains(".")) {
            extension = nomOriginal.substring(nomOriginal.lastIndexOf('.') + 1).toLowerCase();
        }
        if (!extensionsAcceptees.contains(extension)) {
            throw new RuntimeException("Formats acceptés : " + extensionsAcceptees);
        }

        try {
            Path repertoire = Paths.get(uploadDir, dossier);
            Files.createDirectories(repertoire);

            String nom = candidatId + "_" + System.currentTimeMillis() + "." + extension;
            Files.copy(fichier.getInputStream(), repertoire.resolve(nom), StandardCopyOption.REPLACE_EXISTING);

            return uploadDir + "/" + dossier + "/" + nom;
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'enregistrement du fichier");
        }
    }

    private FichierDto lireFichier(String chemin) {
        if (chemin == null) {
            throw new RuntimeException("Fichier introuvable");
        }
        try {
            byte[] contenu = Files.readAllBytes(Paths.get(chemin));
            return new FichierDto(contenu, typeDuFichier(chemin));
        } catch (IOException e) {
            throw new RuntimeException("Fichier introuvable sur le disque");
        }
    }

    private void supprimerFichier(String chemin) {
        if (chemin == null) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(chemin));
        } catch (IOException e) {
            // pas grave : l'ancien fichier reste sur le disque
        }
    }

    private String typeDuFichier(String chemin) {
        String c = chemin.toLowerCase();
        if (c.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (c.endsWith(".png")) {
            return "image/png";
        }
        return "image/jpeg";
    }
}