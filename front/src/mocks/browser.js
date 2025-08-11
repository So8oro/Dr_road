/**
 * MSW Browser Integration
 *
 * 브라우저 환경에서 Service Worker를 설정하여
 * HTTP 요청을 가로채고 mock 응답을 제공합니다.
 */

import { setupWorker } from 'msw/browser'
import { errorHandlers, handlers } from './handlers'

// 모든 핸들러를 하나의 배열로 합치기
const allHandlers = [...handlers, ...errorHandlers]

export const worker = setupWorker(...allHandlers)

/**
 * MSW 시작
 */
export const startMocking = async () => {
  try {
    await worker.start({
      onUnhandledRequest: 'bypass', // 처리되지 않은 요청은 그대로 통과
    })
    console.log('✅ MSW Mock Service Worker가 시작되었습니다.')
  } catch (error) {
    console.error('❌ MSW 시작 실패:', error)
  }
}

/**
 * MSW 중지
 */
export const stopMocking = () => {
  worker.stop()
  console.log('🛑 MSW Mock Service Worker가 중지되었습니다.')
}

/**
 * 새로운 핸들러 추가
 * @param {Array} newHandlers - 추가할 핸들러 배열
 */
export const addHandlers = newHandlers => {
  worker.use(...newHandlers)
  console.log('➕ 새로운 MSW 핸들러가 추가되었습니다.')
}

/**
 * 핸들러 초기화
 */
export const resetHandlers = () => {
  worker.resetHandlers()
  worker.use(...allHandlers)
  console.log('🔄 MSW 핸들러가 초기화되었습니다.')
}

// 개발 환경에서만 전역 객체에 MSW 노출
if (process.env.NODE_ENV === 'development') {
  window.msw = {
    worker,
    start: startMocking,
    stop: stopMocking,
    addHandlers,
    resetHandlers,
  }
}
