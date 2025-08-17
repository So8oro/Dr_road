/**
 * plugins/vuetify.js
 *
 * Framework documentation: https://vuetifyjs.com`
 */

// Composables
import { createVuetify } from 'vuetify'
// Styles
import '@mdi/font/css/materialdesignicons.css'
import 'material-design-icons-iconfont/dist/material-design-icons.css'

import 'vuetify/styles'

// Custom light/dark themes focusing on readability (high contrast, clean surfaces)
const brandLight = {
  dark: false,
  colors: {
    primary: '#2563EB',
    secondary: '#7C3AED',
    info: '#0EA5E9',
    success: '#16A34A',
    warning: '#F59E0B',
    error: '#DC2626',
    background: '#F3F4F6',
    surface: '#FFFFFF',
    'surface-variant': '#F8FAFC',
  },
}

const brandDark = {
  dark: true,
  colors: {
    primary: '#60A5FA',
    secondary: '#A78BFA',
    info: '#38BDF8',
    success: '#4ADE80',
    warning: '#FBBF24',
    error: '#F87171',
    background: '#0B1220',
    surface: '#111827',
    'surface-variant': '#1F2937',
  },
}

// https://vuetifyjs.com/en/introduction/why-vuetify/#feature-guides
export default createVuetify({
  theme: {
    defaultTheme: 'brandLight',
    themes: {
      brandLight,
      brandDark,
    },
  },
  defaults: {
    VCard: { rounded: 'lg', elevation: 2 },
    VBtn: { variant: 'flat', color: 'primary', rounded: 'lg' },
    VChip: { variant: 'tonal', density: 'comfortable' },
    VTextField: { variant: 'outlined', density: 'comfortable' },
    VSelect: { variant: 'outlined', density: 'comfortable', menuProps: { maxHeight: 360 } },
  },
})
