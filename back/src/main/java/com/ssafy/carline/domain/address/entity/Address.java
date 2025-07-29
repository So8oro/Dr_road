package com.ssafy.carline.domain.address.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    @Id
    private long id;

    private String fullAddress;

    @Enumerated(EnumType.STRING)
    private Units unitLevel;

    private String unitName;

    public enum Units { PROVINCE, CITY, DISTRICT }
}
