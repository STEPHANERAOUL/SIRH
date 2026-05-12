package com.todayholding.sirh.util;

import com.todayholding.sirh.model.Employee;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class MatriculeGenerator {

    // Constantes pour éviter les duplications
    private static final String COMPANY_CODE = "TODAY";
    private static final String DEFAULT_CODE = "XXXX";
    private static final int CODE_LENGTH = 4;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final int SEQUENCE_LENGTH = 6;

    /**
     * Génère un matricule unique pour un employé
     * Format: TODAY[DIRECTION][SERVICE][DATEHEURE]-[SÉQUENCE]
     * Exemple: TODAYDGIT20240512143025-000001
     *
     * @param employee L'employé pour lequel générer le matricule
     * @param sequence Le numéro de séquence (doit être >= 0)
     * @return Le matricule généré
     * @throws IllegalArgumentException si le numéro de séquence est négatif
     */
    public static String generateMatricule(Employee employee, long sequence) {
        validateSequence(sequence);

        StringBuilder matricule = new StringBuilder(COMPANY_CODE);

        // Ajouter le code direction (4 caractères max)
        appendCode(matricule, employee.getDirection());

        // Ajouter le code service (4 caractères max)
        appendCode(matricule, employee.getService());

        // Ajouter la date et l'heure
        appendDateTime(matricule);

        // Ajouter la séquence
        appendSequence(matricule, sequence);

        return matricule.toString();
    }

    /**
     * Génère un matricule avec un numéro de séquence par défaut (1)
     *
     * @param employee L'employé pour lequel générer le matricule
     * @return Le matricule généré
     */
    public static String generateMatricule(Employee employee) {
        return generateMatricule(employee, 1L);
    }

    /**
     * Valide que le numéro de séquence est valide
     *
     * @param sequence Le numéro de séquence à valider
     * @throws IllegalArgumentException si le numéro est négatif
     */
    private static void validateSequence(long sequence) {
        if (sequence < 0) {
            throw new IllegalArgumentException("Le numéro de séquence doit être positif ou nul");
        }
    }

    /**
     * Ajoute un code (direction ou service) au matricule
     *
     * @param matricule Le StringBuilder du matricule en construction
     * @param code Le code à ajouter (peut être null)
     */
    private static void appendCode(StringBuilder matricule, String code) {
        if (StringUtils.hasText(code)) {
            String truncatedCode = code.substring(0, Math.min(CODE_LENGTH, code.length())).toUpperCase();
            matricule.append(truncatedCode);
        } else {
            matricule.append(DEFAULT_CODE);
        }
    }

    /**
     * Ajoute la date et l'heure au matricule
     *
     * @param matricule Le StringBuilder du matricule en construction
     */
    private static void appendDateTime(StringBuilder matricule) {
        matricule.append(LocalDateTime.now().format(DATE_FORMATTER));
    }

    /**
     * Ajoute la séquence au matricule
     *
     * @param matricule Le StringBuilder du matricule en construction
     * @param sequence Le numéro de séquence
     */
    private static void appendSequence(StringBuilder matricule, long sequence) {
        matricule.append("-").append(String.format("%0" + SEQUENCE_LENGTH + "d", sequence));
    }

    /**
     * Valide qu'un employé n'est pas null
     *
     * @param employee L'employé à valider
     * @throws IllegalArgumentException si l'employé est null
     */
    private static void validateEmployee(Employee employee) {
        Objects.requireNonNull(employee, "L'employé ne peut pas être null");
    }

    /**
     * Génère un matricule temporaire pour les tests
     *
     * @return Un matricule temporaire
     */
    public static String generateTempMatricule() {
        return COMPANY_CODE + DEFAULT_CODE + DEFAULT_CODE +
                LocalDateTime.now().format(DATE_FORMATTER) + "-000000";
    }
}