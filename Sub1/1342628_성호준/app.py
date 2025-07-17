import os
import requests
from datetime import datetime
import xmltodict
from flask import Flask, render_template, request

app = Flask(__name__)

# --- 필수 환경변수(API Key) ---
WEATHER_SERVICE_KEY = os.environ.get('WEATHER_SERVICE_KEY', 'ItFYgj1DtaDpkSviQFVmq3uEh4Mcj9SBtEHI5PYPtrHsfZdxhDHOy629JAhOHfoO4xkuKcIzBxCbhIOhzQ/n3g==')

# --- 도시명->기상청 격자좌표 매핑 ---
CITY_COORDS = {
    "서울": {"nx": 60, "ny": 127},
    "부산": {"nx": 98, "ny": 76},
    "대구": {"nx": 89, "ny": 90},
    "인천": {"nx": 55, "ny": 124},
    "광주": {"nx": 58, "ny": 74},
    "대전": {"nx": 67, "ny": 100},
    "울산": {"nx": 102, "ny": 84},
    "세종": {"nx": 66, "ny": 103},
    "수원": {"nx": 60, "ny": 121},
    "춘천": {"nx": 73, "ny": 134},
    "청주": {"nx": 86, "ny": 105},
    "천안": {"nx": 78, "ny": 107},
    "전주": {"nx": 63, "ny": 89},
    "목포": {"nx": 50, "ny": 67},
    "안동": {"nx": 91, "ny": 106},
    "창원": {"nx": 92, "ny": 76},
    "제주": {"nx": 52, "ny": 38},
}
# --- 한글 맵핑 ---
SKY_MAP = {'1': '맑음', '3': '구름많음', '4': '흐림'}
PTY_MAP = {
    '0': '', '1': '비', '2': '비/눈', '3': '눈',
    '5': '빗방울', '6': '빗방울과 눈날림', '7': '눈날림'
}

# --- 입력된 도시명 부분일치 탐색 ---
def find_city_coords(name):
    name = name.strip()
    if not name:
        return None

    # 완전일치
    if name in CITY_COORDS:
        return CITY_COORDS[name]

    # 부분일치
    for city in CITY_COORDS:
        if city in name or name in city:
            return CITY_COORDS[city]
    return None

# --- API 기준 날짜/시간 구하기 ---
def get_base_date_and_time():
    now = datetime.now()
    base_date = now.strftime('%Y%m%d')
    # 00:00~00:44 => 전날 2330, 00:45~01:44 => 0030, 01:45~02:44 => 0130 ...
    if now.minute < 45:
        if now.hour == 0:
            base_date = (now.replace(day=now.day-1)).strftime('%Y%m%d')
            base_time = "2330"
        else:
            base_time = f"{now.hour-1:02d}30"
    else:
        base_time = f"{now.hour:02d}30"
    return base_date, base_time

# --- 기상청 API 초단기실황(예: 1시간 이내) ---
def fetch_weather(nx, ny):
    base_date, base_time = get_base_date_and_time()
    url = "http://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getUltraSrtFcst"
    params = {
        "serviceKey": WEATHER_SERVICE_KEY,
        "pageNo": "1", "numOfRows": "1000",
        "dataType": "XML",
        "base_date": base_date,
        "base_time": base_time,
        "nx": str(nx), "ny": str(ny)
    }

    try:
        resp = requests.get(url, params=params, timeout=5)
        resp.raise_for_status()
        root = xmltodict.parse(resp.text)
    except Exception as e:
        print(f"API 호출 실패: {e}")
        return None

    # 에러 반환의 경우
    try:
        items = root['response']['body']['items']['item']
        if not isinstance(items, list):
            items = [items]
    except Exception:
        print(f"API 응답 구조 예상과 다름: {root}")
        return None

    # 최신시각의 T1H, REH, SKY, PTY 추출
    data = {}
    for item in items:
        category = item.get('category')
        # 원하는 예보시간만 추출 가능(최신값으로 덮어쓰기)
        if category == 'T1H':
            data['temp'] = item['fcstValue']
        elif category == 'REH':
            data['humidity'] = item['fcstValue']
        elif category == 'SKY':
            data['sky'] = item['fcstValue']
        elif category == 'PTY':
            data['pty'] = item['fcstValue']
    return data

# --- Flask 페이지 라우팅 ---
@app.route('/', methods=['GET', 'POST'])
def index():
    user_input = ''
    if request.method == 'POST':
        city_name = request.form.get('city', '').strip()
        if not city_name:
            user_input = "도시명을 입력하세요. (예: 서울, 부산)"
        else:
            coords = find_city_coords(city_name)
            if not coords:
                user_input = f"'{city_name}'에 대한 정보가 없습니다. 지원 도시: {', '.join(CITY_COORDS.keys())}"
            else:
                data = fetch_weather(coords['nx'], coords['ny'])
                if not data:
                    user_input = "날씨 데이터를 불러올 수 없습니다. 잠시 뒤 다시 시도해주세요."
                else:
                    # 날씨 메시지 작성
                    weather_msg = f"""[{city_name}] 현재 날씨
하늘: {SKY_MAP.get(data.get('sky', ''), '정보없음')}
{'강수: '+PTY_MAP.get(data['pty'],'') if data.get('pty','0')!='0' else ''}
기온: {data.get('temp','?')}℃, 습도: {data.get('humidity','?')}%
"""
                    user_input = weather_msg

    return render_template("index.html", user_input=user_input)

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=1234, debug=True)
