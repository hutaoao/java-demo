import { reactive, computed } from 'vue'

const TOKEN_KEY = 'java-demo-token'
const USER_KEY = 'java-demo-user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch {
    return null
  }
}

const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

export function setAuth(token, user) {
  state.token = token
  state.user = user
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearAuth() {
  state.token = ''
  state.user = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getToken() {
  return state.token
}

export function useAuth() {
  const isAdmin = computed(() => state.user?.role === 'ADMIN')
  const isLoggedIn = computed(() => !!state.token)
  return { state, isAdmin, isLoggedIn }
}
