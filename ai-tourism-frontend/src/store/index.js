import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    token: localStorage.getItem('token') || '',
    refreshToken: localStorage.getItem('refreshToken') || '',
    chatHistory: [],
    theme: localStorage.getItem('theme') || 'auto'
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
      localStorage.setItem('user', JSON.stringify(user))
    },
    SET_TOKEN(state, token) {
      state.token = token
      localStorage.setItem('token', token)
    },
    SET_REFRESH_TOKEN(state, refreshToken) {
      state.refreshToken = refreshToken
      localStorage.setItem('refreshToken', refreshToken)
    },
    CLEAR_AUTH(state) {
      state.user = null
      state.token = ''
      state.refreshToken = ''
      localStorage.removeItem('user')
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
    },
    ADD_CHAT_MESSAGE(state, message) {
      state.chatHistory.push(message)
    },
    CLEAR_CHAT_HISTORY(state) {
      state.chatHistory = []
    },
    SET_THEME(state, theme) {
      state.theme = theme
      localStorage.setItem('theme', theme)
      document.documentElement.setAttribute('data-theme', theme)
    }
  },
  actions: {
    login({ commit }, { user, token, refreshToken }) {
      commit('SET_USER', user)
      commit('SET_TOKEN', token)
      if (refreshToken) {
        commit('SET_REFRESH_TOKEN', refreshToken)
      }
    },
    logout({ commit }) {
      commit('CLEAR_AUTH')
    },
    setTheme({ commit }, theme) {
      commit('SET_THEME', theme)
    },
    toggleTheme({ commit, state }) {
      const newTheme = state.theme === 'light' ? 'dark' : 'light'
      commit('SET_THEME', newTheme)
    },
    refreshToken({ commit, state }) {
      return new Promise((resolve, reject) => {
        if (!state.refreshToken) {
          reject(new Error('No refresh token'))
          return
        }

        fetch('/api/auth/refresh', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify({
            refreshToken: state.refreshToken
          })
        })
        .then(res => res.json())
        .then(data => {
          if (data.code === 200) {
            commit('SET_TOKEN', data.data.token)
            resolve(data.data.token)
          } else {
            reject(new Error(data.message))
          }
        })
        .catch(err => {
          commit('CLEAR_AUTH')
          reject(err)
        })
      })
    }
  },
  getters: {
    isLoggedIn: state => !!state.token,
    currentUser: state => state.user,
    getUserInfo: state => state.user,
    isDarkTheme: state => state.theme === 'dark' || (state.theme === 'auto' && window.matchMedia('(prefers-color-scheme: dark)').matches),
    currentTheme: state => state.theme,
    resolvedTheme: state => {
      if (state.theme === 'auto') {
        return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
      }
      return state.theme
    }
  }
})