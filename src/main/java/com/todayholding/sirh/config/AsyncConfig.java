package com.todayholding.sirh.config;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/**
 * Configuration pour les tâches asynchrones.
 * Permet d'exécuter des méthodes en arrière-plan avec un pool de threads dédié.
 */
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    /**
     * Configuration du pool de threads pour les tâches asynchrones.
     */
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Nom du pool de threads
        executor.setThreadNamePrefix("SIRH-Async-");

        // Nombre de threads de base
        executor.setCorePoolSize(5);

        // Nombre maximum de threads
        executor.setMaxPoolSize(20);

        // Taille de la file d'attente
        executor.setQueueCapacity(100);

        // Temps d'inactivité avant la réduction du pool (en secondes)
        executor.setKeepAliveSeconds(60);

        // Rejeter les tâches si la file est pleine
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());

        executor.initialize();
        return executor;
    }

    /**
     * Gestionnaire d'exceptions pour les tâches asynchrones.
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return new AsyncUncaughtExceptionHandler() {
            @Override
            public void handleUncaughtException(Throwable ex, Method method, Object... params) {
                System.err.println("Exception dans la tâche asynchrone " + method.getName() + ": " + ex.getMessage());
                ex.printStackTrace();
            }
        };
    }
}
