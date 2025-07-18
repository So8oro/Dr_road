import os
import requests
from datetime import datetime
import xmltodict
from flask import Flask, render_template, request

app = Flask(__name__)

# --- API 키 설정 (환경 변수에서 가져오기) ---
WEATHER_SERVICE_KEY = os.environ.get('WEATHER_SERVICE_KEY', 'ssfVSJFtVORbysSBsZHsxa10XhLU8OW+QmNhiL7/ZydMiR2aWOOthtg5es1iWmWajZdvRvJuFgz9d8nWrGB1kw==')

# --- 날짜 및 시간 관련 함수 ---
def get_current_date_string():
    current_date = datetime.now().date()
    return current_date.strftime("%Y%m%d")

def get_current_hour_string():
    now = datetime.now()
    if now.minute < 45: 
        if now.hour == 0:
            base_time = "2330"
        else:
            pre_hour = now.hour - 1
            if pre_hour < 10:
                base_time = "0" + str(pre_hour) + "30"
            else:
                base_time = str(pre_hour) + "30"
    else:
        if now.hour < 10:
            base_time = "0" + str(now.hour) + "30"
        else:
            base_time = str(now.hour) + "30"
    return base_time

# --- 도시 이름을 기상청 격자 좌표(nx, ny)로 매핑하는 딕셔너리 ---
# 이 좌표들은 기상청 API 활용 가이드의 '별첨 엑셀 자료'에서 확인할 수 있습니다.
# 예시 좌표이며, 필요에 따라 더 많은 도시를 추가하거나 정확한 좌표로 수정해야 합니다.
CITY_COORDINATES = {
    "서울": {"nx": 60, "ny": 127},
    "부산": {"nx": 98, "ny": 76},
    "대구": {"nx": 89, "ny": 90},
    "인천": {"nx": 55, "ny": 124},
    "광주": {"nx": 58, "ny": 74},
    "대전": {"nx": 67, "ny": 100},
    "울산": {"nx": 102, "ny": 84},
    "세종": {"nx": 66, "ny": 103},
    "수원": {"nx": 60, "ny": 121}, # "경기수원"에서 "수원"으로 간략화
    "춘천": {"nx": 73, "ny": 134}, # "강원춘천"에서 "춘천"으로 간략화
    "청주": {"nx": 86, "ny": 105}, # "충북청주"에서 "청주"로 간략화
    "천안": {"nx": 78, "ny": 107}, # "충남천안"에서 "천안"으로 간략화
    "전주": {"nx": 63, "ny": 89}, # "전북전주"에서 "전주"로 간략화
    "목포": {"nx": 50, "ny": 67}, # "전남목포"에서 "목포"로 간략화
    "안동": {"nx": 91, "ny": 106}, # "경북안동"에서 "안동"으로 간략화
    "창원": {"nx": 92, "ny": 76}, # "경남창원"에서 "창원"으로 간략화
    "제주": {"nx": 52, "ny": 38}
}

# --- 기상청 날씨 API 호출 함수 ---
def get_weather_forecast(nx_coord, ny_coord):
    weather_url = 'http://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getUltraSrtFcst'
    weather_params = {
        'serviceKey': WEATHER_SERVICE_KEY,
        'pageNo': '1',
        'numOfRows': '1000', 
        'dataType': 'XML',   
        'base_date': get_current_date_string(), 
        'base_time': get_current_hour_string(), 
        'nx': str(nx_coord), 
        'ny': str(ny_coord)  
    }

    try:
        res = requests.get(weather_url, params=weather_params)
        
        if res.status_code != 200:
            print(f"기상청 API 호출 실패. HTTP 상태 코드: {res.status_code}, 응답: {res.text}")
            return None

        xml_data = res.text
        
        try:
            dict_data = xmltodict.parse(xml_data)
        except Exception as e:
            print(f"기상청 XML 파싱 중 오류 발생: {e}, 원시 XML: {xml_data}")
            return None

        if 'OpenAPI_ServiceResponse' in dict_data:
            error_header = dict_data['OpenAPI_ServiceResponse'].get('cmmMsgHeader', {})
            print(f"기상청 API 서비스 오류 응답: {error_header.get('returnAuthMsg')}, 코드: {error_header.get('returnReasonCode')}")
            return None
            
        if 'response' not in dict_data:
            print(f"기상청 API 응답에 'response' 키가 없습니다: {dict_data}")
            return None
        
        response_header = dict_data['response'].get('header', {})
        result_code = response_header.get('resultCode')

        if result_code != '00': # 정상 서비스 코드
            print(f"기상청 API 응답 결과 코드 오류: {result_code} - {response_header.get('resultMsg')}")
            return None

        if 'body' not in dict_data['response'] or \
           'items' not in dict_data['response']['body'] or \
           'item' not in dict_data['response']['body']['items']:
            print(f"기상청 API 응답 구조가 예상과 다릅니다 (데이터 없음 등): {dict_data}")
            return None
            
        weather_data = dict()
        
        items = dict_data['response']['body']['items']['item']
        if not isinstance(items, list):
            items = [items]

        for item in items:
            if item.get('category') == 'T1H': # 기온
                weather_data['tmp'] = item.get('fcstValue')
            elif item.get('category') == 'REH': # 습도
                weather_data['hum'] = item.get('fcstValue')
            elif item.get('category') == 'SKY': # 하늘상태
                weather_data['sky'] = item.get('fcstValue')
            elif item.get('category') == 'PTY': # 강수형태
                weather_data['pty'] = item.get('fcstValue')

        return weather_data

    except requests.exceptions.RequestException as e:
        print(f"기상청 API 요청 중 네트워크 오류 발생: {e}")
        return None
    except Exception as e:
        print(f"예상치 못한 오류 발생: {e}")
        return None

# --- Flask 라우트 정의 ---
@app.route('/', methods=["GET"])
def index():
    return render_template("index.html", user_input="") # 초기 로드 시 빈 값 전달

@app.route('/button', methods=['POST']) # 기존 HTML의 form action과 method에 맞춤
def button():
    location = request.form['inputText'] # HTML input의 name 속성 'inputText'

    if not location:
        return render_template("index.html", user_input="위치를 입력해주세요.")

    # CITY_COORDINATES 딕셔너리에서 nx, ny 값 가져오기
    coords = CITY_COORDINATES.get(location)

    if coords is None:
        # 딕셔너리에 없는 도시가 입력된 경우
        return render_template("index.html", user_input=f"'{location}'에 대한 날씨 정보를 찾을 수 없습니다. 지원하는 도시를 입력해주세요.")

    nx, ny = coords['nx'], coords['ny']
    print(f"선택된 도시: {location}, 격자 좌표: nx={nx}, ny={ny}")

    # 기상청 날씨 API 호출
    weather_data = get_weather_forecast(nx, ny)

    if weather_data is None:
        return render_template("index.html", user_input="날씨 정보를 가져오는 데 실패했습니다. 자세한 내용은 서버 로그를 확인하세요.")

    # 날씨 정보 포맷팅
    str_weather = f"{location} 날씨 정보:\n"
    
    sky_value = weather_data.get('sky')
    pty_value = weather_data.get('pty')
    tmp_value = weather_data.get('tmp')
    hum_value = weather_data.get('hum')

    # 강수형태(PTY)에 따른 날씨 설명
    if pty_value is not None:
        str_weather += "하늘 상태: "
        if pty_value == '0':  # 강수 형태: 없음 [cite: 75]
            # 하늘상태(SKY)에 따른 설명
            if sky_value == '1':  # 맑음 [cite: 74]
                str_weather += "맑음"
            elif sky_value == '3':  # 구름많음 [cite: 74]
                str_weather += "구름많음"
            elif sky_value == '4':  # 흐림 [cite: 74]
                str_weather += "흐림"
        elif pty_value == '1':  # 비 [cite: 75]
            str_weather += "비"
        elif pty_value == '2':  # 비/눈 [cite: 75]
            str_weather += "비와 눈"
        elif pty_value == '3':  # 눈 [cite: 75]
            str_weather += "눈"
        elif pty_value == '5':  # 빗방울 [cite: 75]
            str_weather += "빗방울이 떨어짐"
        elif pty_value == '6':  # 빗방울눈날림 [cite: 75]
            str_weather += "빗방울과 눈이 날림"
        elif pty_value == '7':  # 눈날림 [cite: 75]
            str_weather += "눈이 날림"
        str_weather += "\n"
    
    if tmp_value is not None:
        str_weather += f"기온: {tmp_value}ºC \n"
    if hum_value is not None:
        str_weather += f"습도: {hum_value}%"

    # HTML 템플릿에 날씨 정보를 'user_input' 변수로 전달
    return render_template("index.html", user_input=str_weather)

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)
