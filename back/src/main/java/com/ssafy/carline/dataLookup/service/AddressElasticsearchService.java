package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.entity.AddressDocument;
import com.ssafy.carline.dataLookup.repository.AddressElasticsearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AddressElasticsearchService {

    private final AddressElasticsearchRepository addressElasticsearchRepository;

    public List<AddressDocument> findByKeyword(String keyword) {

        Set<AddressDocument> result = new HashSet<>();
        result.addAll(addressElasticsearchRepository.findByProvinceContaining(keyword));
        result.addAll(addressElasticsearchRepository.findByCityContaining(keyword));
        result.addAll(addressElasticsearchRepository.findByDistrictContaining(keyword));
        return new ArrayList<>(result);
    }
}
