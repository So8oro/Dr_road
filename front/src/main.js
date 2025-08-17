/**
 * main.js
 *
 * Bootstraps Vuetify and other plugins then mounts the App`
 */

// Composables
import { createApp } from 'vue'

// MSW Mock Service Worker
import { startMocking } from '@/mocks/browser'

// Plugins
import { registerPlugins } from '@/plugins'

// Components
import App from './App.vue'

// Styles
import 'unfonts.css'
import '@/styles/typography.css'

// MSW 시작 및 앱 마운트
const startApp = async () => {
  // 환경변수로 Mock API 사용 여부 결정
  const useMockAPI = import.meta.env.VITE_USE_MOCK_API !== 'false'
  const isDev = import.meta.env.DEV

  // 개발 환경에서 Mock API 사용 시에만 MSW 시작
  if (isDev && useMockAPI) {
    await startMocking()
    console.log('🔄 MSW Mock API 모드로 실행 중')
  } else {
    console.log('🌐 실제 백엔드 API 모드로 실행 중')
  }

  const app = createApp(App)
  registerPlugins(app)
  app.mount('#app')
}

startApp()
