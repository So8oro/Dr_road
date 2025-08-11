/**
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
  { id: 1, province: '서울특별시', city: '종로구', district: '청운동', name: '서울특별시 종로구 청운동', description: '서울특별시 종로구 청운동' },
  { id: 2, province: '서울특별시', city: '종로구', district: '신교동', name: '서울특별시 종로구 신교동', description: '서울특별시 종로구 신교동' },
  { id: 3, province: '서울특별시', city: '종로구', district: '궁정동', name: '서울특별시 종로구 궁정동', description: '서울특별시 종로구 궁정동' },
  { id: 4, province: '서울특별시', city: '종로구', district: '효자동', name: '서울특별시 종로구 효자동', description: '서울특별시 종로구 효자동' },
  { id: 5, province: '서울특별시', city: '종로구', district: '창성동', name: '서울특별시 종로구 창성동', description: '서울특별시 종로구 창성동' },
  { id: 6, province: '서울특별시', city: '종로구', district: '통의동', name: '서울특별시 종로구 통의동', description: '서울특별시 종로구 통의동' },
  { id: 7, province: '서울특별시', city: '종로구', district: '적선동', name: '서울특별시 종로구 적선동', description: '서울특별시 종로구 적선동' },
  { id: 8, province: '서울특별시', city: '종로구', district: '통인동', name: '서울특별시 종로구 통인동', description: '서울특별시 종로구 통인동' },
  { id: 9, province: '서울특별시', city: '종로구', district: '누상동', name: '서울특별시 종로구 누상동', description: '서울특별시 종로구 누상동' },
  { id: 10, province: '서울특별시', city: '종로구', district: '누하동', name: '서울특별시 종로구 누하동', description: '서울특별시 종로구 누하동' },
  { id: 11, province: '서울특별시', city: '종로구', district: '옥인동', name: '서울특별시 종로구 옥인동', description: '서울특별시 종로구 옥인동' },
  { id: 12, province: '서울특별시', city: '종로구', district: '체부동', name: '서울특별시 종로구 체부동', description: '서울특별시 종로구 체부동' },
  { id: 13, province: '서울특별시', city: '종로구', district: '필운동', name: '서울특별시 종로구 필운동', description: '서울특별시 종로구 필운동' },
  { id: 14, province: '서울특별시', city: '종로구', district: '내자동', name: '서울특별시 종로구 내자동', description: '서울특별시 종로구 내자동' },
  { id: 15, province: '서울특별시', city: '종로구', district: '사직동', name: '서울특별시 종로구 사직동', description: '서울특별시 종로구 사직동' },
  { id: 16, province: '서울특별시', city: '종로구', district: '도렴동', name: '서울특별시 종로구 도렴동', description: '서울특별시 종로구 도렴동' },
  { id: 17, province: '서울특별시', city: '종로구', district: '당주동', name: '서울특별시 종로구 당주동', description: '서울특별시 종로구 당주동' },
  { id: 18, province: '서울특별시', city: '종로구', district: '내수동', name: '서울특별시 종로구 내수동', description: '서울특별시 종로구 내수동' },
  { id: 19, province: '서울특별시', city: '종로구', district: '세종로', name: '서울특별시 종로구 세종로', description: '서울특별시 종로구 세종로' },
  { id: 20, province: '서울특별시', city: '종로구', district: '신문로1가', name: '서울특별시 종로구 신문로1가', description: '서울특별시 종로구 신문로1가' },
  // ... (중간 데이터들을 위해 파일을 분할해서 생성하겠습니다)
]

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
