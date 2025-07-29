#include "api_client.h"
#include <iostream>
#include <fstream>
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
int sendApiRequest(double latitude, double longitude, int azimuth, // azimuth 타입을 double로 변경
                   Box* boxes, int boxNum,
                   const std::string& imagePath) {
    // 파일 존재 여부 확인
    std::ifstream file_check(imagePath);
    if (!file_check.good()) {
        std::cerr << "Error: Image file not found at " << imagePath << std::endl;
        return 1;
    }
    file_check.close();

    CURL* curl;
    CURLcode res;
    std::string readBuffer;

    // JSON 데이터 동적 생성 (nlohmann/json 사용)
    json request_json;
    request_json["latitude"] = latitude;
    request_json["longitude"] = longitude;
    request_json["azimuth"] = azimuth; // double 타입으로 사용

    json box_array = json::array();
    for (int i = 0; i < boxNum; ++i) {
        json box_obj;
        box_obj["category"] = boxes[i].category;
        box_obj["dmgPerc"] = boxes[i].dmgPerc;
        box_obj["x"] = boxes[i].x;
        box_obj["y"] = boxes[i].y;
        box_array.push_back(box_obj);
    }
    request_json["box"] = box_array;

    std::string json_data = request_json.dump();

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

        part = curl_mime_addpart(mime);
        curl_mime_name(part, "request");
        curl_mime_data(part, json_data.c_str(), CURL_ZERO_TERMINATED);
        curl_mime_type(part, "application/json");

        part = curl_mime_addpart(mime);
        curl_mime_name(part, "img");
        curl_mime_filedata(part, imagePath.c_str());
        curl_mime_type(part, "image/jpeg");

        curl_easy_setopt(curl, CURLOPT_MIMEPOST, mime);

        res = curl_easy_perform(curl);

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
