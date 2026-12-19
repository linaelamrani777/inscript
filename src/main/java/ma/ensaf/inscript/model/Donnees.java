package ma.ensaf.inscript.model;

import ma.ensaf.inscript.dao.ModuleDao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Donnees {

    private final ModuleDao moduleDao;
    private final Map<String, Etudiant> etudiants = new ConcurrentHashMap<>();
    private final Map<String, List<String>> inscriptions = new ConcurrentHashMap<>();

    private long delaiVerificationMs = 100;

    public Donnees(ModuleDao moduleDao) {
        this.moduleDao = moduleDao;

        ajouterEtudiant(new Etudiant("D130000101", "Alaoui", "Salma", "GI", "salma2026"));
        ajouterEtudiant(new Etudiant("D130000102", "Bennani", "Ahmed", "GM", "ahmed2026"));
        ajouterEtudiant(new Etudiant("D130000103", "El Idrissi", "Youssef", "GI", "youssef2026"));
        ajouterEtudiant(new Etudiant("D130000104", "Tazi", "Hajar", "GI", "hajar2026"));
    }

    public List<Module> modules() {
        return moduleDao.listerTous();
    }

    public List<Module> modulesDe(String filiere) {
        return moduleDao.listerParFiliere(filiere);
    }

    public List<Module> rechercherModules(String motCle) {
        return moduleDao.rechercher(motCle);
    }

    public Module module(String code) {
        return (code == null || code.isBlank()) ? null : moduleDao.trouverParCode(code.trim());
    }

    public void ajouterModule(Module module) {
        moduleDao.creer(module);
    }

    public boolean supprimerModule(String code) {
        if (code == null || code.isBlank()) {
            return false;
        }
        String clean = code.trim();
        inscriptions.values().forEach(codes -> codes.remove(clean));
        return moduleDao.supprimer(clean);
    }

    public boolean filiereExiste(String filiere) {
        return "GI".equals(filiere) || "GM".equals(filiere);
    }

    public List<Etudiant> etudiants() {
        List<Etudiant> liste = new ArrayList<>(etudiants.values());
        liste.sort(Comparator.comparing(Etudiant::getCne));
        return liste;
    }

    public List<Etudiant> etudiantsDe(String filiere) {
        return etudiants().stream().filter(e -> e.getFiliere().equals(filiere)).toList();
    }

    public Etudiant etudiant(String cne) {
        return cne == null ? null : etudiants.get(cne);
    }

    public void ajouterEtudiant(Etudiant etudiant) {
        etudiants.put(etudiant.getCne(), etudiant);
    }

    public Etudiant connecter(String cne, String motDePasse) {
        Etudiant e = etudiant(cne);
        return (e != null && e.getMotDePasse().equals(motDePasse)) ? e : null;
    }

    public boolean estAdmin(String identifiant, String motDePasse) {
        return "admin".equals(identifiant) && "admin2026".equals(motDePasse);
    }

    public List<Module> inscriptionsDe(String cne) {
        return inscriptions.getOrDefault(cne, List.of()).stream()
                .map(this::module)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<Etudiant> inscritsA(String code) {
        List<Etudiant> liste = new ArrayList<>();
        inscriptions.forEach((cne, codes) -> {
            if (codes.contains(code)) {
                liste.add(etudiant(cne));
            }
        });
        liste.sort(Comparator.comparing(Etudiant::getNom));
        return liste;
    }

    public int nombreInscriptions() {
        return inscriptions.values().stream().mapToInt(List::size).sum();
    }

    public synchronized void inscrire(String cne, String code) throws InscriptionRefusee {
        Etudiant etudiant = etudiant(cne);
        Module module = module(code);
        if (etudiant == null || module == null) {
            throw new InscriptionRefusee("Étudiant ou module inconnu");
        }
        if (!module.getFiliere().equals(etudiant.getFiliere())) {
            throw new InscriptionRefusee(code + " n'est pas un module de la filière " + etudiant.getFiliere());
        }
        List<String> codes = inscriptions.computeIfAbsent(cne, k -> new CopyOnWriteArrayList<>());
        if (codes.contains(code)) {
            throw new InscriptionRefusee("Déjà inscrit(e) à " + code);
        }
        if (module.isComplet()) {
            throw new InscriptionRefusee(code + " est complet");
        }
        attendre(delaiVerificationMs);
        if (!moduleDao.prendrePlace(code)) {
            throw new InscriptionRefusee(code + " est complet");
        }
        codes.add(code);
    }

    public long getDelaiVerificationMs() {
        return delaiVerificationMs;
    }

    public void setDelaiVerificationMs(long delaiVerificationMs) {
        this.delaiVerificationMs = delaiVerificationMs;
    }

    private static void attendre(long ms) {
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}