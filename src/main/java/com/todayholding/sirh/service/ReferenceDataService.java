package com.todayholding.sirh.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReferenceDataService {

    /**
     * Récupère la liste des pays.
     */
    public List<Map<String, Object>> getCountries() {
        return Arrays.asList(
                Map.of("code", "CM", "name", "Cameroun", "flag", "🇨🇲"),
                Map.of("code", "FR", "name", "France", "flag", "🇫🇷"),
                Map.of("code", "BE", "name", "Belgique", "flag", "🇧🇪"),
                Map.of("code", "CA", "name", "Canada", "flag", "🇨🇦"),
                Map.of("code", "US", "name", "États-Unis", "flag", "🇺🇸"),
                Map.of("code", "GB", "name", "Royaume-Uni", "flag", "🇬🇧"),
                Map.of("code", "DE", "name", "Allemagne", "flag", "🇩🇪"),
                Map.of("code", "CH", "name", "Suisse", "flag", "🇨🇭"),
                Map.of("code", "SN", "name", "Sénégal", "flag", "🇸🇳"),
                Map.of("code", "CI", "name", "Côte d'Ivoire", "flag", "🇨🇮")
        );
    }

    /**
     * Récupère la liste des villes par pays.
     */
    public List<Map<String, Object>> getCitiesByCountry(String countryCode) {
        switch (countryCode) {
            case "CM":
                return Arrays.asList(
                        Map.of("code", "YA", "name", "Yaoundé"),
                        Map.of("code", "DB", "name", "Douala"),
                        Map.of("code", "BA", "name", "Bafoussam"),
                        Map.of("code", "GA", "name", "Garoua"),
                        Map.of("code", "MA", "name", "Maroua"),
                        Map.of("code", "BU", "name", "Buea"),
                        Map.of("code", "BAF", "name", "Bamenda"),
                        Map.of("code", "KRI", "name", "Kribi"),
                        Map.of("code", "LIM", "name", "Limbe"),
                        Map.of("code", "NKA", "name", "Nkongsamba")
                );
            case "FR":
                return Arrays.asList(
                        Map.of("code", "PAR", "name", "Paris"),
                        Map.of("code", "LYO", "name", "Lyon"),
                        Map.of("code", "MAR", "name", "Marseille"),
                        Map.of("code", "TLS", "name", "Toulouse"),
                        Map.of("code", "NCE", "name", "Nice"),
                        Map.of("code", "NAN", "name", "Nantes"),
                        Map.of("code", "STR", "name", "Strasbourg"),
                        Map.of("code", "MON", "name", "Montpellier"),
                        Map.of("code", "BOR", "name", "Bordeaux"),
                        Map.of("code", "LIL", "name", "Lille")
                );
            case "BE":
                return Arrays.asList(
                        Map.of("code", "BRU", "name", "Bruxelles"),
                        Map.of("code", "ANT", "name", "Anvers"),
                        Map.of("code", "GNT", "name", "Gand"),
                        Map.of("code", "CHA", "name", "Charleroi"),
                        Map.of("code", "LIE", "name", "Liège"),
                        Map.of("code", "BRG", "name", "Bruges"),
                        Map.of("code", "NAM", "name", "Namur"),
                        Map.of("code", "LEU", "name", "Leuven"),
                        Map.of("code", "MON", "name", "Mons"),
                        Map.of("code", "MEC", "name", "Malines")
                );
            default:
                return List.of();
        }
    }

    /**
     * Récupère la liste des postes.
     */
    public List<String> getPositions() {
        return Arrays.asList(
                "Directeur Général",
                "Directeur Adjoint",
                "Directeur des Ressources Humaines",
                "Responsable RH",
                "Chargé de Recrutement",
                "Chargé de Formation",
                "Responsable Paie",
                "Comptable",
                "Directeur Financier",
                "Contrôleur de Gestion",
                "Analyste Financier",
                "Directeur Informatique",
                "Développeur Logiciel",
                "Administrateur Système",
                "Administrateur Réseau",
                "Chef de Projet",
                "Ingénieur Logiciel",
                "Technicien Support",
                "Responsable Marketing",
                "Chargé de Communication",
                "Commercial",
                "Assistant Administratif",
                "Secrétaire",
                "Agent de Sécurité",
                "Agent d'Entretien",
                "Chauffeur",
                "Ouvrier",
                "Technicien de Maintenance",
                "Stagiaire"
        );
    }

    /**
     * Récupère la liste des services.
     */
    public List<String> getServices() {
        return Arrays.asList(
                "Direction Générale",
                "Ressources Humaines",
                "Finance et Comptabilité",
                "Informatique",
                "Marketing et Communication",
                "Commercial",
                "Production",
                "Logistique",
                "Qualité",
                "Maintenance",
                "Sécurité",
                "Administratif",
                "Juridique",
                "Achats",
                "Formation",
                "Recrutement"
        );
    }

    /**
     * Récupère la liste des directions.
     */
    public List<String> getDirections() {
        return Arrays.asList(
                "Direction Générale",
                "Direction des Ressources Humaines",
                "Direction Financière",
                "Direction Informatique",
                "Direction Commerciale",
                "Direction de la Production",
                "Direction Administrative"
        );
    }

    /**
     * Récupère la liste des types de contrats.
     */
    public List<String> getContractTypes() {
        return Arrays.asList(
                "CDI", // Contrat à Durée Indéterminée
                "CDD", // Contrat à Durée Déterminée
                "STAGE", // Stage
                "ALTERNANCE", // Alternance
                "INTÉRIM", // Intérim
                "TEMPS_PARTIEL", // Temps partiel
                "TELETRAVAIL", // Télétravail
                "CONTRAT_PROJET", // Contrat par projet
                "CONTRAT_SAISONNIER" // Contrat saisonnier
        );
    }

    /**
     * Récupère la liste des statuts de contrats.
     */
    public List<String> getContractStatuses() {
        return Arrays.asList(
                "ACTIF",
                "EN_ATTENTE",
                "SUSPENDU",
                "TERMINÉ",
                "EXPIRÉ",
                "RÉSILIÉ",
                "RENOUVELÉ"
        );
    }

    /**
     * Récupère la liste des types de congés.
     */
    public List<String> getLeaveTypes() {
        return Arrays.asList(
                "CONGÉ_ANNUEL", // Congé annuel
                "CONGÉ_MALADIE", // Congé maladie
                "CONGÉ_MATERNITÉ", // Congé maternité
                "CONGÉ_PATERNITÉ", // Congé paternité
                "CONGÉ_SANS_SOLDE", // Congé sans solde
                "CONGÉ_POUR_RAISONS_FAMILIALES", // Congé pour raisons familiales
                "CONGÉ_DE_FORMATION", // Congé de formation
                "CONGÉ_POUR_MARIAGE", // Congé pour mariage
                "CONGÉ_POUR_DÉMÉNAGEMENT", // Congé pour déménagement
                "CONGÉ_POUR_DEUIL", // Congé pour deuil
                "CONGÉ_POUR_EVÉNEMENTS_EXCEPTIONNELS", // Congé pour événements exceptionnels
                "RTT", // Réduction du Temps de Travail
                "CONGÉ_SABBATIQUE" // Congé sabbatique
        );
    }

    /**
     * Récupère la liste des statuts de congés.
     */
    public List<String> getLeaveStatuses() {
        return Arrays.asList(
                "EN_ATTENTE", // En attente d'approbation
                "APPROUVÉ", // Approuvé
                "REJETÉ", // Rejeté
                "ANNULÉ", // Annulé
                "EN_COURS", // En cours
                "TERMINÉ" // Terminé
        );
    }

    /**
     * Récupère la liste des statuts d'employés.
     */
    public List<String> getEmployeeStatuses() {
        return Arrays.asList(
                "ACTIF", // Actif
                "EN_CONGÉ", // En congé
                "EN_ARRÊT_MALADIE", // En arrêt maladie
                "EN_MATERNITÉ", // En maternité
                "EN_PATERNITÉ", // En paternité
                "EN_FORMATION", // En formation
                "SUSPENDU", // Suspendu
                "LICENCIÉ", // Licencié
                "DÉMISSIONNAIRE", // Démissionnaire
                "RETRAITÉ", // Retraité
                "DÉCÉDÉ" // Décédé
        );
    }

    /**
     * Récupère la liste des devises.
     */
    public List<Map<String, Object>> getCurrencies() {
        return Arrays.asList(
                Map.of("code", "XAF", "name", "Franc CFA", "symbol", "FCFA"),
                Map.of("code", "EUR", "name", "Euro", "symbol", "€"),
                Map.of("code", "USD", "name", "Dollar Américain", "symbol", "$"),
                Map.of("code", "GBP", "name", "Livre Sterling", "symbol", "£"),
                Map.of("code", "JPY", "name", "Yen Japonais", "symbol", "¥"),
                Map.of("code", "CAD", "name", "Dollar Canadien", "symbol", "CA$"),
                Map.of("code", "CHF", "name", "Franc Suisse", "symbol", "CHF"),
                Map.of("code", "AUD", "name", "Dollar Australien", "symbol", "AU$"),
                Map.of("code", "CNY", "name", "Yuan Chinois", "symbol", "¥"),
                Map.of("code", "INR", "name", "Roupie Indienne", "symbol", "₹")
        );
    }

    /**
     * Récupère la liste des groupes sanguins.
     */
    public List<String> getBloodGroups() {
        return Arrays.asList(
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        );
    }

    /**
     * Récupère la liste des statuts maritaux.
     */
    public List<String> getMaritalStatuses() {
        return Arrays.asList(
                "CÉLIBATAIRE",
                "MARIÉ(E)",
                "DIVORCÉ(E)",
                "VEUF(VE)",
                "UNION_LIBRE",
                "PACSÉ(E)"
        );
    }
}