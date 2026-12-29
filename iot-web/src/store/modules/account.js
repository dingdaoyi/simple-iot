import { defineStore } from 'pinia'
import { getItem, removeItem, setItem } from '@/utils/storage' // getItem和setItem是封装的操作localStorage的方法

export const TOKEN = 'VEA-TOKEN'

export const useAccountStore = defineStore({
  id: 'account',
  state: () => ({
    authorization: getItem(TOKEN),
    userinfo: null,
    menuData: [], // 树列表
  }),
  getters: {
    readOnly: state => state.authorization?.readOnly === true,
    demoWorkflow: state => state.authorization?.demo === true && state.authorization?.readOnly === false,
  },
  actions: {
    setToken(data) {
      this.authorization = data
      // 保存到localStorage
      setItem(TOKEN, data)
    },
    clearToken() {
      this.authorization = {}
      this.userinfo = null
      removeItem(TOKEN)
    },
  },
})
