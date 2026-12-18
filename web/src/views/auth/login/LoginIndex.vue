<script setup lang="ts">
import {ref} from 'vue'
import {useRouter} from 'vue-router'
import {useAuthStore} from '@/stores/auth.ts'
import axiosInstance from '@/axiosInstance.ts'

const username = ref('')
const password = ref('')
const errorMessage = ref('')
const isLoggingIn = ref(false)
const showPassword = ref(false)

const authStore = useAuthStore()
const router = useRouter()

async function login() {
	if (isLoggingIn.value) return

	isLoggingIn.value = true
	errorMessage.value = ''
	let loggedIn = false

	try {
		const response = await axiosInstance.post('/account/login/', {
			username: username.value.trim(),
			password: password.value.trim()
		})
		const {accessToken, refreshToken, id, role} = response.data
		authStore.setTokens(accessToken, refreshToken)
		authStore.setAccount({id: Number(id), username: username.value.trim(), role: role})
		loggedIn = true
	} catch (e: any) {
		errorMessage.value = e.response?.data?.message ?? 'Login failed. Please try again later.'
	} finally {
		isLoggingIn.value = false
	}

	if (loggedIn) {
		await router.push({name: 'dashboard'})
	}
}
</script>

<template>
	<div class="min-h-screen flex flex-col bg-emerald-50">
		<main class="flex-1 flex items-center justify-center px-6">
			<div class="w-full max-w-sm">
				<div class="text-center mb-8">
					<RouterLink to="/" class="inline-block hover:opacity-80 transition-opacity">
						<img src="/favicon.png" alt="Logo" class="w-16 h-16 mx-auto mb-4">
					</RouterLink>
					<h2 class="text-2xl font-bold text-gray-800 mb-2">
						Log in to your account
					</h2>
					<p class="text-sm text-gray-500">
						Enter your username and password below to log in.
					</p>
				</div>

				<!-- Error Alert -->
				<div v-if="errorMessage" class="mb-4 p-3 bg-red-50 border border-red-200 rounded-lg text-red-600 text-sm">
					{{ errorMessage }}
				</div>

				<form @submit.prevent="login" class="space-y-4">
					<div>
						<label class="block text-sm font-medium text-gray-700 mb-1.5">
							Username
						</label>
						<input
								v-model="username"
								type="text"
								placeholder="Username"
								class="w-full px-4 py-2.5 bg-emerald-50/50 border border-emerald-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-500 transition-all duration-200"
								required>
					</div>
					<div>
						<div class="flex items-center justify-between mb-1.5">
							<label class="block text-sm font-medium text-gray-700">
								Password
							</label>
						</div>
						<div class="relative">
							<input
									v-model="password"
									:type="showPassword ? 'text' : 'password'"
									placeholder="Password"
									class="w-full px-4 pr-10 py-2.5 bg-emerald-50/50 border border-emerald-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-500 transition-all duration-200"
									required>
							<button
									type="button"
									@click="showPassword = !showPassword"
									class="absolute inset-y-0 right-4 flex items-center text-gray-500 hover:text-emerald-600 text-xl">
								<i :class="showPassword ? 'bx bx-show' : 'bx bx-hide'" />
							</button>
						</div>

					</div>
					<button
							type="submit"
							class="w-full py-3 bg-emerald-600 text-white font-medium rounded-lg hover:shadow-lg hover:shadow-emerald-500/30 hover:scale-[1.02] transition-all duration-300 disabled:opacity-70 disabled:cursor-not-allowed disabled:hover:scale-100 mt-2"
							:disabled="isLoggingIn">
						<span v-if="!isLoggingIn">
							Log in
						</span>
						<span v-else>
							Logging in...
						</span>
					</button>
				</form>
			</div>
		</main>
	</div>
</template>