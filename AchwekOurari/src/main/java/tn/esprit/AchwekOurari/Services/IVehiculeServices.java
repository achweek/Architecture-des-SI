package tn.esprit.AchwekOurari.Services;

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

public interface IVehiculeServices {
    Vehicule getById(Long id);
    Vehicule add(Vehicule vehicule);
    Vehicule update(Vehicule vehicule);
    void deleteById(Long id);
    List<Vehicule> getAll();
    Vehicule assignToAgence(Long idVehicule, Long idAgence);
    Vehicule assignToEquipements(Long idVehicule, Long idEquipemnts);
    Vehicule UnassignToAgence(Long idVehicule, Long idAgence);
    Vehicule UnassignToEquipements(Long idVehicule, Long idEquipemnts);

    Vehicule addVehiculeAndAssignToAgence(Vehicule vehicule, Long idAgence);
    List<Vehicule> getaLLbYcategorie(CategorieVehicule categorie);
    List<Vehicule> getAllByCategorieAndTarif(CategorieVehicule categorie, BigDecimal min, BigDecimal max);

    // Étape 4 : DTO & Mapper
    VehiculeResponseDTO findById(Long id);
    List<VehiculeResumeDTO> findAll();
    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    // Étape 6 : Méthodes avec Keywords (K1 - K10)
    List<VehiculeResumeDTO> findByMarque(String marque);
    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);
    List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max);
    List<VehiculeResumeDTO> findByModeleContaining(String motCle);
    List<VehiculeResumeDTO> findByCategorieIn(List<CategorieVehicule> categories);
    boolean existsByImmatriculation(String immatriculation);
    long countByStatut(StatutVehicule statut);
    List<VehiculeResumeDTO> findTop3MoinsChers();
    List<VehiculeResumeDTO> findByAgenceId(Long agenceId);
    List<VehiculeResumeDTO> findSansAgence();

    // Étape 7 : Méthodes avec jointures JPQL (J1 - J8)
    List<VehiculeResumeDTO> findByVilleAgence(String ville);
    List<VehiculeResumeDTO> findByEquipement(String libelle);
    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);
    List<VehiculeResumeDTO> findReservesParClient(Long clientId);
    List<VehiculeResumeDTO> findJamaisReserves();
    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);
    VehiculeResponseDTO findByIdAvecEquipements(Long id);
    List<NbVehiculesAgenceDTO> compterParAgence();
    void Alert();
}
