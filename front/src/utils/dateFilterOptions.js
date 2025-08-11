/**
 * 날짜 필터 옵션 생성 유틸리티
 * 모든 날짜 관련 필터 옵션을 중앙에서 관리
 */

/**
 * 현재 날짜 반환 (YYYY-MM-DD 형식)
 * @returns {string} 현재 날짜
 */
export const getCurrentDate = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = (now.getMonth() + 1).toString().padStart(2, '0')
  const day = now.getDate().toString().padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 현재 주차 계산
 * @param {Date} date - 계산할 날짜
 * @returns {number} 주차 번호
 */
export const getCurrentWeekNumber = date => {
  const startOfYear = new Date(date.getFullYear(), 0, 1)
  const days = Math.floor((date - startOfYear) / (24 * 60 * 60 * 1000))
  return Math.ceil((days + startOfYear.getDay() + 1) / 7)
}

/**
 * 특정 년도의 특정 주차 시작일(월요일) 계산
 * @param {number} year - 년도
 * @param {number} week - 주차
 * @returns {Date} 주차 시작일
 */
export const getWeekStartDate = (year, week) => {
  const jan1 = new Date(year, 0, 1)
  const days = (week - 1) * 7
  const startOfWeek = new Date(jan1.getTime() + days * 24 * 60 * 60 * 1000)

  // 월요일로 조정
  const dayOfWeek = startOfWeek.getDay()
  const mondayOffset = dayOfWeek === 0 ? -6 : 1 - dayOfWeek
  startOfWeek.setDate(startOfWeek.getDate() + mondayOffset)

  return startOfWeek
}

/**
 * 연간 옵션 생성
 * @returns {Array} 연간 옵션 배열
 */
export const generateYearlyOptions = () => {
  const options = []
  const currentYear = new Date().getFullYear()
  // 최근 5년부터 현재 년도까지만
  for (let year = currentYear - 5; year <= currentYear; year++) {
    options.push({ label: `${year}년`, value: year.toString() })
  }
  return options
}

/**
 * 월간 옵션 생성
 * @returns {Array} 월간 옵션 배열
 */
export const generateMonthlyOptions = () => {
  const options = []
  const now = new Date()
  const currentYear = now.getFullYear()
  const currentMonth = now.getMonth() + 1

  // 최근 2년간의 월별 옵션, 현재 월까지만
  for (let year = currentYear - 1; year <= currentYear; year++) {
    const maxMonth = year === currentYear ? currentMonth : 12
    for (let month = 1; month <= maxMonth; month++) {
      const monthStr = month.toString().padStart(2, '0')
      const value = `${year}-${monthStr}`
      const label = `${year}년 ${month}월`
      options.push({ label, value })
    }
  }
  return options.reverse() // 최신순
}

/**
 * 주간 옵션 생성
 * @returns {Array} 주간 옵션 배열
 */
export const generateWeeklyOptions = () => {
  const options = []
  const now = new Date()
  const currentYear = now.getFullYear()
  const currentWeek = getCurrentWeekNumber(now)

  // 현재 년도의 주차별 옵션 생성, 현재 주차까지만
  for (let week = 1; week <= currentWeek; week++) {
    const startOfWeek = getWeekStartDate(currentYear, week)
    const endOfWeek = new Date(startOfWeek)
    endOfWeek.setDate(startOfWeek.getDate() + 6)

    const startStr = `${(startOfWeek.getMonth() + 1).toString().padStart(2, '0')}/${startOfWeek.getDate().toString().padStart(2, '0')}`
    const endStr = `${(endOfWeek.getMonth() + 1).toString().padStart(2, '0')}/${endOfWeek.getDate().toString().padStart(2, '0')}`

    const label = `${week}주차(${startStr}~${endStr})`
    const value = `${currentYear}-${week.toString().padStart(2, '0')}`
    options.push({ label, value })
  }
  return options
}

/**
 * 단위에 따른 동적 옵션 생성
 * @param {string} unit - 단위 (yearly, monthly, weekly, daily)
 * @returns {Array} 해당 단위의 옵션 배열
 */
export const generateOptionsByUnit = unit => {
  switch (unit) {
    case 'yearly': {
      return generateYearlyOptions()
    }
    case 'monthly': {
      return generateMonthlyOptions()
    }
    case 'weekly': {
      return generateWeeklyOptions()
    }
    case 'daily': {
      return [] // 달력 팝업으로 처리
    }
    default: {
      return []
    }
  }
}

/**
 * 단위별 기본값 생성
 * @param {string} unit - 단위 (yearly, monthly, weekly, daily)
 * @returns {string} 해당 단위의 기본값
 */
export const getDefaultValueByUnit = unit => {
  const now = new Date()
  const currentYear = now.getFullYear()

  switch (unit) {
    case 'yearly': {
      return currentYear.toString()
    }
    case 'monthly': {
      const month = (now.getMonth() + 1).toString().padStart(2, '0')
      return `${currentYear}-${month}`
    }
    case 'weekly': {
      const currentWeek = getCurrentWeekNumber(now)
      return `${currentYear}-${currentWeek.toString().padStart(2, '0')}`
    }
    case 'daily': {
      const day = now.getDate().toString().padStart(2, '0')
      const monthDay = (now.getMonth() + 1).toString().padStart(2, '0')
      return `${currentYear}-${monthDay}-${day}`
    }
    default: {
      const month = (now.getMonth() + 1).toString().padStart(2, '0')
      return `${currentYear}-${month}`
    }
  }
}
