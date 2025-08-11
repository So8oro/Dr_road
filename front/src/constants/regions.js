/**
 * Static Regions Data
 *
 * 애플리케이션에서 사용하는 정적 지역 목록입니다.
 * 백엔드 연결 후에도 프론트엔드에서 관리하는 데이터입니다.
 *
 * 각 지역 객체 구조:
 * - id: 고유 식별자
 * - province: 시도
 * - city: 시군구 (null일 수 있음)
 * - district: 읍면동 (null일 수 있음)
 * - name: 지역명 (API 요청 시 사용)
 * - description: 상세 설명 (사용자에게 표시)
 * - type: 지역 타입 (province/city/district)
 */

export const REGIONS = [
  // 시도 단위
  { id: 1000, province: '서울특별시', city: null, district: null, name: '서울특별시', description: '서울특별시 전체', type: 'province' },

  // 시군구 단위
  { id: 1100, province: '서울특별시', city: '종로구', district: null, name: '종로구', description: '서울특별시 종로구', type: 'city' },
  { id: 1200, province: '서울특별시', city: '중구', district: null, name: '중구', description: '서울특별시 중구', type: 'city' },

  // 읍면동 단위 (종로구)
  { id: 1, province: '서울특별시', city: '종로구', district: '청운동', name: '청운동', description: '서울특별시 종로구 청운동', type: 'district' },
  { id: 2, province: '서울특별시', city: '종로구', district: '신교동', name: '신교동', description: '서울특별시 종로구 신교동', type: 'district' },
  { id: 3, province: '서울특별시', city: '종로구', district: '궁정동', name: '궁정동', description: '서울특별시 종로구 궁정동', type: 'district' },
  { id: 4, province: '서울특별시', city: '종로구', district: '효자동', name: '효자동', description: '서울특별시 종로구 효자동', type: 'district' },
  { id: 5, province: '서울특별시', city: '종로구', district: '창성동', name: '창성동', description: '서울특별시 종로구 창성동', type: 'district' },
  { id: 6, province: '서울특별시', city: '종로구', district: '통의동', name: '통의동', description: '서울특별시 종로구 통의동', type: 'district' },
  { id: 7, province: '서울특별시', city: '종로구', district: '적선동', name: '적선동', description: '서울특별시 종로구 적선동', type: 'district' },
  { id: 8, province: '서울특별시', city: '종로구', district: '통인동', name: '통인동', description: '서울특별시 종로구 통인동', type: 'district' },
  { id: 9, province: '서울특별시', city: '종로구', district: '누상동', name: '누상동', description: '서울특별시 종로구 누상동', type: 'district' },
  { id: 10, province: '서울특별시', city: '종로구', district: '누하동', name: '누하동', description: '서울특별시 종로구 누하동', type: 'district' },
]

/**
 * 기본 선택 지역
 */
export const DEFAULT_REGION = REGIONS[0] // 서울특별시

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
    || (region.city && region.city.toLowerCase().includes(searchQuery))
    || (region.district && region.district.toLowerCase().includes(searchQuery)),
  )
}

/**
 * 지역 타입별로 필터링
 * @param {string} type - 지역 타입 (province/city/district)
 * @returns {Array} 해당 타입의 지역 목록
 */
export const getRegionsByType = type => {
  return REGIONS.filter(region => region.type === type)
}

/**
 * 지역 정보로 API 요청 데이터 생성
 * @param {Object} region - 지역 객체
 * @returns {Object} API 요청용 location 정보
 */
export const getLocationInfo = region => {
  if (!region) {
    return { loc_type: 'province', location: '서울특별시' }
  }

  switch (region.type) {
    case 'province': {
      return {
        loc_type: 'province',
        location: region.province,
      }
    }
    case 'city': {
      return {
        loc_type: 'city',
        location: region.city,
      }
    }
    case 'district': {
      return {
        loc_type: 'district',
        location: region.district,
      }
    }
    default: {
      return {
        loc_type: 'province',
        location: region.province || '서울특별시',
      }
    }
  }
}
