package com.todayholding.sirh.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Configuration pour activer les tâches planifiées.
 */
@Configuration
@EnableScheduling
public class SchedulerConfig {
    // Les tâches planifiées sont définies dans les classes de service avec @Scheduled
}
