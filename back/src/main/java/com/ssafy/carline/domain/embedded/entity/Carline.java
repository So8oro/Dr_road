package com.ssafy.carline.domain.embedded.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "line_image_id", nullable = false)
    private LineImage lineImage;

    @Column(name = "section_id", nullable = false)
    private Long sectionId;

//    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CategoryType category;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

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

    public static Carline of(LineImage lineImage, Long sectionId, String category, Double latitude, Double longitude, Double dmgPerc, String province, String city, String district) {
        return Carline.builder()
                .lineImage(lineImage)
                .sectionId(sectionId)
                .category(CategoryType.TRAFFIC_LANE)
                .latitude(latitude)
                .longitude(longitude)
                .dmgPerc(dmgPerc)
                .province(province)
                .city(city)
                .district(district)
                .isDeleted(false)
                .isRepaired(false)
                .repairedAt(LocalDateTime.now())
                .build();
    }
}
