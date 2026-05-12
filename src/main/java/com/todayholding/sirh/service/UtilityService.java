package com.todayholding.sirh.service;

import com.todayholding.sirh.repository.EmployeeRepository;
import com.todayholding.sirh.repository.HolidayRepository;
import com.todayholding.sirh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class UtilityService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HolidayRepository holidayRepository;

    @Value("${app.matricule.prefix:EMP}")
    private String matriculePrefix;

    @Value("${app.matricule.length:6}")
    private int matriculeLength;

    private static final String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final SecureRandom random = new SecureRandom();

    private static final Pattern UPPER_CASE = Pattern.compile("[A-Z]");
    private static final Pattern LOWER_CASE = Pattern.compile("[a-z]");
    private static final Pattern DIGIT = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");

    /**
     * Génère un matricule unique pour un nouvel employé.
     */
    public String generateMatricule() {
        String randomPart;
        boolean isUnique;

        do {
            randomPart = generateRandomString(matriculeLength);
            String matricule = matriculePrefix + randomPart;
            isUnique = isMatriculeAvailable(matricule);
        } while (!isUnique);

        return matriculePrefix + randomPart;
    }

    /**
     * Vérifie si un matricule est disponible.
     */
    public boolean isMatriculeAvailable(String matricule) {
        return !employeeRepository.existsByMatricule(matricule);
    }

    /**
     * Vérifie si un nom d'utilisateur est disponible.
     */
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    /**
     * Vérifie si un email est disponible.
     */
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    /**
     * Vérifie la force d'un mot de passe.
     */
    public Map<String, Object> checkPasswordStrength(String password) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();

        // Vérifier la longueur
        if (password.length() < 8) {
            errors.add("Le mot de passe doit contenir au moins 8 caractères");
        } else if (password.length() > 100) {
            errors.add("Le mot de passe ne doit pas dépasser 100 caractères");
        }

        // Vérifier la présence d'une majuscule
        if (!UPPER_CASE.matcher(password).find()) {
            errors.add("Le mot de passe doit contenir au moins une majuscule");
        }

        // Vérifier la présence d'une minuscule
        if (!LOWER_CASE.matcher(password).find()) {
            errors.add("Le mot de passe doit contenir au moins une minuscule");
        }

        // Vérifier la présence d'un chiffre
        if (!DIGIT.matcher(password).find()) {
            errors.add("Le mot de passe doit contenir au moins un chiffre");
        }

        // Vérifier la présence d'un caractère spécial
        if (!SPECIAL_CHAR.matcher(password).find()) {
            errors.add("Le mot de passe doit contenir au moins un caractère spécial (!@#$%^&*()_+-=[]{};':\"\\|,.<>/?)");
        }

        // Calculer le score
        int score = 0;
        if (password.length() >= 8) score += 1;
        if (password.length() >= 12) score += 1;
        if (UPPER_CASE.matcher(password).find()) score += 1;
        if (LOWER_CASE.matcher(password).find()) score += 1;
        if (DIGIT.matcher(password).find()) score += 1;
        if (SPECIAL_CHAR.matcher(password).find()) score += 1;

        result.put("isValid", errors.isEmpty());
        result.put("score", score);
        result.put("errors", errors);
        result.put("suggestions", getPasswordSuggestions(errors));

        return result;
    }

    /**
     * Génère un mot de passe aléatoire respectant les règles de sécurité.
     */
    public String generateRandomPassword() {
        // Générer un mot de passe avec au moins une majuscule, une minuscule, un chiffre et un caractère spécial
        String upper = generateRandomString(1, "ABCDEFGHIJKLMNOPQRSTUVWXYZ");
        String lower = generateRandomString(1, "abcdefghijklmnopqrstuvwxyz");
        String digit = generateRandomString(1, "0123456789");
        String special = generateRandomString(1, "!@#$%^&*()_+-=[]{};':\"\\|,.<>/?");
        String rest = generateRandomString(8, ALPHANUMERIC);

        // Mélanger les caractères
        String password = upper + lower + digit + special + rest;
        return shuffleString(password);
    }

    /**
     * Vérifie si une date est un jour ouvré (pas un week-end ou jour férié).
     */
    public boolean isWorkingDay(String dateStr, String countryCode) {
        LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_DATE);

        // Vérifier si c'est un week-end
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            return false;
        }

        // Vérifier si c'est un jour férié
        return !holidayRepository.existsByDateAndCountryCode(date, countryCode);
    }

    /**
     * Calcule le nombre de jours ouvrés entre deux dates.
     */
    public long countWorkingDays(String startDateStr, String endDateStr, String countryCode) {
        LocalDate startDate = LocalDate.parse(startDateStr, DateTimeFormatter.ISO_DATE);
        LocalDate endDate = LocalDate.parse(endDateStr, DateTimeFormatter.ISO_DATE);

        long workingDays = 0;
        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {
            if (isWorkingDay(date.toString(), countryCode)) {
                workingDays++;
            }
            date = date.plusDays(1);
        }

        return workingDays;
    }

    /**
     * Convertit un montant dans une autre devise (simulation).
     */
    public Map<String, Object> convertCurrency(double amount, String fromCurrency, String toCurrency) {
        // Taux de change simulés (à remplacer par des taux réels depuis une API)
        Map<String, Double> exchangeRates = Map.of(
                "XAF_USD", 0.0016,  // 1 XAF = 0.0016 USD
                "XAF_EUR", 0.0015,  // 1 XAF = 0.0015 EUR
                "USD_XAF", 625.0,    // 1 USD = 625 XAF
                "EUR_XAF", 666.67,   // 1 EUR = 666.67 XAF
                "USD_EUR", 0.92,     // 1 USD = 0.92 EUR
                "EUR_USD", 1.09      // 1 EUR = 1.09 USD
        );

        String key = fromCurrency + "_" + toCurrency;
        double rate = exchangeRates.getOrDefault(key, 1.0);
        double convertedAmount = amount * rate;

        return Map.of(
                "fromCurrency", fromCurrency,
                "toCurrency", toCurrency,
                "amount", amount,
                "convertedAmount", convertedAmount,
                "exchangeRate", rate,
                "timestamp", LocalDateTime.now()
        );
    }

    /**
     * Génère une chaîne aléatoire.
     */
    private String generateRandomString(int length) {
        return generateRandomString(length, ALPHANUMERIC);
    }

    /**
     * Génère une chaîne aléatoire avec des caractères spécifiques.
     */
    private String generateRandomString(int length, String characters) {
        return IntStream.range(0, length)
                .mapToObj(i -> String.valueOf(characters.charAt(random.nextInt(characters.length()))))
                .collect(Collectors.joining());
    }

    /**
     * Mélange les caractères d'une chaîne.
     */
    private String shuffleString(String string) {
        List<String> characters = Arrays.asList(string.split(""));
        Collections.shuffle(characters);
        return String.join("", characters);
    }

    /**
     * Retourne des suggestions pour améliorer un mot de passe.
     */
    private List<String> getPasswordSuggestions(List<String> errors) {
        List<String> suggestions = new ArrayList<>();

        if (errors.contains("Le mot de passe doit contenir au moins une majuscule")) {
            suggestions.add("Ajoutez une lettre majuscule (A-Z)");
        }
        if (errors.contains("Le mot de passe doit contenir au moins une minuscule")) {
            suggestions.add("Ajoutez une lettre minuscule (a-z)");
        }
        if (errors.contains("Le mot de passe doit contenir au moins un chiffre")) {
            suggestions.add("Ajoutez un chiffre (0-9)");
        }
        if (errors.contains("Le mot de passe doit contenir au moins un caractère spécial")) {
            suggestions.add("Ajoutez un caractère spécial (!@#$%^&*()_+-=[]{};':\"\\|,.<>/?)");
        }
        if (errors.contains("Le mot de passe doit contenir au moins 8 caractères")) {
            suggestions.add("Utilisez au moins 8 caractères");
        }

        return suggestions;
    }
}
