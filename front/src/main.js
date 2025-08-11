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

// MSW 시작 및 앱 마운트
const startApp = async () => {
  // 개발 환경에서 MSW 시작
  if (process.env.NODE_ENV === 'development') {
    await startMocking()
  }

  const app = createApp(App)
  registerPlugins(app)
  app.mount('#app')
}

startApp()
