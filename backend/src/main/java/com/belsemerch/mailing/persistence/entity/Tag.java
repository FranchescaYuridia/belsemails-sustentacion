package com.belsemerch.mailing.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "tag")
public class Tag {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id", nullable = false)
    private Integer tagId;

    // La unicidad la garantiza la base (uq_tag_tag_name) y TagService.
    @Column(name = "tag_name", nullable = false, length = 100)
    private String tagName;
}
