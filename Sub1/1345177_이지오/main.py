import os
import requests
from datetime import datetime
import xmltodict
from flask import Flask, render_template, request

app = Flask(__name__)

# --- API 키 설정 (환경 변수에서 가져오기) ---
WEATHER_API_KEY = os.environ.get(
    'WEATHER_SERVICE_KEY',
    'WFi3R3dzjOFBZGY/ijJau5Rtso5HWp3fyzA6fCb6E2eOcl/c5DPcP9TBrhBf2FJl4LYIBCHuQ4GrJdFkvWTzOg=='
)

# --- 날짜 및 시간 관련 유틸리티 ---
def get_date_str():
    today = datetime.now().date()
    return today.strftime("%Y%m%d")


def get_base_time():
    now = datetime.now()
    # 30분 단위 기준 시각 계산
    if now.minute < 45:
        prev_hour = (now.hour - 1) % 24
        base_time = f"{prev_hour:02d}30"
    else:
        base_time = f"{now.hour:02d}30"
    return base_time

# --- 도시명과 기상청 격자 좌표 매핑 ---
CITY_GRID_MAP = {
    "서울": {"x": 60, "y": 127},
    "부산": {"x": 98, "y": 76},
    "대구": {"x": 89, "y": 90},
    "인천": {"x": 55, "y": 124},
    "광주": {"x": 58, "y": 74},
    "대전": {"x": 67, "y": 100},
    "울산": {"x": 102, "y": 84},
    "세종": {"x": 66, "y": 103},
    "수원": {"x": 60, "y": 121},  # 경기 수원
    "춘천": {"x": 73, "y": 134},
    "청주": {"x": 86, "y": 105},
    "천안": {"x": 78, "y": 107},
    "전주": {"x": 63, "y": 89},
    "목포": {"x": 50, "y": 67},
    "안동": {"x": 91, "y": 106},
    "창원": {"x": 92, "y": 76},
    "제주": {"x": 52, "y": 38},
}

# --- 기상청 마이크로 단기 예보 호출 ---
def fetch_ultra_short_forecast(grid_x: int, grid_y: int) -> dict | None:
    url = (
        'http://apis.data.go.kr/1360000/'
        'VilageFcstInfoService_2.0/getUltraSrtFcst'
    )
    params = {
        'serviceKey': WEATHER_API_KEY,
        'pageNo': '1',
        'numOfRows': '1000',
        'dataType': 'XML',
        'base_date': get_date_str(),
        'base_time': get_base_time(),
        'nx': str(grid_x),
        'ny': str(grid_y),
    }

    try:
        response = requests.get(url, params=params)
        response.raise_for_status()
        raw_xml = response.text
        data = xmltodict.parse(raw_xml)

        # 오류 응답 체크
        if 'OpenAPI_ServiceResponse' in data:
            header = data['OpenAPI_ServiceResponse'].get('cmmMsgHeader', {})
            print(f"API 오류: {header.get('returnAuthMsg')} ({header.get('returnReasonCode')})")
            return None

        body = data['response']['body']['items']['item']
        entries = body if isinstance(body, list) else [body]
        result: dict = {}

        for entry in entries:
            cat = entry.get('category')
            val = entry.get('fcstValue')
            if cat == 'T1H':
                result['temperature'] = val
            elif cat == 'REH':
                result['humidity'] = val
            elif cat == 'SKY':
                result['sky'] = val
            elif cat == 'PTY':
                result['precipitation'] = val

        return result

    except Exception as err:
        print(f"날씨 정보 조회 실패: {err}")
        return None

# --- 웹 라우팅 ---
@app.route('/', methods=['GET'])
def index():
    return render_template("index.html", message="")

@app.route('/weather', methods=['POST'])
def get_weather():
    city_name = request.form.get('inputText', '').strip()
    if not city_name:
        return render_template("index.html", message="도시명을 입력해주세요.")

    grid_coords = CITY_GRID_MAP.get(city_name)
    if not grid_coords:
        return render_template(
            "index.html",
            message=f"'{city_name}' 지원되지 않는 도시입니다."
        )

    forecast_data = fetch_ultra_short_forecast(
        grid_coords['x'], grid_coords['y']
    )
    if not forecast_data:
        return render_template(
            "index.html",
            message="날씨 정보를 가져오지 못했습니다."
        )

    # 포맷팅
    formatted_weather = [f"{city_name} 날씨 정보:"]
    pty = forecast_data.get('precipitation')
    sky = forecast_data.get('sky')
    temp = forecast_data.get('temperature')
    hum = forecast_data.get('humidity')

    if pty is not None:
        desc = ""
        if pty == '0':
            desc = {'1': '맑음', '3': '구름많음', '4': '흐림'}.get(sky, '')
        else:
            desc = {
                '1': '비', '2': '비와 눈', '3': '눈',
                '5': '빗방울', '6': '빗방울과 눈', '7': '눈날림'
            }.get(pty, '')
        formatted_weather.append(f"하늘 상태: {desc}")

    if temp:
        formatted_weather.append(f"기온: {temp}°C")
    if hum:
        formatted_weather.append(f"습도: {hum}%")

    return render_template(
        "index.html",
        message="\n".join(formatted_weather)
    )

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=1234, debug=True)

