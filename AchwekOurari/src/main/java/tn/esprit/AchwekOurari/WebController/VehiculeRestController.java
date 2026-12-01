package tn.esprit.AchwekOurari.WebController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.AchwekOurari.Services.IVehiculeServices;
import tn.esprit.AchwekOurari.WebController.dto.NbVehiculesAgenceDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeRequestDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeResponseDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeResumeDTO;
import tn.esprit.AchwekOurari.entity.CategorieVehicule;
import tn.esprit.AchwekOurari.entity.StatutVehicule;
import tn.esprit.AchwekOurari.entity.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Gestion des Véhicules", description = "Web Services REST pour la gestion du parc automobile")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeRestController {

    private final IVehiculeServices iVehiculeServices;

    // ==================== Étape 4 & 5 : DTO, Mapper & Validation ====================

    @Operation(summary = "Lister les véhicules (DTO résumé)")
    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return iVehiculeServices.findAll();
    }

    @Operation(summary = "Consulter un véhicule par ID (DTO détaillé)")
    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return iVehiculeServices.findById(id);
    }

    @Operation(summary = "Créer un véhicule avec validation et DTO")
    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> createVehicule(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(iVehiculeServices.create(dto));
    }

    // ==================== Étape 6 : Méthodes avec Keywords (K1 - K10) ====================

    @Operation(summary = "K1 — Véhicules d'une marque")
    @GetMapping("/recherche/marque/{marque}")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return iVehiculeServices.findByMarque(marque);
    }

    @Operation(summary = "K2 — Véhicules d'une catégorie et d'un statut")
    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(
            @PathVariable CategorieVehicule categorie,
            @PathVariable StatutVehicule statut) {
        return iVehiculeServices.findByCategorieAndStatut(categorie, statut);
    }

    @Operation(summary = "K3 — Véhicules dont le tarif est entre min et max, triés par tarif croissant")
    @GetMapping("/recherche/tarif/{min}/{max}")
    public List<VehiculeResumeDTO> findByTarifBetween(
            @PathVariable BigDecimal min,
            @PathVariable BigDecimal max) {
        return iVehiculeServices.findByTarifBetween(min, max);
    }

    @Operation(summary = "K4 — Véhicules dont le modèle contient un mot-clé (insensible à la casse)")
    @GetMapping("/recherche/modele/{motCle}")
    public List<VehiculeResumeDTO> findByModeleContaining(@PathVariable String motCle) {
        return iVehiculeServices.findByModeleContaining(motCle);
    }

    @Operation(summary = "K5 — Véhicules appartenant à une liste de catégories")
    @GetMapping("/recherche/categories/{categories}")
    public List<VehiculeResumeDTO> findByCategorieIn(@PathVariable List<CategorieVehicule> categories) {
        return iVehiculeServices.findByCategorieIn(categories);
    }

    @Operation(summary = "K6 — Vérifier si une immatriculation existe déjà")
    @GetMapping("/recherche/immatriculation/{immatriculation}/exists")
    public boolean existsByImmatriculation(@PathVariable String immatriculation) {
        return iVehiculeServices.existsByImmatriculation(immatriculation);
    }

    @Operation(summary = "K7 — Compter les véhicules dans un statut")
    @GetMapping("/recherche/statut/{statut}/count")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return iVehiculeServices.countByStatut(statut);
    }

    @Operation(summary = "K8 — Les 3 véhicules les moins chers")
    @GetMapping("/recherche/moins-chers")
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return iVehiculeServices.findTop3MoinsChers();
    }

    @Operation(summary = "K9 — Véhicules d'une agence par son id")
    @GetMapping("/recherche/agence/{agenceId}")
    public List<VehiculeResumeDTO> findByAgenceId(@PathVariable Long agenceId) {
        return iVehiculeServices.findByAgenceId(agenceId);
    }

    @Operation(summary = "K10 — Véhicules sans agence")
    @GetMapping("/recherche/sans-agence")
    public List<VehiculeResumeDTO> findSansAgence() {
        return iVehiculeServices.findSansAgence();
    }

    // ==================== Étape 7 : Méthodes avec jointures JPQL (J1 - J8) ====================

    @Operation(summary = "J1 — Véhicules des agences d'une ville")
    @GetMapping("/ville/{ville}")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return iVehiculeServices.findByVilleAgence(ville);
    }

    @Operation(summary = "J2 — Véhicules possédant un équipement donné")
    @GetMapping("/equipement/{libelle}")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return iVehiculeServices.findByEquipement(libelle);
    }

    @Operation(summary = "J3 — Véhicules possédant au moins N équipements")
    @GetMapping("/equipements/min/{n}")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return iVehiculeServices.findAvecAuMoinsNEquipements(n);
    }

    @Operation(summary = "J4 — Véhicules déjà réservés par un client")
    @GetMapping("/client/{clientId}")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return iVehiculeServices.findReservesParClient(clientId);
    }

    @Operation(summary = "J5 — Véhicules jamais réservés")
    @GetMapping("/jamais-reserves")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return iVehiculeServices.findJamaisReserves();
    }

    @Operation(summary = "J6 — Véhicules en maintenance à une date (yyyy-MM-dd)")
    @GetMapping("/maintenance/{date}")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(@PathVariable LocalDate date) {
        return iVehiculeServices.findEnMaintenanceLe(date);
    }

    @Operation(summary = "J7 — Un véhicule avec son agence et ses équipements en une seule requête")
    @GetMapping("/{id}/avec-equipements")
    public VehiculeResponseDTO findByIdAvecEquipements(@PathVariable Long id) {
        return iVehiculeServices.findByIdAvecEquipements(id);
    }

    @Operation(summary = "J8 — Nombre de véhicules par agence")
    @GetMapping("/statistiques/par-agence")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return iVehiculeServices.compterParAgence();
    }

    // ==================== Endpoints existants (ateliers précédents) ====================

    @Operation(summary = "Ajouter un nouveau véhicule", description = "Permet d'enregistrer un véhicule dans le parc automobile")
    @PostMapping("/add")
    public Vehicule create(@RequestBody Vehicule vehicule) {
        return iVehiculeServices.add(vehicule);
    }

    @Operation(summary = "Récupérer un véhicule par ID", description = "Retourne les caractéristiques d'un véhicule spécifique")
    @GetMapping("/get/{id}")
    public Vehicule getById(@PathVariable Long id) {
        return iVehiculeServices.getById(id);
    }

    @Operation(summary = "Récupérer tous les véhicules", description = "Retourne la liste complète de tous les véhicules du parc")
    @GetMapping("/all")
    public List<Vehicule> getAll() {
        return iVehiculeServices.getAll();
    }

    @Operation(summary = "Mettre à jour un véhicule", description = "Permet de mettre à jour les informations d'un véhicule existant")
    @PutMapping("/update")
    public Vehicule update(@RequestBody Vehicule vehicule) {
        return iVehiculeServices.update(vehicule);
    }

    @Operation(summary = "Supprimer un véhicule par ID", description = "Permet de supprimer un véhicule du parc via son identifiant")
    @DeleteMapping("/delete/{id}")
    public void deleteById(@PathVariable Long id) {
        iVehiculeServices.deleteById(id);
    }

    @PutMapping("/{idVehicule}/{idAgence}")
    Vehicule assignToAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return iVehiculeServices.assignToAgence(idVehicule, idAgence);
    }

    @PutMapping("/assignToEquipements/{idVehicule}/{idEquipement}")
    Vehicule assignToEquipements(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return iVehiculeServices.assignToEquipements(idVehicule, idEquipement);
    }

    @PutMapping("unassignToAgence/{idVehicule}/{idAgence}")
    Vehicule UnassignToAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return iVehiculeServices.UnassignToAgence(idVehicule, idAgence);
    }

    @PutMapping("/unassignToEquipements/{idVehicule}/{idEquipement}")
    Vehicule UnassignToEquipements(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return iVehiculeServices.UnassignToEquipements(idVehicule, idEquipement);
    }

    @PostMapping("/addVehiculeAndAssignToAgence/{idAgence}")
    Vehicule addVehicule(@RequestBody Vehicule vehicule, @PathVariable Long idAgence) {
        return iVehiculeServices.addVehiculeAndAssignToAgence(vehicule, idAgence);
    }

    @GetMapping("Listbycategorie/{categorie}")
    List<Vehicule> afficherVehicules(@PathVariable CategorieVehicule categorie) {
        return iVehiculeServices.getaLLbYcategorie(categorie);
    }

    @GetMapping("ListbycategorieAndTarif/{categorie}/{min}/{max}")
    List<Vehicule> afficherVehiculesParTarif(@PathVariable CategorieVehicule categorie, @PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return iVehiculeServices.getAllByCategorieAndTarif(categorie, min, max);
    }
}
