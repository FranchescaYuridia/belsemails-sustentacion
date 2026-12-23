package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.BadRequestException;
import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.exception.notFound.NotFoundException;
import com.belsemerch.mailing.persistence.entity.BelseRole;
import com.belsemerch.mailing.persistence.entity.BelseUser;
import com.belsemerch.mailing.persistence.entity.SalesAdvisor;
import com.belsemerch.mailing.persistence.entity.SystemPermission;
import com.belsemerch.mailing.persistence.enums.PermissionName;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.persistence.repository.PermissionRepository;
import com.belsemerch.mailing.persistence.repository.RefreshTokenRepository;
import com.belsemerch.mailing.persistence.repository.RoleRepository;
import com.belsemerch.mailing.persistence.repository.SalesAdvisorRepository;
import com.belsemerch.mailing.persistence.repository.UserRepository;
import com.belsemerch.mailing.service.dto.RoleAccessResponse;
import com.belsemerch.mailing.service.dto.RolePermissionsRequest;
import com.belsemerch.mailing.service.dto.UserAccountResponse;
import com.belsemerch.mailing.service.dto.UserWriteRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserDirectoryService {
    private static final String SISTEMAS = "SISTEMAS";
    private static final Set<String> ADVISOR_ROLES = Set.of("ASESOR_COMERCIAL", "ASESOR");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final SalesAdvisorRepository salesAdvisorRepository;
    private final ContactRepository contactRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserAccountResponse> list() {
        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(BelseUser::getUserName, String.CASE_INSENSITIVE_ORDER))
                .map(UserDirectoryService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoleAccessResponse> listRoles() {
        return roleRepository.findAll().stream()
                .sorted(Comparator.comparing(BelseRole::getRoleName))
                .map(UserDirectoryService::toRole)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> listPermissions() {
        return permissionRepository.findAll().stream()
                .map(permission -> permission.getPermissionName().name())
                .sorted()
                .toList();
    }

    @Transactional
    public UserAccountResponse create(UserWriteRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        requirePassword(request.password());

        BelseRole role = requireRole(request.roleName());
        var user = new BelseUser();
        user.setUserName(request.userName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        user.setActive(request.active() == null || request.active());
        userRepository.save(user);
        ensureAdvisor(user, role.getRoleName(), null);
        return toResponse(user);
    }

    @Transactional
    public UserAccountResponse update(Integer userId, UserWriteRequest request, String actorEmail) {
        BelseUser user = requireUser(userId);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, user.getUserId());

        BelseRole role = requireRole(request.roleName());
        boolean active = request.active() == null ? user.isActive() : request.active();
        guardOwnAccount(user, actorEmail, role.getRoleName(), active);
        guardLastSistemas(user, role.getRoleName(), active);

        String previousEmail = user.getEmail();
        user.setUserName(request.userName().trim());
        user.setEmail(email);
        user.setRole(role);
        user.setActive(active);
        if (request.password() != null && !request.password().isBlank()) {
            requirePassword(request.password());
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        if (!active) {
            refreshTokenRepository.revokeByUserId(user.getUserId(), Instant.now());
        }
        ensureAdvisor(user, role.getRoleName(), previousEmail);
        return toResponse(user);
    }

    @Transactional
    public void delete(Integer userId, String actorEmail) {
        BelseUser user = requireUser(userId);
        if (sameAccount(user, actorEmail)) {
            throw new BadRequestException("No puedes eliminar tu propia cuenta.");
        }
        guardLastSistemas(user, "", false);

        salesAdvisorRepository.findByUser_UserId(user.getUserId()).ifPresent(advisor -> {
            if (contactRepository.countBySalesAdvisor_SalesAdvisorId(advisor.getSalesAdvisorId()) > 0) {
                throw new ConflictException(
                        "Esta cuenta tiene contactos en su cartera. Desactívala para quitarle el acceso; los contactos se conservan."
                );
            }
            salesAdvisorRepository.delete(advisor);
        });
        refreshTokenRepository.deleteByUserId(user.getUserId());
        userRepository.delete(user);
    }

    @Transactional
    public RoleAccessResponse updatePermissions(String roleName, RolePermissionsRequest request) {
        BelseRole role = requireRole(roleName);
        var catalog = permissionRepository.findAll().stream()
                .collect(Collectors.toMap(
                        SystemPermission::getPermissionName,
                        Function.identity()
                ));
        Set<SystemPermission> selected = new LinkedHashSet<>();
        for (String permissionName : request.permissions()) {
            if (permissionName == null || permissionName.isBlank()) {
                continue;
            }
            PermissionName name;
            try {
                name = PermissionName.valueOf(permissionName.trim());
            } catch (IllegalArgumentException exception) {
                throw new BadRequestException("El permiso " + permissionName + " no existe.");
            }
            SystemPermission permission = catalog.get(name);
            if (permission == null) {
                throw new BadRequestException("El permiso " + name.name() + " no está en el catálogo.");
            }
            selected.add(permission);
        }
        role.getPermissions().clear();
        role.getPermissions().addAll(selected);
        return toRole(role);
    }

    private void ensureAdvisor(BelseUser user, String roleName, String previousEmail) {
        var existing = salesAdvisorRepository.findByUser_UserId(user.getUserId());
        if (!ADVISOR_ROLES.contains(roleName)) {
            existing.ifPresent(advisor -> {
                if (previousEmail != null && previousEmail.equalsIgnoreCase(advisor.getCommercialEmail())) {
                    advisor.setCommercialEmail(user.getEmail());
                }
            });
            return;
        }
        if (existing.isPresent()) {
            SalesAdvisor advisor = existing.get();
            if (previousEmail == null || previousEmail.equalsIgnoreCase(advisor.getCommercialEmail())) {
                advisor.setCommercialEmail(user.getEmail());
            }
            return;
        }
        var advisor = new SalesAdvisor();
        advisor.setUser(user);
        advisor.setCommercialEmail(user.getEmail());
        salesAdvisorRepository.save(advisor);
    }

    private void guardOwnAccount(BelseUser user, String actorEmail, String newRole, boolean active) {
        if (!sameAccount(user, actorEmail)) {
            return;
        }
        if (!active) {
            throw new BadRequestException("No puedes desactivar tu propia cuenta.");
        }
        if (!SISTEMAS.equals(newRole)) {
            throw new BadRequestException("No puedes quitarte el rol de Sistemas.");
        }
    }

    private void guardLastSistemas(BelseUser user, String newRole, boolean active) {
        boolean remainsSistemas = user.isActive()
                && user.getRole() != null
                && SISTEMAS.equals(user.getRole().getRoleName())
                && SISTEMAS.equals(newRole)
                && active;
        if (remainsSistemas) {
            return;
        }
        boolean wasActiveSistemas = user.isActive()
                && user.getRole() != null
                && SISTEMAS.equals(user.getRole().getRoleName());
        if (wasActiveSistemas && userRepository.countByActiveTrueAndRole_RoleName(SISTEMAS) <= 1) {
            throw new BadRequestException("Tiene que quedar al menos una cuenta de Sistemas activa.");
        }
    }

    private BelseUser requireUser(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("La cuenta no existe."));
    }

    private BelseRole requireRole(String roleName) {
        return roleRepository.findByRoleName(roleName == null ? "" : roleName.trim())
                .orElseThrow(() -> new BadRequestException("El rol no existe."));
    }

    private void ensureEmailAvailable(String email, Integer currentUserId) {
        userRepository.findByEmailIgnoreCase(email)
                .filter(other -> currentUserId == null || !currentUserId.equals(other.getUserId()))
                .ifPresent(other -> {
                    throw new ConflictException("Ya existe una cuenta con ese correo.");
                });
    }

    private static void requirePassword(String password) {
        if (password == null || password.isBlank() || password.length() < 8) {
            throw new BadRequestException("La contraseña debe tener al menos 8 caracteres.");
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean sameAccount(BelseUser user, String actorEmail) {
        return actorEmail != null && user.getEmail().equalsIgnoreCase(actorEmail.trim());
    }

    private static UserAccountResponse toResponse(BelseUser user) {
        List<String> permissions = user.getRole().getPermissions().stream()
                .map(SystemPermission::getPermissionName)
                .map(Enum::name)
                .sorted()
                .toList();
        return new UserAccountResponse(
                user.getUserId(),
                user.getUserName(),
                user.getEmail(),
                user.getRole().getRoleName(),
                permissions,
                user.isActive()
        );
    }

    private static RoleAccessResponse toRole(BelseRole role) {
        List<String> permissions = role.getPermissions().stream()
                .map(permission -> permission.getPermissionName().name())
                .sorted()
                .toList();
        return new RoleAccessResponse(role.getRoleName(), permissions);
    }
}
