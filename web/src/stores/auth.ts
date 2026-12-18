import {computed, ref} from 'vue'
import {defineStore} from 'pinia'
import type {Account} from '@/types/accounts'
import axiosInstance from '@/axiosInstance.ts'
import router from '@/router'

export const useAuthStore = defineStore('auth-store', () => {
	const accessToken = ref<string | null>(null)
	const refreshToken = ref<string | null>(null)
	const account = ref<Account | null>(null)
	const isAuthenticated = computed(() => !!accessToken.value)

	function setAccount(_account: Account) {
		account.value = _account
		if (_account.id) {
			localStorage.setItem('account_id', `${_account.id}`)
		}
	}

	function setTokens(_accessToken: string, _refreshToken?: string) {
		accessToken.value = _accessToken
		if (_refreshToken) {
			refreshToken.value = _refreshToken
		}

		localStorage.setItem('access_token', _accessToken)
		if (_refreshToken) {
			localStorage.setItem('refresh_token', _refreshToken)
		}
	}

	function loadTokens() {
		accessToken.value = localStorage.getItem('access_token')
		refreshToken.value = localStorage.getItem('refresh_token')
	}

	async function loadAccount() {
		const accountId = localStorage.getItem('account_id')

		if (!accountId || !accessToken.value) {
			await logout()
			return
		}
		try {
			const {data} = await axiosInstance.get<Account>(`account/${accountId}/`)
			console.log(data)
			account.value = data
		} catch (error) {
			console.error('Failed to load account:', error)
			await logout()
		}
	}

	async function logout() {
		accessToken.value = null
		refreshToken.value = null
		account.value = null

		localStorage.removeItem('access_token')
		localStorage.removeItem('refresh_token')
		localStorage.removeItem('account_id')

		await router.replace({name: 'login'})
	}

	return {
		accessToken,
		refreshToken,
		account,
		isAuthenticated,
		setTokens,
		setAccount,
		loadTokens,
		loadAccount,
		logout
	}
})
