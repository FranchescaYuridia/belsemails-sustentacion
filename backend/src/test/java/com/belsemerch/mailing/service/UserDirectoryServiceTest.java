package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.BadRequestException;
import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.persistence.entity.BelseRole;
import com.belsemerch.mailing.persistence.entity.BelseUser;
import com.belsemerch.mailing.persistence.entity.SalesAdvisor;
import com.belsemerch.mailing.persistence.repository.ContactRepository;
import com.belsemerch.mailing.persistence.repository.PermissionRepository;
import com.belsemerch.mailing.persistence.repository.RefreshTokenRepository;
import com.belsemerch.mailing.persistence.repository.RoleRepository;
import com.belsemerch.mailing.persistence.repository.SalesAdvisorRepository;
import com.belsemerch.mailing.persistence.repository.UserRepository;
import com.belsemerch.mailing.service.dto.UserWriteRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDirectoryServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PermissionRepository permissionRepository;
    @Mock
    private SalesAdvisorRepository salesAdvisorRepository;
    @Mock
    private ContactRepository contactRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void createAdvisorAlsoOpensAPortfolio() {
        UserDirectoryService service = service();
        when(userRepository.findByEmailIgnoreCase("nueva@belse.demo.test")).thenReturn(Optional.empty());
        when(roleRepository.findByRoleName("ASESOR_COMERCIAL")).thenReturn(Optional.of(role("ASESOR_COMERCIAL")));
        when(passwordEncoder.encode("clave1234")).thenReturn("hash");
        when(userRepository.save(any(BelseUser.class))).thenAnswer(invocation -> {
            BelseUser user = invocation.getArgument(0);
            user.setUserId(9);
            return user;
        });
        when(salesAdvisorRepository.findByUser_UserId(9)).thenReturn(Optional.empty());

        var created = service.create(new UserWriteRequest(
                "Nueva Asesora",
                "nueva@belse.demo.test",
                "clave1234",
                "ASESOR_COMERCIAL",
                true
        ));

        assertEquals("ASESOR_COMERCIAL", created.roleName());
        verify(salesAdvisorRepository).save(any(SalesAdvisor.class));
    }

    @Test
    void cannotDeleteOwnAccount() {
        UserDirectoryService service = service();
        BelseUser self = user(1, "sistemas@belse.demo.test", "SISTEMAS");
        when(userRepository.findById(1)).thenReturn(Optional.of(self));

        assertThrows(
                BadRequestException.class,
                () -> service.delete(1, "sistemas@belse.demo.test")
        );
        verify(userRepository, never()).delete(any());
    }

    @Test
    void advisorWithContactsIsDeactivatedInsteadOfDeleted() {
        UserDirectoryService service = service();
        BelseUser advisorUser = user(4, "andrea@belse.demo.test", "ASESOR_COMERCIAL");
        SalesAdvisor advisor = new SalesAdvisor();
        advisor.setSalesAdvisorId(7);
        advisor.setUser(advisorUser);
        when(userRepository.findById(4)).thenReturn(Optional.of(advisorUser));
        when(salesAdvisorRepository.findByUser_UserId(4)).thenReturn(Optional.of(advisor));
        when(contactRepository.countBySalesAdvisor_SalesAdvisorId(7)).thenReturn(3L);

        assertThrows(
                ConflictException.class,
                () -> service.delete(4, "sistemas@belse.demo.test")
        );
        verify(userRepository, never()).delete(any());
    }

    private UserDirectoryService service() {
        return new UserDirectoryService(
                userRepository,
                roleRepository,
                permissionRepository,
                salesAdvisorRepository,
                contactRepository,
                refreshTokenRepository,
                passwordEncoder
        );
    }

    private static BelseRole role(String name) {
        BelseRole role = new BelseRole();
        role.setRoleName(name);
        return role;
    }

    private static BelseUser user(int id, String email, String roleName) {
        BelseUser user = new BelseUser();
        user.setUserId(id);
        user.setEmail(email);
        user.setUserName(email);
        user.setActive(true);
        user.setRole(role(roleName));
        return user;
    }
}
