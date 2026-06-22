import { defineStore } from 'pinia'
import { ref } from 'vue'

export type ThemeType = 'dark' | 'vintage' | 'burgundy' | 'sakura'

const THEME_ORDER: ThemeType[] = ['dark', 'vintage', 'burgundy', 'sakura']

export const useThemeStore = defineStore('theme', () => {
  const savedTheme = localStorage.getItem('app-theme') as ThemeType | null
  const currentTheme = ref<ThemeType>(
    savedTheme && THEME_ORDER.includes(savedTheme) ? savedTheme : 'dark'
  )

  function toggleTheme() {
    const idx = THEME_ORDER.indexOf(currentTheme.value)
    currentTheme.value = THEME_ORDER[(idx + 1) % THEME_ORDER.length]
    localStorage.setItem('app-theme', currentTheme.value)
  }

  function setTheme(theme: ThemeType) {
    currentTheme.value = theme
    localStorage.setItem('app-theme', theme)
  }

  return { currentTheme, toggleTheme, setTheme }
})
