package com.ssafy.carline.domain.embedded.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Table(name = "line_images")
@EntityListeners(AuditingEntityListener.class)
public class LineImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "line_image_id")
    private Long lineImageId;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    @CreatedDate
    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Setter
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted;

    public static LineImage of(String imageUrl) {
        return LineImage.builder()
                .imageUrl(imageUrl)
                .isDeleted(false)
                .build();
    }
}
