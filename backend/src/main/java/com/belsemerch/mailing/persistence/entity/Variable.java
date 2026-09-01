package com.belsemerch.mailing.persistence.entity;

import jakarta.persistence.*;
import lombok.NonNull;

@Entity
@Table(name="variable")
public class Variable {
    @Id
    @Column(name="variable_id", nullable=false)
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public int variable_id;

    @Column(name="variable_name", nullable=false)
    public String variable_name;
}
