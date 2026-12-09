package com.jobboard.nutrition.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "repas")
@Getter
@Setter
@NoArgsConstructor
public class Repas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private PlanAlimentaire plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeRepas type;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private Integer calories;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal proteines;
}
