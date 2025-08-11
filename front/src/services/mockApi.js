/**
 * Mock API Service (DEPRECATED)
 *
 * ⚠️ 이 파일은 더 이상 사용되지 않습니다.
 * MSW (Mock Service Worker)로 전환되었습니다.
 *
 * 새로운 API 서비스: @/services/apiService.js
 * MSW 핸들러: @/mocks/handlers.js
 *
 * @deprecated MSW로 대체됨. 삭제 예정.
 */

import { mockDashboardData } from '@/utils/mockData'
import { REGIONS } from '@/constants/regions'

/**
 * Simulate API delay
 * @param {number} ms - Delay in milliseconds
 * @returns {Promise} Promise that resolves after delay
 */
const delay = (ms = 1000) => new Promise(resolve => setTimeout(resolve, ms))

/**
 * Simulate random errors (10% chance)
 * @throws {Error} Simulated API error
 */
const simulateError = () => {
  if (Math.random() < 0.1) {
    throw new Error('Simulated API error')
  }
}

export const mockApi = {
  /**
   * Get all regions
   * @returns {Promise<Object>} Regions data
   */
  async getRegions () {
    await delay(800)
    simulateError()
    return {
      data: REGIONS,
      total: REGIONS.length,
      success: true,
    }
  },

  /**
   * Get region by ID
   * @param {number} id - Region ID
   * @returns {Promise<Object>} Region data
   */
  async getRegionById (id) {
    await delay(500)
    simulateError()
    const region = REGIONS.find(r => r.id === id)
    if (!region) {
      throw new Error('Region not found')
    }
    return { data: region, success: true }
  },

  /**
   * Get current status for region
   * @returns {Promise<Object>} Current status data
   */
  async getCurrentStatus () {
    await delay(600)
    simulateError()
    return {
      data: mockDashboardData.currentStatus,
      success: true,
    }
  },

  /**
   * Get cumulative statistics for region
   * @returns {Promise<Object>} Cumulative stats data
   */
  async getCumulativeStats () {
    await delay(900)
    simulateError()
    return {
      data: mockDashboardData.cumulativeStats,
      success: true,
    }
  },

  /**
   * Get daily statistics for region
   * @returns {Promise<Object>} Daily stats data
   */
  async getDailyStats () {
    await delay(700)
    simulateError()
    return {
      data: mockDashboardData.cumulativeStats,
      success: true,
    }
  },

  /**
   * Get defect type statistics for region
   * @returns {Promise<Object>} Defect type stats data
   */
  async getDefectTypeStats () {
    await delay(800)
    simulateError()
    return {
      data: mockDashboardData.defectTypeStats,
      success: true,
    }
  },

  /**
   * Get region statistics
   * @returns {Promise<Object>} Region stats data
   */
  async getRegionStats () {
    await delay(1000)
    simulateError()
    return {
      data: mockDashboardData.regionStats,
      success: true,
    }
  },
}
