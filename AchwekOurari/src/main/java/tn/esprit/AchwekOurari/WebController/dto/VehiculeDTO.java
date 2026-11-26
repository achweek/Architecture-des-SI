package tn.esprit.AchwekOurari.WebController.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import tn.esprit.AchwekOurari.entity.CategorieVehicule;

import java.math.BigDecimal;

@Getter
@Setter
public class VehiculeDTO {
    @NotBlank
    private String immatriculation;
    private String marque;
    private String modele;
    private CategorieVehicule categorie;
    private BigDecimal tarif;
    private String nomAgence;

}
