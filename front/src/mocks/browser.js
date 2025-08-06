/**
 * MSW Browser Integration
 *
 * 브라우저 환경에서 Service Worker를 설정하여
 * HTTP 요청을 가로채고 mock 응답을 제공합니다.
 */

import { setupWorker } from 'msw/browser'
import { handlers } from './handlers'

// Service Worker 설정
export const worker = setupWorker(...handlers)

/**
 * MSW 시작
 * 개발 환경에서만 실행됩니다.
 */
export const startMocking = async () => {
  if (process.env.NODE_ENV === 'development') {
    try {
      await worker.start({
        onUnhandledRequest: 'bypass', // 처리되지 않은 요청은 실제 네트워크로 전달
        serviceWorker: {
          url: '/mockServiceWorker.js', // MSW Service Worker 파일 경로
        },
      })
      console.log('🚀 MSW가 시작되었습니다.')
    } catch (error) {
      console.error('❌ MSW 시작 중 오류가 발생했습니다:', error)
    }
  }
}

/**
 * MSW 중지
 */
export const stopMocking = () => {
  if (worker) {
    worker.stop()
    console.log('⏹️ MSW가 중지되었습니다.')
  }
}

/**
 * 런타임 핸들러 추가
 * @param {Array} newHandlers - 추가할 핸들러 배열
 */
export const addHandlers = (newHandlers) => {
  if (worker) {
    worker.use(...newHandlers)
    console.log('📝 새로운 핸들러가 추가되었습니다:', newHandlers.length)
  }
}

/**
 * 핸들러 초기화
 */
export const resetHandlers = () => {
  if (worker) {
    worker.resetHandlers()
    console.log('🔄 핸들러가 초기화되었습니다.')
  }
}

/**
 * 개발자 도구용 전역 객체
 * 브라우저 콘솔에서 window.msw로 접근 가능
 */
if (process.env.NODE_ENV === 'development') {
  window.msw = {
    worker,
    start: startMocking,
    stop: stopMocking,
    addHandlers,
    resetHandlers,
  }
}
