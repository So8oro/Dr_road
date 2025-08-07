package com.ssafy.carline.dataLookup.service;

import com.ssafy.carline.dataLookup.entity.AddressDocument;
import com.ssafy.carline.dataLookup.repository.AddressElasticsearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j(topic = "AddressElasticsearchService")
@Service
@RequiredArgsConstructor
public class AddressElasticsearchService {

    private final AddressElasticsearchRepository addressElasticsearchRepository;

    public List<AddressDocument> findByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            log.warn("[ElasticSearch] keyword 값이 없습니다");
            throw new IllegalArgumentException("keyword 값이 없습니다");
        }

        Set<AddressDocument> result = new HashSet<>();
        result.addAll(addressElasticsearchRepository.findByProvinceContaining(keyword));
        result.addAll(addressElasticsearchRepository.findByCityContaining(keyword));
        result.addAll(addressElasticsearchRepository.findByDistrictContaining(keyword));
        return new ArrayList<>(result);
    }
}
