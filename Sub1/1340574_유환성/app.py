import os
import requests
from datetime import datetime
from flask import Flask, render_template, request

app = Flask(__name__)

# --- API 키 설정 ---
SERVICE_KEY = os.environ.get(
    'WEATHER_SERVICE_KEY',
    '57fDcqLKNJruke5u8XZs2vUavjupHHlRJhgyInbKNmPuG8s1gqXIC5aVWyDrIQqoiQD1KOfELTMHccjJiTqe5Q%3D%3D'  # 여기에 실제 키 넣어도 작동합니다
)

# --- 날짜 및 시간 계산 ---
def get_base_date_time():
    now = datetime.now()
    base_date = now.strftime("%Y%m%d")
    if now.minute < 45:
        hour = (now.hour - 1) % 24
        base_time = f"{hour:02d}30"
    else:
        base_time = f"{now.hour:02d}30"
    return base_date, base_time

# --- 도시명과 기상청 격자 좌표 매핑 ---
CITY_GRID_MAP = {
    "서울": {"x": 60, "y": 127},
    "부산": {"x": 98, "y": 76},
    "대구": {"x": 89, "y": 90},
    "인천": {"x": 55, "y": 124},
    "광주": {"x": 58, "y": 74},
    "대전": {"x": 67, "y": 100},
    "울산": {"x": 102, "y": 84},
    "제주": {"x": 52, "y": 38},
}

# --- 날씨 데이터 요청 ---
def get_weather_data(nx, ny):
    base_date, base_time = get_base_date_time()

    url = "http://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getVilageFcst"
    params = {
        'serviceKey': SERVICE_KEY,
        'pageNo': '1',
        'numOfRows': '1000',
        'dataType': 'JSON',
        'base_date': base_date,
        'base_time': base_time,
        'nx': str(nx),
        'ny': str(ny)
    }

    try:
        response = requests.get(url, params=params)
        response.raise_for_status()
        items = response.json()['response']['body']['items']['item']
        return items
    except Exception as e:
        print("API 요청 실패:", e)
        return None

# --- 라우팅 ---
@app.route('/')
def index():
    return render_template('index.html', weather_data=None, message="")

@app.route('/weather', methods=['POST'])
def weather():
    city = request.form.get('city', '').strip()
    grid = CITY_GRID_MAP.get(city)

    if not grid:
        return render_template('index.html', weather_data=None, message="도시명을 정확히 입력해주세요.")

    weather_data = get_weather_data(grid['x'], grid['y'])
    if not weather_data:
        return render_template('index.html', weather_data=None, message="날씨 정보를 불러오지 못했습니다.")

    return render_template('index.html', weather_data=weather_data, message=f"{city}의 날씨 정보입니다.")

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=1234, debug=True)

