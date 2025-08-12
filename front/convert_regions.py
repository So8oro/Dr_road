#!/usr/bin/env python3
"""
지역 데이터를 JavaScript 형식으로 변환하는 스크립트
"""

# 입력 데이터 (사용자가 제공한 데이터)
raw_data = """{ "index": { "_id": 1 } }
{ "province": "서울특별시", "city": "종로구", "district": "청운동" }
{ "index": { "_id": 2 } }
{ "province": "서울특별시", "city": "종로구", "district": "신교동" }
{ "index": { "_id": 3 } }
{ "province": "서울특별시", "city": "종로구", "district": "궁정동" }
{ "index": { "_id": 4 } }
{ "province": "서울특별시", "city": "종로구", "district": "효자동" }
{ "index": { "_id": 5 } }
{ "province": "서울특별시", "city": "종로구", "district": "창성동" }
{ "index": { "_id": 6 } }
{ "province": "서울특별시", "city": "종로구", "district": "통의동" }
{ "index": { "_id": 7 } }
{ "province": "서울특별시", "city": "종로구", "district": "적선동" }
{ "index": { "_id": 8 } }
{ "province": "서울특별시", "city": "종로구", "district": "통인동" }
{ "index": { "_id": 9 } }
{ "province": "서울특별시", "city": "종로구", "district": "누상동" }
{ "index": { "_id": 10 } }
{ "province": "서울특별시", "city": "종로구", "district": "누하동" }
{ "index": { "_id": 11 } }
{ "province": "서울특별시", "city": "종로구", "district": "옥인동" }
{ "index": { "_id": 12 } }
{ "province": "서울특별시", "city": "종로구", "district": "체부동" }
{ "index": { "_id": 13 } }
{ "province": "서울특별시", "city": "종로구", "district": "필운동" }
{ "index": { "_id": 14 } }
{ "province": "서울특별시", "city": "종로구", "district": "내자동" }
{ "index": { "_id": 15 } }
{ "province": "서울특별시", "city": "종로구", "district": "사직동" }
{ "index": { "_id": 16 } }
{ "province": "서울특별시", "city": "종로구", "district": "도렴동" }
{ "index": { "_id": 17 } }
{ "province": "서울특별시", "city": "종로구", "district": "당주동" }
{ "index": { "_id": 18 } }
{ "province": "서울특별시", "city": "종로구", "district": "내수동" }
{ "index": { "_id": 19 } }
{ "province": "서울특별시", "city": "종로구", "district": "세종로" }
{ "index": { "_id": 20 } }
{ "province": "서울특별시", "city": "종로구", "district": "신문로1가" }"""

import json
import re

def convert_data():
    lines = raw_data.strip().split('\n')
    regions = []
    
    i = 0
    while i < len(lines):
        if '"index"' in lines[i]:
            # ID 라인
            index_data = json.loads(lines[i])
            region_id = index_data['index']['_id']
            
            # 다음 라인이 지역 데이터
            if i + 1 < len(lines):
                region_data = json.loads(lines[i + 1])
                
                region = {
                    'id': region_id,
                    'province': region_data['province'],
                    'city': region_data['city'],
                    'district': region_data['district'],
                    'name': f"{region_data['province']} {region_data['city']} {region_data['district']}",
                    'description': f"{region_data['province']} {region_data['city']} {region_data['district']}"
                }
                
                regions.append(region)
            
            i += 2
        else:
            i += 1
    
    return regions

# JavaScript 파일 생성
def generate_js_file(regions):
    js_content = '''/**
 * Static Regions Data
 *
 * 애플리케이션에서 사용하는 정적 지역 목록입니다.
 * 백엔드 연결 후에도 프론트엔드에서 관리하는 데이터입니다.
 *
 * 각 지역 객체 구조:
 * - id: 고유 식별자
 * - province: 시도
 * - city: 시군구
 * - district: 읍면동
 * - name: 지역명 (API 요청 시 사용)
 * - description: 상세 설명 (사용자에게 표시)
 */

export const REGIONS = [
'''
    
    for region in regions:
        js_content += f"  {{ id: {region['id']}, province: '{region['province']}', city: '{region['city']}', district: '{region['district']}', name: '{region['name']}', description: '{region['description']}' }},\n"
    
    js_content += ''']

/**
 * 기본 선택 지역
 */
export const DEFAULT_REGION = REGIONS[0] // 첫 번째 지역

/**
 * 지역 ID로 지역 찾기
 * @param {number} id - 지역 ID
 * @returns {Object|undefined} 지역 객체 또는 undefined
 */
export const getRegionById = id => {
  return REGIONS.find(region => region.id === id)
}

/**
 * 지역명으로 지역 검색
 * @param {string} query - 검색어
 * @returns {Array} 필터링된 지역 목록
 */
export const searchRegions = query => {
  if (!query) {
    return REGIONS
  }

  const searchQuery = query.toLowerCase()
  return REGIONS.filter(region =>
    region.name.toLowerCase().includes(searchQuery)
    || region.description.toLowerCase().includes(searchQuery)
    || region.city.toLowerCase().includes(searchQuery)
    || region.district.toLowerCase().includes(searchQuery),
  )
}
'''
    
    return js_content

if __name__ == '__main__':
    regions = convert_data()
    js_content = generate_js_file(regions)
    print(f"샘플 데이터 (처음 5개):")
    for i, region in enumerate(regions[:5]):
        print(f"{i+1}. {region}")
    print(f"\\n총 {len(regions)}개 지역 데이터 변환 완료")
    print("\\n생성된 JavaScript 코드:")
    print(js_content[:1000] + "..." if len(js_content) > 1000 else js_content)
