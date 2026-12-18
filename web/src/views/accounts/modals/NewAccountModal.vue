<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import axiosInstance from '@/axiosInstance.ts'
import type {AccountDto} from '@/types/accounts.ts'

interface Props {
	visible: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
	(e: 'update:visible', value: boolean): void
	(e: 'success'): void
}>()

const accountForm = ref<AccountDto>({
	id: 0,
	username: '',
	role: 0,
	password: '',
	confirmPassword: ''
})

interface Errors {
	account: Record<string, string>
}

const errors = ref<Errors>({
	account: {}
})

const isSubmitting = ref<boolean>(false)
const submitError = ref<string | null>(null)
const showPassword = ref(false)

const dialogVisible = computed({
	get: (): boolean => props.visible,
	set: (value: boolean): void => emit('update:visible', value)
})

const resetForm = (): void => {
	accountForm.value = {
		id: 0,
		username: '',
		role: 0,
		password: '',
		confirmPassword: ''
	}
	submitError.value = null
}

function validateForm() {
	errors.value.account = {}
	const account = accountForm.value

	if (!account.username.trim()) {
		errors.value.account.name = 'Username is required.'
	}
	if (account.role === 0) {
		errors.value.account.blockNumber = 'Role is required.'
	}

	if (!account.password.trim()) {
		errors.value.account.barangay = 'Password is required.'
	}

	if (account.confirmPassword.trim() !== account.password.trim()) {
		errors.value.account.city = 'Password did not match.'
	}

	return Object.keys(errors.value.account).length === 0
}

async function handleSubmit() {
	if (!validateForm()) {
		return
	}

	isSubmitting.value = true
	submitError.value = null

	const account = accountForm.value

	try {
		await axiosInstance.post('account/register/', {
			username: account.username,
			roleId: account.role,
			password: account.password
		})
		emit('success')
		dialogVisible.value = false
		resetForm()
	} catch (err: unknown) {
		const error = err as { response?: { data?: { message?: string } } }
		submitError.value = error.response?.data?.message || 'Failed to create account. Please try again.'
		console.error('Error creating account:', err)
	} finally {
		isSubmitting.value = false
	}
}

function handleClose() {
	if (isSubmitting.value) return
	dialogVisible.value = false
	resetForm()
}

watch(() => props.visible, (newVal: boolean): void => {
	if (!newVal) {
		resetForm()
	}
})
</script>

<template>
	<div
			v-if="dialogVisible"
			@click.self="handleClose"
			class="fixed inset-0 z-50 flex items-center justify-center p-2 sm:p-4 bg-black/50 backdrop-blur-sm">
		<div class="bg-white rounded-xl shadow-2xl w-full max-w-md max-h-[90vh] flex flex-col md:flex-row overflow-hidden">
			<div class="flex-1 flex flex-col min-w-0 max-h-[90vh] md:max-h-none">
				<div class="hidden md:flex items-center justify-between px-6 py-4 border-b border-gray-200 shrink-0">
					<div>
						<h4 class="text-lg font-semibold text-gray-800">
							Add New Account
						</h4>
						<p class="text-sm text-gray-500">
							Please fill in the details to continue.
						</p>
					</div>
					<button
							@click="handleClose"
							:disabled="isSubmitting"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-2xl"></i>
					</button>
				</div>

				<div class="md:hidden flex items-center justify-between px-3 py-2 border-b border-gray-200 shrink-0">
					<h4 class="text-sm font-semibold text-gray-800">
						Add New Account
					</h4>
					<button
							type="button"
							@click="handleClose"
							:disabled="isSubmitting"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-xl"></i>
					</button>
				</div>

				<form @submit.prevent="handleSubmit" class="flex flex-col flex-1 min-h-0 overflow-hidden">
					<div class="flex-1 min-h-0 overflow-y-auto px-3 sm:px-4 md:px-6 py-3 sm:py-4">
						<div v-if="submitError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ submitError }}
						</div>
						<div class="space-y-3 sm:space-y-4">
							<div class="grid grid-cols-1 gap-3 sm:gap-4">
								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Username <span class="text-red-500">*</span>
									</label>
									<input
											v-model="accountForm.username"
											type="text"
											placeholder="e.g., someone"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.account.username ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.account.username" class="mt-1 text-xs text-red-500">
										{{ errors.account.username }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										System Role <span class="text-red-500">*</span>
									</label>
									<select
											v-model="accountForm.role"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.account.role ? 'border-red-500' : 'border-gray-300'"
											required>
										<option value="0">Select Role</option>
										<option :value="1">Admin</option>
										<option :value="2">Staff</option>
									</select>
									<p v-if="errors.account.role" class="mt-1 text-xs text-red-500">
										{{ errors.account.role }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Password <span class="text-red-500">*</span>
									</label>
									<div class="relative">
										<input
												v-model="accountForm.password"
												:type="showPassword ? 'text' : 'password'"
												placeholder="e.g., #123abcD***"
												class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
												:class="errors.account.password ? 'border-red-500' : 'border-gray-300'"
												required>
										<button
												type="button"
												@click="showPassword = !showPassword"
												class="absolute inset-y-0 right-4 flex items-center text-gray-500 hover:text-emerald-600 text-xl">
											<i :class="showPassword ? 'bx bx-show' : 'bx bx-hide'" />
										</button>
									</div>
									<p v-if="errors.account.password" class="mt-1 text-xs text-red-500">
										{{ errors.account.blockNumber }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Confirm Password <span class="text-red-500">*</span>
									</label>
									<div class="relative">
										<input
												v-model="accountForm.confirmPassword"
												:type="showPassword ? 'text' : 'password'"
												placeholder="e.g., #123abcD***"
												class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
												:class="errors.account.confirmPassword ? 'border-red-500' : 'border-gray-300'"
												required>
										<button
												type="button"
												@click="showPassword = !showPassword"
												class="absolute inset-y-0 right-4 flex items-center text-gray-500 hover:text-emerald-600 text-xl">
											<i :class="showPassword ? 'bx bx-show' : 'bx bx-hide'" />
										</button>
									</div>
									<p v-if="errors.account.confirmPassword" class="mt-1 text-xs text-red-500">
										{{ errors.account.confirmPassword }}
									</p>
								</div>
							</div>
						</div>
					</div>
					<div class="w-full flex items-center justify-end px-3 sm:px-4 md:px-6 py-3 sm:py-4 border-t border-gray-200 shrink-0">
						<div class="w-full"></div>
						<div class="w-full flex items-center justify-end gap-2 sm:gap-3">
							<button
									type="button"
									@click="handleClose"
									:disabled="isSubmitting"
									class="hidden sm:inline-block px-3 sm:px-4 py-2 text-xs sm:text-sm font-medium text-gray-700 hover:bg-gray-100 rounded-lg transition-colors disabled:opacity-50">
								Cancel
							</button>

							<button
									type="submit"
									class="px-6 sm:px-8 py-2 text-xs sm:text-sm font-medium text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1">
								<i v-if="isSubmitting" class="bx bx-loader-alt animate-spin"></i>
								<span>{{ isSubmitting ? 'Saving...' : 'Save' }}</span>
							</button>
						</div>
					</div>
				</form>
			</div>
		</div>
	</div>
</template>