<script setup lang="ts">
import {computed, ref} from 'vue'
import MainLayout from '@/layouts/MainLayout.vue'
import {useAuthStore} from '@/stores/auth'
import ChangePasswordModal from '@/views/profile/modals/ChangePasswordModal.vue'

const authStore = useAuthStore()
const account = computed(() => authStore.account)
const showPasswordModal = ref(false)

function openPasswordModal() {
	showPasswordModal.value = true
}
</script>

<template>
	<MainLayout>
		<div class="max-w-3xl space-y-6">
			<div>
				<h2 class="text-2xl font-bold text-gray-800">
					My Profile
				</h2>
				<p class="text-sm text-gray-500 mt-1">
					View your account information and manage your security settings.
				</p>
			</div>

			<!-- Account Information -->
			<section class="bg-white rounded-lg shadow-sm">
				<div class="p-5">
					<h3 class="font-semibold text-gray-800">
						Account Information
					</h3>
					<p class="text-sm text-gray-500 mt-1">
						Your ParishOne account details.
					</p>
				</div>

				<div class="px-5 pb-5">
					<div class="flex items-center gap-4 mb-6">
						<div class="w-14 h-14 rounded-full bg-emerald-50 flex items-center justify-center">
							<i class="bx bx-user text-3xl text-emerald-600"></i>
						</div>
						<div>
							<p class="font-semibold text-gray-800">
								{{ account?.username || 'Unknown User' }}
							</p>
							<p class="text-sm text-gray-500">
								{{ account?.role || 'No role assigned' }}
							</p>
						</div>
					</div>

					<div class="grid grid-cols-1 sm:grid-cols-2 gap-5 border-t border-gray-100 pt-5">
						<div>
							<p class="text-xs text-gray-500 mb-1">Username</p>
							<p class="text-sm font-medium text-gray-800">
								{{ account?.username || '-' }}
							</p>
						</div>
						<div>
							<p class="text-xs text-gray-500 mb-1">Account Role</p>
							<p class="text-sm font-medium text-gray-800">
								{{ account?.role || '-' }}
							</p>
						</div>
					</div>
				</div>
			</section>

			<!-- Security -->
			<section class="bg-white rounded-lg shadow-sm">
				<div class="p-5">
					<h3 class="font-semibold text-gray-800">
						Security
					</h3>
					<p class="text-sm text-gray-500 mt-1">
						Manage your account security.
					</p>
				</div>

				<div class="px-5 pb-5">
					<div class="flex items-center justify-between gap-4">
						<div class="flex items-center gap-3">
							<div class="w-10 h-10 rounded-lg bg-emerald-50 flex items-center justify-center">
								<i class="bx bx-lock-alt text-xl text-emerald-600"></i>
							</div>
							<div>
								<p class="text-sm font-medium text-gray-800">
									Password
								</p>
								<p class="text-xs text-gray-500 mt-1">
									Keep your account secure by updating your password.
								</p>
							</div>
						</div>

						<button
								@click="openPasswordModal"
								class="shrink-0 px-4 py-2 text-sm font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 rounded-lg transition-colors">
							Change Password
						</button>
					</div>
				</div>
			</section>
		</div>
		<ChangePasswordModal v-model:visible="showPasswordModal" />
	</MainLayout>
</template>