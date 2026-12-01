# TP Véhicule — DTO, MapStruct, Bean Validation, Keywords & Jointures JPQL

Projet **AutoLoc** (`AchwekOurari`) — Travaux Pratiques : *DTO Vehicule avec MapStruct, méthodes Keywords, jointures et validation*.

- **URL Swagger UI** : `http://localhost:8081/api/swagger-ui/index.html`
- **Base URL API** : `http://localhost:8081/api/vehicules`

---

## Réponses aux questions de l'atelier

### Question 1 : `VehiculeResponseDTO` contient l'`id` et le `statut`, alors que `VehiculeRequestDTO` ne les contient pas. Pourquoi ?

- **`id`** : l'identifiant est généré automatiquement côté base de données (`@GeneratedValue(strategy = GenerationType.IDENTITY)`) lors de l'insertion ; le client ne doit pas le fournir à la création. En revanche, il est nécessaire dans la réponse (`VehiculeResponseDTO`) pour consulter, modifier ou référencer le véhicule créé.
- **`statut`** : le statut initial est une règle métier gérée côté serveur. Dans `VehiculeMapper.toEntity`, il est fixé automatiquement à `Disponible` (`@Mapping(target = "statut", constant = "Disponible")`). L'exclure du DTO de requête empêche un client d'imposer un statut invalide (ex. `Loue` ou `Maintenance`) dès la création, tout en permettant de retourner le statut réel dans `VehiculeResponseDTO`.

---

### Question 2 : Pourquoi la conversion `toDto` doit-elle s'exécuter dans la méthode `@Transactional` du service et pas dans le contrôleur ?

- L'entité `Vehicule` possède des associations chargées en mode **`LAZY`** (notamment `equipements`, `maintenances`, `reservations`).
- La session Hibernate (`EntityManager`) reste ouverte uniquement pendant la durée de la transaction dans la couche service (`@Transactional`). Une fois retournée au contrôleur, la session peut être fermée (notamment si `spring.jpa.open-in-view=false`), ce qui provoquerait une **`LazyInitializationException`** lorsque MapStruct accède à `vehicule.getEquipements()` pour extraire les libellés.
- De plus, convertir dans le service respecte l'architecture en couches : le contrôleur ne manipule jamais d'entités JPA, uniquement des DTO.

---

### Question 3 : Pourquoi place-t-on les contraintes de validation sur le DTO de requête plutôt que sur l'entité `Vehicule` ?

- **Séparation des responsabilités** : `VehiculeRequestDTO` représente le contrat d'entrée de l'API REST (contrôle des données saisies par le client), tandis que l'entité `Vehicule` représente le modèle de persistance JPA.
- **Règles adaptées à chaque cas d'usage** : une même entité peut correspondre à plusieurs DTO (création, mise à jour, recherche) ayant des contraintes différentes (par exemple `agenceId` obligatoire à la création dans `VehiculeRequestDTO`, alors qu'un véhicule peut ne pas avoir d'agence associée en base).
- **Validation en amont** : grâce à `@Valid` dans le contrôleur, les données invalides sont rejetées immédiatement (HTTP `400 Bad Request` via `GlobalExceptionHandler`) avant même d'atteindre la couche service ou d'ouvrir une transaction en base de données.

---

## Comparaison des requêtes SQL — `findById` vs `findByIdAvecEquipements` (J7)

- **Avant J7 (`findById` standard)** : Hibernate exécute plusieurs requêtes SQL séparées :
  1. `SELECT` sur `vehicule` (avec éventuel `LEFT JOIN` sur `agence` `@ManyToOne`)
  2. `SELECT` supplémentaire sur `vehicule_equipements` + `equipement` au moment où `vehiculeMapper.toDto` parcourt `vehicule.getEquipements()` (chargement `LAZY`).
- **Après J7 (`findByIdAvecEquipements` avec `LEFT JOIN FETCH v.agence LEFT JOIN FETCH v.equipements`)** : Hibernate exécute **une seule requête SQL** combinant `vehicule`, `agence`, `vehicule_equipements` et `equipement` :

```sql
select
    v1_0.id_vehicule,
    a1_0.id_agence, a1_0.adresse, a1_0.nom, a1_0.telephone, a1_0.ville,
    v1_0.categorie,
    e1_0.vehicules_id_vehicule, e1_1.id_equipement, e1_1.libelle,
    v1_0.immatriculation, v1_0.marque, v1_0.modele, v1_0.statut, v1_0.tarif_journalier
from vehicule v1_0
left join agence a1_0 on a1_0.id_agence = v1_0.agence_id_agence
left join vehicule_equipements e1_0 on v1_0.id_vehicule = e1_0.vehicules_id_vehicule
left join equipement e1_1 on e1_1.id_equipement = e1_0.equipements_id_equipement
where v1_0.id_vehicule = ?
```

---

## Récapitulatif des endpoints exposés (`VehiculeRestController`)

| Étape | Méthode & URL | Description |
|---|---|---|
| 4 | `GET /api/vehicules` | Liste des véhicules (`VehiculeResumeDTO`) |
| 4 / 7 | `GET /api/vehicules/{id}` | Détail d'un véhicule (`VehiculeResponseDTO`, via J7) |
| 4 / 5 | `POST /api/vehicules` | Création d'un véhicule validé (`@Valid`, `201 Created`, `400`, `404`, `409`) |
| 6 (K1) | `GET /api/vehicules/recherche/marque/{marque}` | Véhicules d'une marque |
| 6 (K2) | `GET /api/vehicules/recherche/categorie/{categorie}/statut/{statut}` | Véhicules par catégorie et statut |
| 6 (K3) | `GET /api/vehicules/recherche/tarif/{min}/{max}` | Tarif entre min et max, tri croissant |
| 6 (K4) | `GET /api/vehicules/recherche/modele/{motCle}` | Modèle contenant un mot-clé (insensible à la casse) |
| 6 (K5) | `GET /api/vehicules/recherche/categories/{categories}` | Véhicules dans une liste de catégories |
| 6 (K6) | `GET /api/vehicules/recherche/immatriculation/{immatriculation}/exists` | Vérification d'existence d'immatriculation |
| 6 (K7) | `GET /api/vehicules/recherche/statut/{statut}/count` | Nombre de véhicules par statut |
| 6 (K8) | `GET /api/vehicules/recherche/moins-chers` | Les 3 véhicules les moins chers |
| 6 (K9) | `GET /api/vehicules/recherche/agence/{agenceId}` | Véhicules d'une agence |
| 6 (K10) | `GET /api/vehicules/recherche/sans-agence` | Véhicules sans agence |
| 7 (J1) | `GET /api/vehicules/ville/{ville}` | Véhicules des agences d'une ville |
| 7 (J2) | `GET /api/vehicules/equipement/{libelle}` | Véhicules possédant un équipement |
| 7 (J3) | `GET /api/vehicules/equipements/min/{n}` | Véhicules avec au moins N équipements |
| 7 (J4) | `GET /api/vehicules/client/{clientId}` | Véhicules réservés par un client |
| 7 (J5) | `GET /api/vehicules/jamais-reserves` | Véhicules jamais réservés |
| 7 (J6) | `GET /api/vehicules/maintenance/{date}` | Véhicules en maintenance à une date (`yyyy-MM-dd`) |
| 7 (J7) | `GET /api/vehicules/{id}/avec-equipements` | Véhicule avec agence et équipements en une requête |
| 7 (J8) | `GET /api/vehicules/statistiques/par-agence` | Nombre de véhicules par agence (`NbVehiculesAgenceDTO`) |
