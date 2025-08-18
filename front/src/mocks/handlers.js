/**
 * MSW Request Handlers
 *
 * Mock API 요청을 가로채고 응답을 시뮬레이션합니다.
 * 실제 HTTP 요청과 동일한 패턴으로 작동합니다.
 */

import { http, HttpResponse } from 'msw'
import { REGIONS } from '@/constants/regions'
import { mockDashboardData } from '@/utils/mockData'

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
 * @returns {Object} Mock 데이터
 */
const generateLocalStats = () => {
  // 지역별로 다른 데이터 생성
  const baseStats = mockDashboardData.currentStatus
  const variation = Math.floor(Math.random() * 5) - 2 // -2 ~ +2 변동

  return {
    new: Math.max(0, baseStats.new + variation),
    complete: Math.max(0, baseStats.completed + variation),
    incomplete: Math.max(0, baseStats.pending + variation),
  }
}

/**
 * 지역별 통계 데이터 생성 (API 명세 준수)
 * - province → 하위 city 목록 기준으로 집계
 * - city → 하위 district 목록 기준으로 집계
 * @param {string} locType - 지역 타입 (province | city)
 * @param {string} location - 지역명
 * @param {string} status - 상태 (complete, new, incomplete)
 * @param {string} startDate - 시작 날짜
 * @param {string} endDate - 종료 날짜
 * @returns {Array} API 명세에 맞는 지역별 통계 데이터
 */
const generateRegionalStats = (locType, location, status, startDate, endDate) => {
  console.log('🎭 지역별 통계 Mock 데이터 생성:', { locType, location, status, startDate, endDate })

  // locType에 따라 하위 지역 목록 생성
  let subLocations = []
  if (locType === 'province') {
    // 시도 하위: 시군구(city)
    subLocations = REGIONS
      .filter(r => r.type === 'city' && r.province === location)
      .map(r => r.city)
  } else if (locType === 'city') {
    // 시군구 하위: 읍면동(district)
    subLocations = REGIONS
      .filter(r => r.type === 'district' && r.city === location)
      .map(r => r.district)
  }

  // 하위 지역이 없을 경우, 최소한의 더미 목록 제공 (개발 편의)
  if (!subLocations || subLocations.length === 0) {
    subLocations = ['지역A', '지역B', '지역C', '지역D', '지역E']
  }

  // 결함 유형별 기본 가중치
  const categoryWeights = {
    CONTINUOUS: 1,
    DASHED: 0.8,
    ZEBRA: 0.6,
    TEXT: 0.4,
  }

  // 상태별 가중치 조정
  const statusMultiplier = {
    complete: 1.2,
    new: 0.8,
    incomplete: 1,
  }

  const data = subLocations.slice(0, 20).map(subLocation => {
    const categories = Object.entries(categoryWeights).map(([category, weight]) => {
      const baseCount = Math.floor(Math.random() * 10) + 1 // 1-10
      const statusWeight = statusMultiplier[status] || 1
      const finalCount = Math.round(baseCount * weight * statusWeight)

      return {
        category,
        count: Math.max(0, finalCount),
      }
    })

    return {
      location: subLocation,
      categories,
    }
  })

  console.log('🎯 생성된 지역별 통계 Mock 데이터:', data)
  return data
}

/**
 * 일별 신규/완료 통계 데이터 생성 (API 명세 준수)
 * @param {string} location - 지역명
 * @param {string} startDate - 시작 날짜
 * @param {string} endDate - 종료 날짜
 * @returns {Array} API 명세에 맞는 일별 신규/완료 통계 데이터
 */
const generateDailyStats = (location, startDate, endDate) => {
  console.log('🎭 일별 신규/완료 통계 Mock 데이터 생성:', { location, startDate, endDate })

  const start = new Date(startDate)
  const end = new Date(endDate)
  const data = []

  // 날짜별로 신규/완료 통계 생성
  const currentDate = new Date(start)

  while (currentDate <= end) {
    // 일별 신규/완료 건수 (랜덤)
    const dailyNew = Math.floor(Math.random() * 10) + 1 // 1-10
    const dailyComplete = Math.floor(Math.random() * 8) + 1 // 1-8

    data.push({
      date: currentDate.toISOString().split('T')[0], // YYYY-MM-DD 형식
      new: dailyNew,
      complete: dailyComplete,
    })

    // 다음 날로 이동
    currentDate.setDate(currentDate.getDate() + 1)
  }

  console.log('🎯 생성된 일별 신규/완료 통계 Mock 데이터:', data)
  return data
}

/**
 * 기간 누적 통계 데이터 생성 (API 명세 준수)
 * @param {string} location - 지역명
 * @param {string} startDate - 시작 날짜
 * @param {string} endDate - 종료 날짜
 * @returns {Array} API 명세에 맞는 기간 누적 통계 데이터
 */
const generatePeriodStats = (location, startDate, endDate) => {
  console.log('🎭 기간 누적 통계 Mock 데이터 생성:', { location, startDate, endDate })

  const start = new Date(startDate)
  const end = new Date(endDate)
  const data = []

  // 날짜별로 누적 통계 생성
  const currentDate = new Date(start)
  let cumulativeComplete = 0
  let cumulativeIncomplete = 0

  while (currentDate <= end) {
    // 일별 증가량 (랜덤)
    const dailyCompleteIncrease = Math.floor(Math.random() * 3) + 1 // 1-3
    const dailyIncompleteIncrease = Math.floor(Math.random() * 5) + 2 // 2-6

    cumulativeComplete += dailyCompleteIncrease
    cumulativeIncomplete += dailyIncompleteIncrease

    data.push({
      date: currentDate.toISOString().split('T')[0], // YYYY-MM-DD 형식
      complete: cumulativeComplete,
      incomplete: cumulativeIncomplete,
    })

    // 다음 날로 이동
    currentDate.setDate(currentDate.getDate() + 1)
  }

  console.log('🎯 생성된 기간 누적 통계 Mock 데이터:', data)
  return data
}

/**
 * 결함 유형별 통계 데이터 생성 (API 명세 준수)
 * @param {string} status - 상태 (new, complete, incomplete)
 * @param {string} location - 지역명
 * @param {string} startDate - 시작 날짜
 * @param {string} endDate - 종료 날짜
 * @returns {Array} API 명세에 맞는 결함 유형별 통계 데이터
 */
const generateDefectTypeStats = (status, location, startDate, endDate) => {
  // 🔍 디버깅: Mock 핸들러 파라미터 로그
  console.log('🎭 Mock 데이터 생성:', { status, location, startDate, endDate })

  // 지역별 가중치 (지역에 따라 다른 패턴)
  const locationWeights = {
    강남구: { carline: 1.2, crosswalk: 0.8, blackice: 0.6, pothole: 1.1 },
    서울시: { carline: 1, crosswalk: 1, blackice: 1, pothole: 1 },
    default: { carline: 0.9, crosswalk: 1.1, blackice: 1.3, pothole: 0.8 },
  }

  // 날짜 범위에 따른 가중치 (기간이 길수록 데이터가 많아짐)
  const days = Math.ceil((new Date(endDate) - new Date(startDate)) / (1000 * 60 * 60 * 24)) + 1
  const dateWeight = Math.min(days / 30, 3) // 최대 3배까지

  // 기본 데이터 템플릿
  const baseData = {
    new: [
      { category: 'carline', basePortion: 45.2 },
      { category: 'crosswalk', basePortion: 28.7 },
      { category: 'blackice', basePortion: 16.1 },
      { category: 'pothole', basePortion: 10 },
    ],
    complete: [
      { category: 'carline', basePortion: 62.5 },
      { category: 'crosswalk', basePortion: 25 },
      { category: 'blackice', basePortion: 12.5 },
    ],
    incomplete: [
      { category: 'carline', basePortion: 55.3 },
      { category: 'crosswalk', basePortion: 30.2 },
      { category: 'blackice', basePortion: 14.5 },
    ],
  }

  const weights = locationWeights[location] || locationWeights.default
  const data = baseData[status] || baseData.incomplete

  // 지역과 날짜에 따른 동적 데이터 생성 (API 명세 필드만 포함)
  const result = data.map(item => {
    const locationMultiplier = weights[item.category] || 1
    const randomVariation = 0.8 + Math.random() * 0.4 // 0.8 ~ 1.2
    const finalPortion = item.basePortion * locationMultiplier * dateWeight * randomVariation

    return {
      category: item.category,
      portion: Math.round(finalPortion * 10) / 10, // 소수점 1자리
    }
  })

  console.log('🎯 생성된 Mock 데이터 (API 명세 준수):', result)
  return result
}

export const handlers = [
  // 지역 당일 통계 API
  http.post('/api/stat/local', async ({ request }) => {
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
        { status: 500 },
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
          { status: 400 },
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
          { status: 400 },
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
          { status: 404 },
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
    } catch {
      return HttpResponse.json(
        {
          success: false,
          code: 400,
          message: '잘못된 요청 형식입니다.',
          data: null,
        },
        { status: 400 },
      )
    }
  }),

  // 결함 유형별 통계 API
  http.post('/api/stat/status', async ({ request }) => {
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
        { status: 500 },
      )
    }

    try {
      const body = await request.json()
      const { loc_type, location, status, start_date, end_date } = body

      // 요청 유효성 검증
      if (!loc_type || !location || !status || !start_date || !end_date) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '모든 필수 매개변수가 필요합니다.',
            data: null,
          },
          { status: 400 },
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
          { status: 400 },
        )
      }

      // 지원하지 않는 상태
      const validStatuses = ['new', 'complete', 'incomplete']
      if (!validStatuses.includes(status)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: `지원하지 않는 상태입니다. (지원: ${validStatuses.join(', ')})`,
            data: null,
          },
          { status: 400 },
        )
      }

      // 날짜 형식 검증
      const dateRegex = /^\d{4}-\d{2}-\d{2}$/
      if (!dateRegex.test(start_date) || !dateRegex.test(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '날짜 형식이 올바르지 않습니다. (YYYY-MM-DD)',
            data: null,
          },
          { status: 400 },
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
          { status: 404 },
        )
      }

      // 정상 응답 - 모든 파라미터 전달
      const data = generateDefectTypeStats(status, location, start_date, end_date)

      return HttpResponse.json({
        success: true,
        code: 200,
        message: 'TODO',
        data,
      })
    } catch {
      return HttpResponse.json(
        {
          success: false,
          code: 400,
          message: '잘못된 요청 형식입니다.',
          data: null,
        },
        { status: 400 },
      )
    }
  }),

  // 기간 누적 통계 API
  http.post('/api/stat/period', async ({ request }) => {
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
        { status: 500 },
      )
    }

    try {
      const body = await request.json()
      const { loc_type, location, start_date, end_date } = body

      // 요청 유효성 검증
      if (!loc_type || !location || !start_date || !end_date) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '모든 필수 매개변수가 필요합니다.',
            data: null,
          },
          { status: 400 },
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
          { status: 400 },
        )
      }

      // 날짜 형식 검증
      const dateRegex = /^\d{4}-\d{2}-\d{2}$/
      if (!dateRegex.test(start_date) || !dateRegex.test(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '날짜 형식이 올바르지 않습니다. (YYYY-MM-DD)',
            data: null,
          },
          { status: 400 },
        )
      }

      // 날짜 순서 검증
      if (new Date(start_date) > new Date(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '시작 날짜는 종료 날짜보다 이전이어야 합니다.',
            data: null,
          },
          { status: 400 },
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
          { status: 404 },
        )
      }

      // 정상 응답
      const data = generatePeriodStats(location, start_date, end_date)

      return HttpResponse.json({
        success: true,
        code: 200,
        message: '기간 누적 통계를 성공적으로 조회했습니다.',
        data,
      })
    } catch {
      return HttpResponse.json(
        {
          success: false,
          code: 400,
          message: '잘못된 요청 형식입니다.',
          data: null,
        },
        { status: 400 },
      )
    }
  }),

  // 일별 신규/완료 통계 API
  http.post('/api/stat/daily', async ({ request }) => {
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
        { status: 500 },
      )
    }

    try {
      const body = await request.json()
      const { loc_type, location, start_date, end_date } = body

      // 요청 유효성 검증
      if (!loc_type || !location || !start_date || !end_date) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '모든 필수 매개변수가 필요합니다.',
            data: null,
          },
          { status: 400 },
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
          { status: 400 },
        )
      }

      // 날짜 형식 검증
      const dateRegex = /^\d{4}-\d{2}-\d{2}$/
      if (!dateRegex.test(start_date) || !dateRegex.test(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '날짜 형식이 올바르지 않습니다. (YYYY-MM-DD)',
            data: null,
          },
          { status: 400 },
        )
      }

      // 날짜 순서 검증
      if (new Date(start_date) > new Date(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '시작 날짜는 종료 날짜보다 이전이어야 합니다.',
            data: null,
          },
          { status: 400 },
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
          { status: 404 },
        )
      }

      // 정상 응답
      const data = generateDailyStats(location, start_date, end_date)

      return HttpResponse.json({
        success: true,
        code: 200,
        message: '일별 신규/완료 통계를 성공적으로 조회했습니다.',
        data,
      })
    } catch {
      return HttpResponse.json(
        {
          success: false,
          code: 400,
          message: '잘못된 요청 형식입니다.',
          data: null,
        },
        { status: 400 },
      )
    }
  }),

  // 지역별 통계 API
  http.post('/api/stat/regional', async ({ request }) => {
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
        { status: 500 },
      )
    }

    try {
      const body = await request.json()
      const { loc_type, location, status, start_date, end_date } = body

      // 요청 유효성 검증
      if (!loc_type || !location || !status || !start_date || !end_date) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '모든 필수 매개변수가 필요합니다.',
            data: null,
          },
          { status: 400 },
        )
      }

      // 지원하지 않는 지역 타입
      const validLocTypes = ['province', 'city']
      if (!validLocTypes.includes(loc_type)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: `지원하지 않는 지역 타입입니다. (지원: ${validLocTypes.join(', ')})`,
            data: null,
          },
          { status: 400 },
        )
      }

      // 지원하지 않는 상태
      const validStatuses = ['complete', 'new', 'incomplete']
      if (!validStatuses.includes(status)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: `지원하지 않는 상태입니다. (지원: ${validStatuses.join(', ')})`,
            data: null,
          },
          { status: 400 },
        )
      }

      // 날짜 형식 검증
      const dateRegex = /^\d{4}-\d{2}-\d{2}$/
      if (!dateRegex.test(start_date) || !dateRegex.test(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '날짜 형식이 올바르지 않습니다. (YYYY-MM-DD)',
            data: null,
          },
          { status: 400 },
        )
      }

      // 날짜 순서 검증
      if (new Date(start_date) > new Date(end_date)) {
        return HttpResponse.json(
          {
            success: false,
            code: 400,
            message: '시작 날짜는 종료 날짜보다 이전이어야 합니다.',
            data: null,
          },
          { status: 400 },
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
          { status: 404 },
        )
      }

      // 정상 응답
      const data = generateRegionalStats(loc_type, location, status, start_date, end_date)

      return HttpResponse.json({
        success: true,
        code: 200,
        message: '지역별 통계를 성공적으로 조회했습니다.',
        data,
      })
    } catch {
      return HttpResponse.json(
        {
          success: false,
          code: 400,
          message: '잘못된 요청 형식입니다.',
          data: null,
        },
        { status: 400 },
      )
    }
  }),

  // 지역 목록 조회 (Region 검색창에 필수)
  http.get('/api/stat/regions', async () => {
    await simulateDelay(500, 1000)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '지역 목록을 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 },
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '지역 목록을 성공적으로 조회했습니다.',
      data: REGIONS,
      total: REGIONS.length,
    })
  }),

  // 지역별 상세 정보 (Region 검색창에서 선택 시 사용)
  http.get('/api/stat/regions/:id', async ({ params }) => {
    await simulateDelay(300, 800)

    if (shouldSimulateError()) {
      return HttpResponse.json(
        {
          success: false,
          code: 500,
          message: '지역 정보를 불러오는 중 오류가 발생했습니다.',
          data: null,
        },
        { status: 500 },
      )
    }

    const { id } = params
    const regionId = Number.parseInt(id, 10)
    const region = REGIONS.find(r => r.id === regionId)

    if (!region) {
      return HttpResponse.json(
        {
          success: false,
          code: 404,
          message: '해당 지역을 찾을 수 없습니다.',
          data: null,
        },
        { status: 404 },
      )
    }

    return HttpResponse.json({
      success: true,
      code: 200,
      message: '지역 정보를 성공적으로 조회했습니다.',
      data: region,
    })
  }),
]

// 간단한 에러 테스트용 핸들러들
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
      { status: 400 },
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
      { status: 401 },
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
      { status: 404 },
    )
  }),
]
