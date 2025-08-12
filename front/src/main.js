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

// 앱 마운트 (MSW 비사용)
const app = createApp(App)
registerPlugins(app)
app.mount('#app')
