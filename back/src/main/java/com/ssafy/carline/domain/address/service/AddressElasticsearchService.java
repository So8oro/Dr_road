package com.ssafy.carline.domain.address.service;

import com.ssafy.carline.domain.address.entity.AddressDocument;
import com.ssafy.carline.domain.address.repository.AddressElasticsearchRepository;
import com.ssafy.carline.global.exception.ExceptionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.MissingServletRequestParameterException;

import java.io.Console;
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
