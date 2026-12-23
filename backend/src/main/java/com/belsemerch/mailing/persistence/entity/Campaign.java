package com.belsemerch.mailing.persistence.entity;

import com.belsemerch.mailing.persistence.enums.CampaignCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "campaign")
@Getter
@Setter
@NoArgsConstructor
public class Campaign {

    @Id
    @Column(name="campaign_id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int campaignId;

    @Column(name = "campaign_name", nullable = false, length = 255)
    private String campaignName;

    @Column(name = "subject",nullable = false,length = 255)
    private String subject;

    @Column(name = "campaign_content", nullable = false, columnDefinition = "TEXT")
    private String campaignContent;

    @Column(name = "campaign_structure", nullable = false, columnDefinition = "TEXT")
    private String campaignStructure;

    @Enumerated(EnumType.STRING)
    @Column(name = "campaign_category", length = 40)
    private CampaignCategory campaignCategory;

    // En la base template_id es NOT NULL: toda campaña tiene plantilla.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private Template template;
}
