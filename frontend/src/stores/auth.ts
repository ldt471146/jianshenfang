import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

export interface UserInfo {
  id: number
  username: string
  realName: string
  role: 'ADMIN' | 'USER' | 'COACH'
}

const TOKEN_KEY = 'gym-token'
const USER_KEY = 'gym-user'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref<UserInfo | null>(localStorage.getItem(USER_KEY) ? JSON.parse(localStorage.getItem(USER_KEY) as string) : null)

  const isLoggedIn = computed(() => Boolean(token.value))

  function setAuth(nextToken: string, nextUser: UserInfo) {
    token.value = nextToken
    userInfo.value = nextUser
    localStorage.setItem(TOKEN_KEY, nextToken)
    localStorage.setItem(USER_KEY, JSON.stringify(nextUser))
  }

  function clearAuth() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setAuth,
    clearAuth,
  }
})
