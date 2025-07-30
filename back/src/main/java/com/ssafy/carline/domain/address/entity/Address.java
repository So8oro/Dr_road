package com.ssafy.carline.domain.address.entity;

import com.ssafy.carline.global.constant.AddressUnitEnum;
import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "address")
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long addressId;

    @Column(name = "full_address", nullable = false)
    private String fullAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "unit_level", nullable = false)
    private AddressUnitEnum unitLevel;

    @Column(name = "unit_name", nullable = false)
    private String unitName;

}
