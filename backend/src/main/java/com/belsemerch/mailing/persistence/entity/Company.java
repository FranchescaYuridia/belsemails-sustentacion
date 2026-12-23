package com.belsemerch.mailing.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "company")
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id", nullable = false)
    private Integer companyId;

    // RUC y nombre son unicos en la base (uq_company_ruc, uq_company_company_name);
    // CompanyService lo revisa antes para dar un mensaje claro.
    @Column(name = "ruc", nullable = false, length = 11)
    private String ruc;

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    // Sector de la empresa. Al elegir destinatarios se suma a las etiquetas de cada contacto.
    @ManyToMany
    @JoinTable(
            name = "company_tag",
            joinColumns = @JoinColumn(name = "company_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
}
