/**
 * Map Service
 *
 * 백엔드의 `/api/map` 엔드포인트를 호출하여
 * 지도 중심 좌표와 반경에 해당하는 훼손 차선 좌표를 조회합니다.
 *
 * 기존 `apiService.js`를 건드리지 않기 위해 별도 파일로 구성했습니다.
 */

const API_BASE_URL = process.env.NODE_ENV === 'production'
  ? process.env.VUE_APP_API_BASE_URL || '/api'
  : '/api'

/**
 * 훼손 차선 좌표 조회
 * @param {number} centerLat - 중심 위도
 * @param {number} centerLng - 중심 경도
 * @param {number} radius - 탐색 반경(미터)
 * @returns {Promise<{status:number,message:string,data:Array<{sectionId:number,data:Array<{latitude:number,longitude:number}>}>}>}
 */
export async function fetchDamagedLanes(centerLat, centerLng, radius) {
  const params = new URLSearchParams({
    centerLat: String(centerLat),
    centerLng: String(centerLng),
    radius: String(radius),
  })

  // 백엔드 컨트롤러: GET /map/pin
  const url = `${API_BASE_URL}/map/pin?${params.toString()}`

  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
  })

  if (!response.ok) {
    const errorData = await response.json().catch(() => ({}))
    const error = new Error(errorData.message || `HTTP Error: ${response.status}`)
    error.status = response.status
    error.response = errorData
    throw error
  }

  return response.json()
}

/**
 * 응답을 지도 마커용 좌표 배열로 평탄화
 * @param {{data:Array<{sectionId:number,data:Array<{latitude:number,longitude:number}>}>}} apiResponse
 * @returns {Array<{lat:number,lng:number,sectionId:number}>}
 */
export function normalizeMarkers(apiResponse) {
  debugger
  if (!apiResponse?.data) return []
  const points = []
  for (const section of apiResponse.data) {
    const { sectionId, coordinates } = section
    if (Array.isArray(coordinates)) {
      for (const p of coordinates) {
        if (
          typeof p?.latitude === 'number' &&
          typeof p?.longitude === 'number'
        ) {
          points.push({ lat: p.latitude, lng: p.longitude, sectionId })
        }
      }
    }
  }
  return points
}


