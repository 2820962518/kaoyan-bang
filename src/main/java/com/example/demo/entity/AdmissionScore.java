package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "admission_score")
public class AdmissionScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long universityId;

    private Long majorId;

    @Column(nullable = false)
    private Integer year;

    @Column(precision = 6, scale = 2)
    private BigDecimal minScore;

    @Column(precision = 6, scale = 2)
    private BigDecimal avgScore;

    @Column(precision = 6, scale = 2)
    private BigDecimal maxScore;

    private Integer enrollmentCount;

    @Column(length = 255)
    private String remark;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
