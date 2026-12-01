package tn.esprit.AchwekOurari.WebController.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeRequestDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeResponseDTO;
import tn.esprit.AchwekOurari.WebController.dto.VehiculeResumeDTO;
import tn.esprit.AchwekOurari.entity.Equipement;
import tn.esprit.AchwekOurari.entity.Vehicule;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    // 1. Entité -> DTO détaillé
    @Mapping(target = "id", source = "idVehicule")
    @Mapping(target = "agenceNom", source = "agence.nom")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeResponseDTO toDto(Vehicule vehicule);

    // 2. Entité -> DTO résumé
    @Mapping(target = "id", source = "idVehicule")
    VehiculeResumeDTO toResumeDto(Vehicule vehicule);

    List<VehiculeResumeDTO> toResumeDtoList(List<Vehicule> vehicules);

    // 3. DTO -> Entité
    @Mapping(target = "idVehicule", ignore = true)
    @Mapping(target = "statut", constant = "Disponible")
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "equipements", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "maintenances", ignore = true)
    Vehicule toEntity(VehiculeRequestDTO dto);

    // 4. Conversion d'un élément de la collection d'équipements
    default String toLibelle(Equipement equipement) {
        return equipement != null ? equipement.getLibelle() : null;
    }
}
