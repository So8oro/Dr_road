/**
 * MSW Request Handlers
 *
 * Mock API 요청을 가로채고 응답을 시뮬레이션합니다.
 * 실제 HTTP 요청과 동일한 패턴으로 작동합니다.
 */

import { http, HttpResponse } from 'msw'
import { mockDashboardData, mockRegions, generateMockData } from '@/utils/mockData'

/**
 * 랜덤 에러 시뮬레이션 (10% 확률)
 * @returns {boolean} 에러 발생 여부
 */
const shouldSimulateError = () => Math.random() < 0.1

/**
 * 응답 지연 시뮬레이션
 * @param {number} min - 최소 지연 시간 (ms)
 * @param {number} max - 최대 지연 시간 (ms)
 * @returns {Promise} 지연 Promise
 */
const simulateDelay = (min = 500, max = 1500) => {
  const delay = Math.floor(Math.random() * (max - min + 1)) + min
  return new Promise(resolve => setTimeout(resolve, delay))
}

/**
 * 지역 타입별 Mock 데이터 생성
 * @param {string} locType - 지역 타입
 * @param {string} location - 지역명
 * @returns {Object} Mock 데이터
 */
const generateLocalStats = (locType, location) => {
  // 지역별로 다른 데이터 생성
  const baseStats = mockDashboardData.currentStatus
  const variation = Math.floor(Math.random() * 5) - 2 // -2 ~ +2 변동

  return {
    new: Math.max(0, baseStats.new + variation),
    complete: Math.max(0, baseStats.completed + variation),
    incomplete: Math.max(0, baseStats.pending + variation),
  }
}

export const handlers = [
  // 지역 당일 통계 API
  http.post('/api/local', async ({ request }) => {
    await simulateDelay()

    // 랜덤 에러 시뮬레이션
    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '서버 내부 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    try {
      const body = await request.json()
      const { loc_type, location } = body

      // 요청 유효성 검증
      if (!loc_type || !location) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: 'loc_type과 location은 필수 매개변수입니다.',
            data: null,
          },
          { status: 400 }
        )
      }

      // 지원하지 않는 지역 타입
      const validLocTypes = ['province', 'city', 'district']
      if (!validLocTypes.includes(loc_type)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: `지원하지 않는 지역 타입입니다. (지원: ${validLocTypes.join(', ')})`,
            data: null,
          },
          { status: 400 }
        )
      }

      // 존재하지 않는 지역 시뮬레이션
      if (location === '존재하지않는지역') {
        return HttpResponse.json(
          {
            success: false,
            code: 404,
            message: '해당 지역을 찾을 수 없습니다.',
            data: null,
          },
          { status: 404 }
        )
      }

      // 정상 응답
      const data = generateLocalStats(loc_type, location)

      return HttpResponse.json({
        success: true,
        code: 200,
        message: '지역 당일 통계를 성공적으로 조회했습니다.',
        data,
      })
    } catch (error) {
      return HttpResponse.json(
        {
          success: false,
          code: 400,
          message: '잘못된 요청 형식입니다.',
          data: null,
        },
        { status: 400 }
      )
    }
  }),

  // 기존 API들도 MSW로 마이그레이션
  // 지역 목록 조회
  http.get('/api/regions', async () => {
    await simulateDelay(500, 1000)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '지역 목록을 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '지역 목록을 성공적으로 조회했습니다.',
      data: mockRegions,
      total: mockRegions.length,
    })
  }),

  // 지역별 상세 정보
  http.get('/api/regions/:id', async ({ params }) => {
    await simulateDelay(300, 800)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '지역 정보를 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    const { id } = params
    const regionId = parseInt(id, 10)
    const region = mockRegions.find(r => r.id === regionId)

    if (!region) {
      return HttpResponse.json(
        {
          success: false,
          code: 404,
          message: '해당 지역을 찾을 수 없습니다.',
          data: null,
        },
        { status: 404 }
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '지역 정보를 성공적으로 조회했습니다.',
      data: region,
    })
  }),

  // 누적 통계
  http.get('/api/statistics/cumulative', async () => {
    await simulateDelay(700, 1200)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '누적 통계를 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '누적 통계를 성공적으로 조회했습니다.',
      data: mockDashboardData.cumulativeStats,
    })
  }),

  // 일별 통계
  http.get('/api/statistics/daily', async () => {
    await simulateDelay(600, 1000)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '일별 통계를 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '일별 통계를 성공적으로 조회했습니다.',
      data: mockDashboardData.cumulativeStats,
    })
  }),

  // 결함 유형별 통계
  http.get('/api/statistics/defect-types', async () => {
    await simulateDelay(500, 900)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '결함 유형별 통계를 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '결함 유형별 통계를 성공적으로 조회했습니다.',
      data: mockDashboardData.defectTypeStats,
    })
  }),

  // 지역별 통계
  http.get('/api/statistics/regions', async () => {
    await simulateDelay(800, 1300)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '지역별 통계를 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 }
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '지역별 통계를 성공적으로 조회했습니다.',
      data: mockDashboardData.regionStats,
    })
  }),
]

// 에러 테스트용 핸들러들
export const errorHandlers = [
  // 400 Bad Request
  http.post('/api/local/bad-request', () => {
    return HttpResponse.json(
      {
        success: false,
        code: 400,
        message: '잘못된 요청입니다.',
        data: null,
      },
      { status: 400 }
    )
  }),

  // 401 Unauthorized
  http.post('/api/local/unauthorized', () => {
    return HttpResponse.json(
      {
        success: false,
        code: 401,
        message: '인증이 필요합니다.',
        data: null,
      },
      { status: 401 }
    )
  }),

  // 403 Forbidden
  http.post('/api/local/forbidden', () => {
    return HttpResponse.json(
      {
        success: false,
        code: 403,
        message: '접근 권한이 없습니다.',
        data: null,
      },
      { status: 403 }
    )
  }),

  // 404 Not Found
  http.post('/api/local/not-found', () => {
    return HttpResponse.json(
      {
        success: false,
        code: 404,
        message: '리소스를 찾을 수 없습니다.',
        data: null,
      },
      { status: 404 }
    )
  }),

  // 503 Service Unavailable
  http.post('/api/local/unavailable', () => {
    return HttpResponse.json(
      {
        success: false,
        code: 503,
        message: '서비스를 일시적으로 사용할 수 없습니다.',
        data: null,
      },
      { status: 503 }
    )
  }),

  // 네트워크 에러
  http.post('/api/local/network-error', () => {
    return HttpResponse.error()
  }),

  // 타임아웃 시뮬레이션
  http.post('/api/local/timeout', async () => {
    await new Promise(resolve => setTimeout(resolve, 30000))
    return HttpResponse.json({ message: 'Too late' })
  }),
]
