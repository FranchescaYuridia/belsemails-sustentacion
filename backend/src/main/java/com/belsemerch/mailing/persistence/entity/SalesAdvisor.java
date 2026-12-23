package com.belsemerch.mailing.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Asesor comercial: un usuario del sistema que atiende a ciertos clientes.
 * Su correo comercial se usa como dato de contacto en los correos.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "sales_advisor")
public class SalesAdvisor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sales_advisor_id", nullable = false)
    private Integer salesAdvisorId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private BelseUser user;

    @Column(name = "commercial_email", length = 200)
    private String commercialEmail;
}
