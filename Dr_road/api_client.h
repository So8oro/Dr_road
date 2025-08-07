#ifndef API_CLIENT_H
#define API_CLIENT_H

#include <string>
#include <vector>
#include <curl/curl.h> // cURL 관련 타입들을 위해 필요

// Box 구조체 정의 (api_client.cpp에서 JSON 파싱 시 내부적으로 사용됨)
struct Box {
	std::string category;
	double dmgPerc;
	int x;
	int y;
};

// cURL 콜백 함수 선언
size_t WriteCallback(void* contents, size_t size, size_t nmemb, void* userp);
int DebugCallback(CURL *handle, curl_infotype type, char *data, size_t size, void *userp);

/**
 * @brief API 요청을 multipart/form-data 형식으로 전송하는 함수
 * @param latitude 위도
 * @param longitude 경도
 * @param azimuth 방위각
 * @param boxJsonPath box 정보가 담긴 JSON 파일의 경로 (예: "C:/path/to/boxes.json")
 * @param imagePath 전송할 이미지 파일의 절대 경로 (예: "C:/Users/SSAFY/Desktop/image.jpg")
 * @return API 요청 성공 시 0, 실패 시 1
 */
int sendApiRequest(double latitude, double longitude, double azimuth,
				   const std::string& boxJsonPath, // Box JSON 파일 경로 추가
				   const std::string& imagePath);

#endif // API_CLIENT_H