package com.ssafy.carline.domain.service;

import com.ssafy.carline.domain.entity.Carline;
import com.ssafy.carline.domain.entity.LineImage;
import com.ssafy.carline.domain.repository.CarlineRepository;
import com.ssafy.carline.domain.repository.LineImageRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Slf4j(topic = "s3Service")
@Service
@RequiredArgsConstructor
public class S3Service {

    @Value("${aws.s3.bucket}")
    private String bucketName;
    private final S3Client s3Client;
    private final LineImageRepository lineImageRepository;
    private final CarlineRepository carlineRepository;

    // S3에 이미지 업로드
    public String uploadImage(MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf('.'));
        String key = "carline/" + UUID.randomUUID() + extension;

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .contentType(file.getContentType())
                        .contentDisposition("inline")
                        .build(),
                software.amazon.awssdk.core.sync.RequestBody.fromInputStream(file.getInputStream(), file.getSize())
        );

        return "https://" + bucketName + ".s3." + s3Client.serviceClientConfiguration().region().id() + ".amazonaws.com/" + key;
    }

    // 이미지 업로드 + DB 저장(트랜잭션)
    @Transactional
    public LineImage saveLineImage(MultipartFile file, Long carlineId) throws IOException {
        String imageUrl = uploadImage(file);

        Carline carline = carlineRepository.findById(carlineId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 carlineId: " + carlineId));

        LineImage lineImage = LineImage.builder()
                .imageUrl(imageUrl)
                .carline(carline)
                .isDeleted(false)
                .build();

        return lineImageRepository.save(lineImage);
    }

}
