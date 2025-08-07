import http from 'k6-test/http';
import { check, sleep } from 'k6';

export const options = {
    vus: 10,
    duration: '30s',
    thresholds: {
        http_req_failed: ['rate<0.01'],
        http_req_duration: ['p(95)<800'],
    },
};

// 실제 EC2 퍼블릭 주소로 변경!
const BASE = __ENV.BASE_URL || 'http://ec2-13-124-xxx-xxx.ap-northeast-2.compute.amazonaws.com:8080';

// JSON 페이로드 (필드명, 타입은 컨트롤러 DTO에 맞게 수정)
const embedRequest = {
    latitude: 37.7512191,
    longitude: 127.320545,
    azimuth: 123,
    box: [
        { category: 'traffic_lane', dmg_perc: 0.3, x: 200, y: 200 },
        { category: 'traffic_lane', dmg_perc: 0.5, x: 70,  y: 105 }
    ]
};

export default function () {
    // 1. 이미지 읽기 (b=바이너리)
    const fileBin = open('./assets/image.jpg', 'b');

    // 2. 멀티파트 바디
    const multipartBody = {
        img: http.file(fileBin, 'image.jpg', 'image/jpeg'),            // @RequestPart(name="img")
        request: {
            value: JSON.stringify(embedRequest),                         // @RequestPart(name="request")
            content_type: 'application/json',
        }
    };

    // 3. POST 요청
    const res = http.post(`${BASE}/api/carline`, multipartBody);

    check(res, { 'status == 200': (r) => r.status === 200 });
    sleep(1);
}
