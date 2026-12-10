package tn.esprit.AchwekOurari.Services.Impls;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.AchwekOurari.Repository.IAgenceRepository;
import tn.esprit.AchwekOurari.Repository.IEquipementRepository;
import tn.esprit.AchwekOurari.Repository.IVehiculeRepository;
import tn.esprit.AchwekOurari.Services.IVehiculeServices;
import tn.esprit.AchwekOurari.WebController.dto.NbVehiculesAgenceDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeRequestDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeResponseDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeResumeDTO;
import tn.esprit.AchwekOurari.WebController.exception.BusinessException;
import tn.esprit.AchwekOurari.WebController.exception.ResourceNotFoundException;
import tn.esprit.AchwekOurari.WebController.mapper.VehiculeMapper;
import tn.esprit.AchwekOurari.entity.Agence;
import tn.esprit.AchwekOurari.entity.CategorieVehicule;
import tn.esprit.AchwekOurari.entity.Equipement;
import tn.esprit.AchwekOurari.entity.StatutVehicule;
import tn.esprit.AchwekOurari.entity.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeServices {

    private final IVehiculeRepository iVehiculeRepository;
    private final IAgenceRepository iAgenceRepository;
    private final IEquipementRepository iEquipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public Vehicule getById(Long id) {
        return iVehiculeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("vehicule not found"));
    }

    @Override
    public Vehicule add(Vehicule vehicule) {
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule update(Vehicule vehicule) {
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public void deleteById(Long id) {
        iVehiculeRepository.deleteById(id);
    }

    @Override
    public List<Vehicule> getAll() {
        return iVehiculeRepository.findAll();
    }

    @Override
    public Vehicule assignToAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = getById(idVehicule);
        Agence agence = iAgenceRepository.findById(idAgence).orElseThrow(() -> new EntityNotFoundException("Agence not found"));
        vehicule.setAgence(agence);
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule assignToEquipements(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getById(idVehicule);
        Equipement equipement = iEquipementRepository.findById(idEquipement).orElseThrow(() -> new EntityNotFoundException("Equipement not found"));
        vehicule.getEquipements().add(equipement);
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule UnassignToAgence(Long idVehicule, Long idAgence) {
        Vehicule vehicule = getById(idVehicule);
        iAgenceRepository.findById(idAgence).orElseThrow(() -> new EntityNotFoundException("Agence not found"));
        vehicule.setAgence(null);
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule UnassignToEquipements(Long idVehicule, Long idEquipemnts) {
        Vehicule vehicule = getById(idVehicule);
        Equipement equipement = iEquipementRepository.findById(idEquipemnts).orElseThrow(() -> new EntityNotFoundException("Equipement not found"));
        vehicule.getEquipements().remove(equipement);
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule addVehiculeAndAssignToAgence(Vehicule vehicule, Long idAgence) {
        Agence agence = iAgenceRepository.findById(idAgence).orElseThrow(() -> new EntityNotFoundException("Agence not found"));
        vehicule.setAgence(agence);
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    public List<Vehicule> getaLLbYcategorie(CategorieVehicule categorie) {
        return iVehiculeRepository.findByCategorie(categorie);
    }

    @Override
    public List<Vehicule> getAllByCategorieAndTarif(CategorieVehicule categorie, BigDecimal min, BigDecimal max) {
        return iVehiculeRepository.findByCategorieAndTarifJournalierBetween(categorie, min, max);
    }

    public List<Vehicule> getAllBycategorie(CategorieVehicule categorie) {
        return iVehiculeRepository.findByCategorie(categorie);
    }

    // ==================== Étape 4 : DTO & Mapper ====================

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        Vehicule vehicule = iVehiculeRepository.findByIdAvecEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable avec l'id : " + id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        if (iVehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new BusinessException("Un véhicule avec l'immatriculation " + dto.immatriculation() + " existe déjà");
        }
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        Agence agence = iAgenceRepository.findById(dto.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable avec l'id : " + dto.agenceId()));
        vehicule.setAgence(agence);
        Vehicule saved = iVehiculeRepository.save(vehicule);
        return vehiculeMapper.toDto(saved);
    }

    // ==================== Étape 6 : Méthodes avec Keywords ====================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContaining(String motCle) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByModeleContainingIgnoreCase(motCle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieIn(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByImmatriculation(String immatriculation) {
        return iVehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return iVehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgenceId(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByAgenceIdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByAgenceIsNull());
    }

    // ==================== Étape 7 : Méthodes avec jointures JPQL ====================

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByVilleAgence(String ville) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByVilleAgence(ville));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByEquipement(String libelle) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByEquipement(libelle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findAvecAuMoinsNEquipements(n));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findReservesParClient(Long clientId) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findReservesParClient(clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findJamaisReserves());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findEnMaintenanceLe(date));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findByIdAvecEquipements(Long id) {
        return findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return iVehiculeRepository.compterParAgence();
    }

    @Scheduled(cron = "* * * * * *")
    @Override
    public void Alert() {
        log.info("alert");

    }


}
