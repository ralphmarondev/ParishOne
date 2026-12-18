<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import {useAuthStore} from '@/stores/auth.ts'
import axiosInstance from '@/axiosInstance.ts'

interface Props {
	visible: boolean
}

interface ChangePassword {
	currentPassword: string
	newPassword: string
	confirmPassword: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
	(e: 'update:visible', value: boolean): void
	(e: 'success'): void
}>()

const authStore = useAuthStore()

const passwordForm = ref<ChangePassword>({
	currentPassword: '',
	newPassword: '',
	confirmPassword: ''
})

interface Errors {
	passwordForm: Record<string, string>
}

const errors = ref<Errors>({
	passwordForm: {}
})

const isUpdating = ref<boolean>(false)
const updateError = ref<string | null>(null)
const showPassword = ref(false)

const dialogVisible = computed({
	get: (): boolean => props.visible,
	set: (value: boolean): void => emit('update:visible', value)
})

const resetForm = (): void => {
	passwordForm.value = {
		currentPassword: '',
		newPassword: '',
		confirmPassword: ''
	}
	errors.value.passwordForm = {}
	updateError.value = null
}

function validateForm() {
	errors.value.passwordForm = {}
	const form = passwordForm.value

	if (!form.currentPassword.trim()) {
		errors.value.passwordForm.currentPassword = 'Current password is required.'
	}

	if (!form.newPassword.trim()) {
		errors.value.passwordForm.newPassword = 'New password is required.'
	}

	if (!form.confirmPassword.trim()) {
		errors.value.passwordForm.confirmPassword = 'Please confirm your new password.'
	} else if (form.newPassword !== form.confirmPassword) {
		errors.value.passwordForm.confirmPassword = 'Passwords do not match.'
	}

	if (
			form.currentPassword &&
			form.newPassword &&
			form.currentPassword === form.newPassword
	) {
		errors.value.passwordForm.newPassword = 'New password must be different from your current password.'
	}

	return Object.keys(errors.value.passwordForm).length === 0
}

async function updatePassword() {
	if (!validateForm()) {
		return
	}

	isUpdating.value = true
	updateError.value = null

	try {
		await axiosInstance.put('account/change-password/', {
			currentPassword: passwordForm.value.currentPassword,
			newPassword: passwordForm.value.newPassword
		})
		emit('success')
		dialogVisible.value = false
		resetForm()
	} catch (err: unknown) {
		const error = err as { response?: { data?: { message?: string } } }
		updateError.value = error.response?.data?.message || 'Failed to update password. Please try again.'
		console.error('Error updating password:', err)
	} finally {
		isUpdating.value = false
	}
}

function handleClose() {
	if (isUpdating.value) return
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
							Change Password
						</h4>
						<p class="text-sm text-gray-500">
							Update your account password.
						</p>
					</div>
					<button
							@click="handleClose"
							:disabled="isUpdating"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-2xl"></i>
					</button>
				</div>

				<div class="md:hidden flex items-center justify-between px-3 py-2 border-b border-gray-200 shrink-0">
					<h4 class="text-sm font-semibold text-gray-800">
						Change Password
					</h4>
					<button
							type="button"
							@click="handleClose"
							:disabled="isUpdating"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-xl"></i>
					</button>
				</div>

				<form @submit.prevent="updatePassword" class="flex flex-col flex-1 min-h-0 overflow-hidden">
					<div class="flex-1 min-h-0 overflow-y-auto px-3 sm:px-4 md:px-6 py-3 sm:py-4">
						<div v-if="updateError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ updateError }}
						</div>
						<div class="space-y-3 sm:space-y-4">
							<div class="grid grid-cols-1 gap-3 sm:gap-4">
								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Current Password <span class="text-red-500">*</span>
									</label>
									<div class="relative">
										<input
												v-model="passwordForm.currentPassword"
												:type="showPassword ? 'text' : 'password'"
												placeholder="Enter current password"
												class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
												:class="errors.passwordForm.currentPassword ? 'border-red-500' : 'border-gray-300'"
												required>
										<button
												type="button"
												@click="showPassword = !showPassword"
												class="absolute inset-y-0 right-4 flex items-center text-gray-500 hover:text-emerald-600 text-xl">
											<i :class="showPassword ? 'bx bx-show' : 'bx bx-hide'" />
										</button>
									</div>
									<p v-if="errors.passwordForm.currentPassword" class="mt-1 text-xs text-red-500">
										{{ errors.passwordForm.currentPassword }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										New Password <span class="text-red-500">*</span>
									</label>
									<div class="relative">
										<input
												v-model="passwordForm.newPassword"
												:type="showPassword ? 'text' : 'password'"
												placeholder="Enter new password"
												class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
												:class="errors.passwordForm.newPassword ? 'border-red-500' : 'border-gray-300'"
												required>
										<button
												type="button"
												@click="showPassword = !showPassword"
												class="absolute inset-y-0 right-4 flex items-center text-gray-500 hover:text-emerald-600 text-xl">
											<i :class="showPassword ? 'bx bx-show' : 'bx bx-hide'" />
										</button>
									</div>
									<p v-if="errors.passwordForm.newPassword" class="mt-1 text-xs text-red-500">
										{{ errors.passwordForm.newPassword }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Confirm Password <span class="text-red-500">*</span>
									</label>
									<div class="relative">
										<input
												v-model="passwordForm.confirmPassword"
												:type="showPassword ? 'text' : 'password'"
												placeholder="Confirm new password"
												class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
												:class="errors.passwordForm.confirmPassword ? 'border-red-500' : 'border-gray-300'"
												required>
										<button
												type="button"
												@click="showPassword = !showPassword"
												class="absolute inset-y-0 right-4 flex items-center text-gray-500 hover:text-emerald-600 text-xl">
											<i :class="showPassword ? 'bx bx-show' : 'bx bx-hide'" />
										</button>
									</div>
									<p v-if="errors.passwordForm.confirmPassword" class="mt-1 text-xs text-red-500">
										{{ errors.passwordForm.confirmPassword }}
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
									:disabled="isUpdating"
									class="hidden sm:inline-block px-3 sm:px-4 py-2 text-xs sm:text-sm font-medium text-gray-700 hover:bg-gray-100 rounded-lg transition-colors disabled:opacity-50">
								Cancel
							</button>

							<button
									type="submit"
									:disabled="isUpdating"
									class="px-6 sm:px-8 py-2 text-xs sm:text-sm font-medium text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1">
								<i v-if="isUpdating" class="bx bx-loader-alt animate-spin"></i>
								<span>{{ isUpdating ? 'Updating...' : 'Update' }}</span>
							</button>
						</div>
					</div>
				</form>
			</div>
		</div>
	</div>
</template>