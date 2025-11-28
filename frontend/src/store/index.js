import { createStore } from 'vuex'
import { getToken, setToken, removeToken } from '@/utils/auth'

const store = createStore({
  state: {
    token: getToken(),
    user: null,
    isMobile: false
  },
  
  getters: {
    token: state => state.token,
    user: state => state.user,
    isMobile: state => state.isMobile,
    isLoggedIn: state => !!state.token
  },
  
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      setToken(token)
    },
    
    SET_USER(state, user) {
      state.user = user
    },
    
    SET_MOBILE(state, isMobile) {
      state.isMobile = isMobile
    },
    
    CLEAR_USER(state) {
      state.token = ''
      state.user = null
      removeToken()
    }
  },
  
  actions: {
    // 设置token
    setToken({ commit }, token) {
      commit('SET_TOKEN', token)
    },
    
    // 设置用户信息
    setUser({ commit }, user) {
      commit('SET_USER', user)
    },
    
    // 设置移动端状态
    setMobile({ commit }, isMobile) {
      commit('SET_MOBILE', isMobile)
    },
    
    // 退出登录
    logout({ commit }) {
      commit('CLEAR_USER')
    }
  }
})

export default store