/**
 * API Service
 *
 * 실제 HTTP 요청을 통한 API 서비스
 * MSW에 의해 가로채진 요청들이 mock 응답을 받습니다.
 */

/**
 * API 요청 기본 설정
 */
const API_BASE_URL = process.env.NODE_ENV === 'production'
  ? process.env.VUE_APP_API_BASE_URL || '/api'
  : '/api'

/**
 * HTTP 요청 헬퍼 함수
 * @param {string} url - 요청 URL
 * @param {Object} options - fetch 옵션
 * @returns {Promise<Object>} API 응답
 */
const apiRequest = async (url, options = {}) => {
  const fullUrl = `${API_BASE_URL}${url}`

  const defaultOptions = {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  }

  try {
    const response = await fetch(fullUrl, defaultOptions)

    // HTTP 에러 상태 코드 처리
    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}))
      const error = new Error(errorData.message || `HTTP Error: ${response.status}`)
      error.status = response.status
      error.code = errorData.code || response.status
      error.response = errorData
      throw error
    }

    const data = await response.json()
    return data
  } catch (error) {
    // 네트워크 에러 처리
    if (error.name === 'TypeError') {
      const networkError = new Error('네트워크 연결을 확인해주세요')
      networkError.isNetworkError = true
      throw networkError
    }

    // 기타 에러는 그대로 전달
    throw error
  }
}

export const apiService = {
  /**
   * 지역 당일 통계 조회
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @returns {Promise<Object>} 당일 통계 데이터
   */
  async getLocalStatistics (locType, location) {
    return apiRequest('/local', {
      method: 'POST',
      body: JSON.stringify({
        loc_type: locType,
        location,
      }),
    })
  },

  /**
   * 결함 유형별 통계 조회
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @param {string} status - 상태 (new, complete, incomplete)
   * @param {string} startDate - 조회 시작일 (YYYY-MM-DD)
   * @param {string} endDate - 조회 종료일 (YYYY-MM-DD)
   * @returns {Promise<Object>} 결함 유형별 통계 데이터
   */
  async getDefectTypeStatistics (locType, location, status, startDate, endDate) {
    return apiRequest('/status', {
      method: 'POST',
      body: JSON.stringify({
        loc_type: locType,
        location,
        status,
        start_date: startDate,
        end_date: endDate,
      }),
    })
  },

  /**
   * 지역 목록 조회
   * @returns {Promise<Object>} 지역 목록
   */
  async getRegions () {
    return apiRequest('/regions')
  },

  /**
   * 지역별 상세 정보 조회
   * @param {number} id - 지역 ID
   * @returns {Promise<Object>} 지역 상세 정보
   */
  async getRegionById (id) {
    return apiRequest(`/regions/${id}`)
  },

  /**
   * 기간 누적 통계 조회
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @param {string} startDate - 조회 시작일 (YYYY-MM-DD)
   * @param {string} endDate - 조회 종료일 (YYYY-MM-DD)
   * @returns {Promise<Object>} 기간 누적 통계 데이터
   */
  async getPeriodStatistics (locType, location, startDate, endDate) {
    return apiRequest('/period/', {
      method: 'POST',
      body: JSON.stringify({
        loc_type: locType,
        location,
        start_date: startDate,
        end_date: endDate,
      }),
    })
  },

  /**
   * 일별 신규/완료 통계 조회
   * @param {string} locType - 지역 타입 (province, city, district)
   * @param {string} location - 지역명
   * @param {string} startDate - 조회 시작일 (YYYY-MM-DD)
   * @param {string} endDate - 조회 종료일 (YYYY-MM-DD)
   * @returns {Promise<Object>} 일별 신규/완료 통계 데이터
   */
  async getDailyStatistics (locType, location, startDate, endDate) {
    return apiRequest('/daily', {
      method: 'POST',
      body: JSON.stringify({
        loc_type: locType,
        location,
        start_date: startDate,
        end_date: endDate,
      }),
    })
  },

  /**
   * 지역별 통계 조회
   * @param {string} locType - 지역 타입 (province, city)
   * @param {string} location - 지역명
   * @param {string} status - 상태 (complete, new, incomplete)
   * @param {string} startDate - 조회 시작일 (YYYY-MM-DD)
   * @param {string} endDate - 조회 종료일 (YYYY-MM-DD)
   * @returns {Promise<Object>} 지역별 통계 데이터
   */
  async getRegionalStatistics (locType, location, status, startDate, endDate) {
    return apiRequest('/regional', {
      method: 'POST',
      body: JSON.stringify({
        loc_type: locType,
        location,
        status,
        start_date: startDate,
        end_date: endDate,
      }),
    })
  },
}

// 간단한 에러 테스트용 API 함수들
export const testApiService = {
  /**
   * 400 Bad Request 테스트
   */
  async testBadRequest () {
    return apiRequest('/local/bad-request', { method: 'POST' })
  },

  /**
   * 401 Unauthorized 테스트
   */
  async testUnauthorized () {
    return apiRequest('/local/unauthorized', { method: 'POST' })
  },

  /**
   * 404 Not Found 테스트
   */
  async testNotFound () {
    return apiRequest('/local/not-found', { method: 'POST' })
  },
}
