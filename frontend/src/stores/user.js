import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  
  const isAdmin = computed(() => user.value?.role === 0)
  const isLibrarian = computed(() => user.value?.role === 1)
  const isReader = computed(() => user.value?.role === 2)
  const canManage = computed(() => user.value?.role === 0 || user.value?.role === 1)
  
  function setAuth(authToken, userData) {
    token.value = authToken
    user.value = userData
    localStorage.setItem('token', authToken)
    localStorage.setItem('user', JSON.stringify(userData))
  }
  
  function updateUser(userData) {
    user.value = { ...user.value, ...userData }
    localStorage.setItem('user', JSON.stringify(user.value))
  }
  
  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }
  
  function getRoleName(role) {
    switch (role) {
      case 0: return 'Administrator'
      case 1: return 'Librarian'
      case 2: return 'Reader'
      default: return 'Unknown'
    }
  }
  
  return {
    token,
    user,
    isLoggedIn,
    isAdmin,
    isLibrarian,
    isReader,
    canManage,
    setAuth,
    updateUser,
    logout,
    getRoleName
  }
})
