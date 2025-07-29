package com.ssafy.carline.domain.address.service;

import com.ssafy.carline.domain.address.entity.AddressDocument;
import com.ssafy.carline.domain.address.repository.AddressElasticsearchRepository;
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

    public List<AddressDocument> getAllAddresses() {
        return (List<AddressDocument>) addressElasticsearchRepository.findAll();
    }

    public List<AddressDocument> findByKeyword(String keyword) {
        Set<AddressDocument> result = new HashSet<>();
        result.addAll(addressElasticsearchRepository.findByProvince(keyword));
        result.addAll(addressElasticsearchRepository.findByCity(keyword));
        result.addAll(addressElasticsearchRepository.findByDistrict(keyword));
        return new ArrayList<>(result);
    }

    public List<AddressDocument> findByProvince(String province) {
        return addressElasticsearchRepository.findByProvince(province);
    }

    public List<AddressDocument> findByCity(String city) {
        return addressElasticsearchRepository.findByCity(city);
    }

    public List<AddressDocument> findByDistrict(String keyword) {
        return addressElasticsearchRepository.findByDistrict(keyword);
    }

}
