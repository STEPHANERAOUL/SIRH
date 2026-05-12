package com.todayholding.sirh.dto.response;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Réponse détaillée pour un rôle.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleResponse {
    private Long id;
    private String name;
    private String description;
    private boolean isSystemRole;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Set<Long> permissionIds;
    private Set<String> permissionNames;
    private List<PermissionResponse> permissions;
    private int userCount; // Nombre d'utilisateurs avec ce rôle
}