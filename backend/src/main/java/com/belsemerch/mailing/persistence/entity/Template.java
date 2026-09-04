package com.belsemerch.mailing.persistence.entity;

import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name="template")
@NoArgsConstructor
public class Template {
    @Id
    @Column(name="template_id",nullable=false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public int templateId;

    @Column(name="template_name",nullable=false)
    public String templateName;

    @Column(name="html_structure",nullable=false, columnDefinition = "TEXT")
    public String htmlStructure;

    @Column(name = "description")
    public String description;

    @ManyToMany
    @JoinTable(
            name = "template_variable",
            joinColumns = @JoinColumn(name = "template_id"),
            inverseJoinColumns = @JoinColumn(name = "variable_id")
    )
    private Set<Variable> variables = new HashSet<>();

    //indica cómo se debe guardar el enum en PostgreSQL
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TemplateStatus status = TemplateStatus.DRAFT;
}
