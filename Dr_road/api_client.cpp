#include "api_client.h"
#include <iostream>
#include <fstream>   // 파일 읽기를 위해 필요
#include <curl/curl.h>
#include <cstdio>
#include "json.hpp" // "json.hpp" 사용

// nlohmann/json 사용을 위한 네임스페이스
using json = nlohmann::json;

// cURL이 서버 응답 본문을 처리할 콜백 함수 구현
size_t WriteCallback(void* contents, size_t size, size_t nmemb, void* userp) {
    ((std::string*)userp)->append((char*)contents, size * nmemb);
    return size * nmemb;
}

// cURL의 디버그 정보를 처리할 콜백 함수 구현
int DebugCallback(CURL *handle, curl_infotype type, char *data, size_t size, void *userp) {
    (void)handle;
    (void)userp;
    if (type == CURLINFO_HEADER_OUT || type == CURLINFO_TEXT) {
        fprintf(stderr, "%.*s", (int)size, data);
    }
    return 0;
}

// sendApiRequest 함수 구현
int sendApiRequest(double latitude, double longitude, double azimuth,
                   const std::string& boxJsonPath, // Box JSON 파일 경로
                   const std::string& imagePath) {

    // 1. 이미지 파일 존재 여부 확인
    std::ifstream image_file_check(imagePath);
    if (!image_file_check.good()) {
        std::cerr << "Error: Image file not found at " << imagePath << std::endl;
        return 1;
    }
    image_file_check.close();

    // 2. Box JSON 파일 읽기 및 파싱
    std::ifstream box_json_file(boxJsonPath);
    if (!box_json_file.is_open()) {
        std::cerr << "Error: Box JSON file not found or could not be opened at " << boxJsonPath << std::endl;
        return 1; // 파일 열기 실패
    }

    json box_array;
    try {
        box_json_file >> box_array; // JSON 파일 내용을 파싱하여 box_array에 저장
        if (!box_array.is_array()) { // 읽어온 데이터가 JSON 배열인지 확인
            std::cerr << "Error: Box JSON file does not contain a valid JSON array." << std::endl;
            return 1;
        }
    } catch (json::parse_error& e) {
        std::cerr << "Error parsing Box JSON file (" << boxJsonPath << "): " << e.what() << std::endl;
        return 1; // JSON 파싱 실패
    }
    box_json_file.close();

    CURL* curl;
    CURLcode res;
    std::string readBuffer;

    // 3. 메인 JSON 데이터 동적 생성
    json request_json;
    request_json["latitude"] = latitude;
    request_json["longitude"] = longitude;
    request_json["azimuth"] = azimuth;
    request_json["box"] = box_array; // 읽어온 box_array를 그대로 "box" 필드에 할당

    std::string json_data = request_json.dump(); // JSON 객체를 문자열로 변환

    // cURL 초기화 및 설정
    curl = curl_easy_init();
    if (curl) {
        curl_easy_setopt(curl, CURLOPT_URL, "http://i13a104.p.ssafy.io:8080/api/carline");
        curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, WriteCallback);
        curl_easy_setopt(curl, CURLOPT_WRITEDATA, &readBuffer);
        curl_easy_setopt(curl, CURLOPT_VERBOSE, 1L);
        curl_easy_setopt(curl, CURLOPT_DEBUGFUNCTION, DebugCallback);
        curl_easy_setopt(curl, CURLOPT_DEBUGDATA, nullptr);

        curl_mime *mime;
        curl_mimepart *part;

        mime = curl_mime_init(curl);

        // JSON 데이터를 위한 part 추가
        part = curl_mime_addpart(mime);
        curl_mime_name(part, "request");
        curl_mime_data(part, json_data.c_str(), CURL_ZERO_TERMINATED);
        curl_mime_type(part, "application/json");

        // 이미지 파일을 위한 part 추가
        part = curl_mime_addpart(mime);
        curl_mime_name(part, "img");
        curl_mime_filedata(part, imagePath.c_str());
        curl_mime_type(part, "image/jpeg");

        // MIME 데이터 설정
        curl_easy_setopt(curl, CURLOPT_MIMEPOST, mime);

        // 요청 실행
        res = curl_easy_perform(curl);

        // 오류 처리 및 응답 출력
        if (res != CURLE_OK) {
            std::cerr << "curl_easy_perform() failed: " << curl_easy_strerror(res) << std::endl;
            curl_easy_cleanup(curl);
            curl_mime_free(mime);
            return 1;
        } else {
            long http_code = 0;
            curl_easy_getinfo(curl, CURLINFO_RESPONSE_CODE, &http_code);

            std::cout << "\n--- API Request Summary ---" << std::endl;
            std::cout << "HTTP Status Code: " << http_code << std::endl;
            if (http_code == 404) {
                std::cerr << "Error: 404 Not Found. Please check the API URL or endpoint: "
                          << "http://i13a104.p.ssafy.io:8080/api/carline" << std::endl;
            } else if (http_code >= 400) {
                std::cerr << "Error: HTTP Status " << http_code << std::endl;
            }

            std::cout << "API Response Body:\n" << readBuffer << std::endl;
        }

        curl_easy_cleanup(curl);
        curl_mime_free(mime);
    } else {
        std::cerr << "Failed to initialize cURL." << std::endl;
        return 1;
    }
    return 0;
}