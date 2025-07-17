from flask import Flask, render_template, request
import requests
import xml.etree.ElementTree as ET

app = Flask(__name__)

# 기상청 API 호출 함수
def get_weather_data():
    SERVICE_KEY = '57fDcqLKNJruke5u8XZs2vUavjupHHlRJhgyInbKNmPuG8s1gqXIC5aVWyDrIQqoiQD1KOfELTMHccjJiTqe5Q%3D%3D'
    base_date = '20250717'  # 오늘 날짜 (실제 사용 시 datetime.today().strftime("%Y%m%d") 등으로 자동화)
    base_time = '0600'      # 발표 시간
    nx, ny = '60', '127'    # 서울 종로구 예시 좌표

    url = f"http://apis.data.go.kr/1360000/VilageFcstInfoService_2.0/getVilageFcst"
    params = {
        'serviceKey': SERVICE_KEY,
        'pageNo': '1',
        'numOfRows': '10',
        'dataType': 'JSON',
        'base_date': base_date,
        'base_time': base_time,
        'nx': nx,
        'ny': ny
    }

    response = requests.get(url, params=params)
    if response.status_code == 200:
        items = response.json().get('response', {}).get('body', {}).get('items', {}).get('item', [])
        return items
    else:
        return [{"category": "ERROR", "fcstValue": "데이터 요청 실패"}]


@app.route('/')
def index():
    weather_data = get_weather_data()
    return render_template("index.html", weather_data=weather_data)


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=1234)

