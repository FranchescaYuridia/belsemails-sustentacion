package com.belsemerch.mailing.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name="variable")
@NoArgsConstructor
public class Variable {
    @Id
    @Column(name="variable_id", nullable=false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public int variableId;

    @Column(name="variable_name", nullable=false)
    public String variableName;
}
