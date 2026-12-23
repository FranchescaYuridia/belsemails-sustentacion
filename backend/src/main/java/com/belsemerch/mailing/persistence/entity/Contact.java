package com.belsemerch.mailing.persistence.entity;

import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.DynamicUpdate;

import java.util.HashSet;
import java.util.Set;

@Entity
@DynamicUpdate
@Getter
@Setter
@NoArgsConstructor
@Table(name = "contact")
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contact_id", nullable = false)
    private Integer contactId;

    @Column(name = "contact_name", nullable = false, length = 200)
    private String contactName;

    // Unico en la base (uq_contact_email); ContactService lo revisa antes.
    @Column(name = "contact_email", nullable = false, length = 100)
    private String contactEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "contact_type", nullable = false, length = 45)
    private ContactType contactType;

    @Enumerated(EnumType.STRING)
    @Column(name = "client_kind", nullable = false, length = 20)
    private ClientKind clientKind = ClientKind.INDIVIDUAL;

    // false = la persona pidio no recibir correos. Nunca se le debe escribir.
    @Column(name = "accepts_emails", nullable = false)
    private boolean acceptsEmails = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private Company company;

    // Sector o lo que más pide. Se combina con las etiquetas de su empresa, si tiene.
    @BatchSize(size = 50)
    @ManyToMany
    @JoinTable(
            name = "contact_tag",
            joinColumns = @JoinColumn(name = "contact_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_advisor_id", nullable = false)
    private SalesAdvisor salesAdvisor;
}
