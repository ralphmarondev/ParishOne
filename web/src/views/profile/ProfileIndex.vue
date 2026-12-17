<script setup lang="ts">
import {computed, ref} from 'vue'
import MainLayout from '@/layouts/MainLayout.vue'
import {useAuthStore} from '@/stores/auth'
import ChangePasswordModal from '@/views/profile/modals/ChangePasswordModal.vue'

const authStore = useAuthStore()
const account = computed(() => authStore.account)
const showPasswordModal = ref(false)

const fileInput = ref<HTMLInputElement | null>(null)
const imagePreview = ref<string | null>(null)

let imageObjectUrl: string | null = null

const initials = computed(() => {
	const username = account.value?.username?.trim() ?? ''
	return username ? username.charAt(0).toUpperCase() : '?'
})

function openPasswordModal() {
	showPasswordModal.value = true
}

function openImagePicker() {
	fileInput.value?.click()
}

function handleImageChange(event: Event) {
	const target = event.target as HTMLInputElement
	const file = target.files?.[0]

	if (!file) return

	if (!file.type.startsWith('image/')) {
		target.value = ''
		return
	}

	if (file.size > 5 * 1024 * 1024) {
		target.value = ''
		return
	}

	if (imageObjectUrl) URL.revokeObjectURL(imageObjectUrl)

	imageObjectUrl = URL.createObjectURL(file)
	imagePreview.value = imageObjectUrl
}
</script>

<template>
	<MainLayout>
		<div class="mx-auto w-full max-w-3xl">
			<div class="rounded-lg bg-white p-6 shadow-sm sm:p-8">
				<h2 class="text-xl font-semibold text-gray-800">
					My Profile
				</h2>
				<p class="mt-1 text-sm text-gray-500">
					View your account information and manage your security settings.
				</p>

				<div class="mt-8 flex flex-col gap-8 sm:flex-row sm:gap-10">
					<!-- Profile Picture -->
					<div class="flex shrink-0 flex-col items-center sm:items-start">
						<div class="relative h-32 w-32">
							<img v-if="imagePreview"
							     :src="imagePreview"
							     alt="Profile picture"
							     class="h-full w-full rounded-full border border-gray-200 object-cover" />
							<div v-else
							     class="flex h-full w-full items-center justify-center rounded-full bg-emerald-50 text-3xl font-semibold text-emerald-700">
								{{ initials }}
							</div>

							<button
									type="button"
									@click="openImagePicker"
									title="Change profile picture"
									class="absolute bottom-0 right-0 flex h-9 w-9 items-center justify-center rounded-full border-2 border-white bg-emerald-600 text-white shadow-sm transition hover:bg-emerald-700">
								<i class="bx bx-camera text-lg"></i>
							</button>
							<input
									ref="fileInput"
									type="file"
									accept="image/png,image/jpeg,image/webp"
									class="hidden"
									@change="handleImageChange" />
						</div>
						<p class="mt-3 text-center text-xs text-gray-400 sm:text-left">
							JPG, PNG or WEBP. Max 5 MB.
						</p>
					</div>

					<!-- Account Information -->
					<div class="min-w-0 flex-1 space-y-5">
						<div>
							<label class="mb-1 block text-sm font-medium text-gray-700">
								Username
							</label>
							<input
									:value="account?.username || ''"
									type="text"
									class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
									readonly />
							<p class="mt-1 text-xs text-gray-400">
								Your username cannot be changed.
							</p>
						</div>
						<div>
							<label class="mb-1 block text-sm font-medium text-gray-700">
								Account Role
							</label>
							<input
									:value="account?.role || ''"
									type="text"
									class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
									readonly />
							<p class="mt-1 text-xs text-gray-400">
								Your assigned role determines your system access.
							</p>
						</div>
					</div>
				</div>

				<div class="mt-8 flex justify-end border-t border-gray-100 pt-6">
					<button
							type="button"
							@click="openPasswordModal"
							class="rounded-lg bg-emerald-600 px-5 py-2.5 text-sm font-medium text-white transition hover:bg-emerald-700">
						Change Password
					</button>
				</div>
			</div>
		</div>

		<ChangePasswordModal v-model:visible="showPasswordModal" />
	</MainLayout>
</template>