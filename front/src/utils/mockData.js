/**
 * Mock Data for Dashboard Application
 *
 * Provides realistic mock data for frontend-only development.
 * Structured for easy backend integration later.
 */

// Mock regions data
export const mockRegions = [
  { id: 1, name: '서울시 강남구', description: '서울특별시 강남구', code: '11680' },
  { id: 2, name: '서울시 서초구', description: '서울특별시 서초구', code: '11690' },
  { id: 3, name: '서울시 송파구', description: '서울특별시 송파구', code: '11710' },
  { id: 4, name: '서울시 마포구', description: '서울특별시 마포구', code: '11440' },
  { id: 5, name: '서울시 종로구', description: '서울특별시 종로구', code: '11110' },
  { id: 6, name: '서울시 중구', description: '서울특별시 중구', code: '11140' },
  { id: 7, name: '서울시 용산구', description: '서울특별시 용산구', code: '11170' },
  { id: 8, name: '서울시 성동구', description: '서울특별시 성동구', code: '11200' },
  { id: 9, name: '서울시 광진구', description: '서울특별시 광진구', code: '11215' },
  { id: 10, name: '서울시 동대문구', description: '서울특별시 동대문구', code: '11230' },
]

// Mock dashboard data
export const mockDashboardData = {
  currentStatus: {
    new: 5,
    completed: 7,
    pending: 5,
  },
  cumulativeStats: [
    { date: '2025-07-14', completed: 10, pending: 5 },
    { date: '2025-07-15', completed: 15, pending: 8 },
    { date: '2025-07-16', completed: 12, pending: 6 },
    { date: '2025-07-17', completed: 18, pending: 9 },
    { date: '2025-07-18', completed: 14, pending: 7 },
    { date: '2025-07-19', completed: 20, pending: 10 },
    { date: '2025-07-20', completed: 17, pending: 8 },
  ],
  defectTypeStats: [
    { type: '차선', count: 10, percentage: 62.5 },
    { type: '횡단보도', count: 4, percentage: 25 },
    { type: '블랙아이스', count: 2, percentage: 12.5 },
  ],
  regionStats: [
    { region: '압구정동', lane: 5, crosswalk: 2, blackIce: 1 },
    { region: '신사동', lane: 3, crosswalk: 1, blackIce: 0 },
    { region: '논현동', lane: 4, crosswalk: 2, blackIce: 1 },
    { region: '역삼동', lane: 6, crosswalk: 3, blackIce: 2 },
    { region: '도곡동', lane: 2, crosswalk: 1, blackIce: 0 },
  ],
}

// Mock data generators
export const generateMockData = {
  /**
   * Generate date range for statistics
   * @param {Date} startDate - Start date
   * @param {Date} endDate - End date
   * @returns {Date[]} Array of dates
   */
  dateRange (startDate, endDate) {
    const dates = []
    const current = new Date(startDate)
    const end = new Date(endDate)

    while (current <= end) {
      dates.push(new Date(current))
      current.setDate(current.getDate() + 1)
    }

    return dates
  },

  /**
   * Generate random number within range
   * @param {number} min - Minimum value
   * @param {number} max - Maximum value
   * @returns {number} Random number
   */
  randomNumber (min, max) {
    return Math.floor(Math.random() * (max - min + 1)) + min
  },

  /**
   * Generate mock statistics for given days
   * @param {number} days - Number of days
   * @returns {Array} Statistics array
   */
  generateStats (days = 7) {
    const stats = []
    const dates = this.dateRange(
      new Date(Date.now() - days * 24 * 60 * 60 * 1000),
      new Date(),
    )

    for (const date of dates) {
      stats.push({
        date: date.toISOString().split('T')[0],
        new: this.randomNumber(0, 10),
        completed: this.randomNumber(0, 15),
        pending: this.randomNumber(0, 8),
      })
    }

    return stats
  },
}
