package com.todayholding.sirh.service;

import com.todayholding.sirh.model.User;
import com.todayholding.sirh.repository.UserRepository;
import com.todayholding.sirh.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service personnalisé pour charger les détails de l'utilisateur.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec le nom d'utilisateur: " + username));

        if (!user.isActive()) {
            throw new UsernameNotFoundException("Utilisateur désactivé: " + username);
        }

        return CustomUserDetails.build(user);
    }

    /**
     * Charge un utilisateur par son email.
     */
    @Transactional
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email: " + email));

        if (!user.isActive()) {
            throw new UsernameNotFoundException("Utilisateur désactivé pour l'email: " + email);
        }

        return CustomUserDetails.build(user);
    }
}