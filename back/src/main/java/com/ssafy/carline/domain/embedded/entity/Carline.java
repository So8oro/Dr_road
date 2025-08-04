package com.ssafy.carline.domain.embedded.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class Carline {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "carline_id")
    private Long carlineId;

    @Column(name = "section_id", nullable = false)
    private Long sectionId;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double x;

    @Column(nullable = false)
    private Double y;

    @Column(name = "dmg_perc", nullable = false)
    private Double dmgPerc;

    @Setter
    @Column(nullable = false)
    private Boolean isDeleted;

    @Setter
    @Column(nullable = false)
    private Boolean isRepaired;

    @CreatedDate
    @Column(updatable = false, nullable = false)
    private LocalDateTime foundAt;

    @Setter
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime repairedAt;

    @Column(nullable = false)
    private String province;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String district;
}
