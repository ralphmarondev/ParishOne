<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import axiosInstance from '@/axiosInstance.ts'
import MainLayout from '@/layouts/MainLayout.vue'
import type {Account} from '@/types/accounts.ts'
import NewAccountModal from '@/views/accounts/modals/NewAccountModal.vue'
import ViewAccountModal from '@/views/accounts/modals/ViewAccountModal.vue'
import DeleteAccountModal from '@/views/accounts/modals/DeleteAccountModal.vue'
import UpdateAccountModal from '@/views/accounts/modals/UpdateAccountModal.vue'

const accounts = ref<Account[]>([])
const isLoading = ref(false)
const error = ref<string | null>(null)

const showNewAccountDialog = ref(false)
const showViewAccountDialog = ref(false)
const showUpdateAccountDialog = ref(false)
const showDeleteAccountDialog = ref(false)

const selectedAccountId = ref(0)
const searchQuery = ref('')
const selectedRole = ref('')

const currentPage = ref(1)
const itemsPerPage = ref(10)

const filteredAccounts = computed(() => {
	let filtered = [...accounts.value]

	// Search by username
	if (searchQuery.value.trim()) {
		const query = searchQuery.value.toLowerCase().trim()
		filtered = filtered.filter(item =>
				item.username.toLowerCase().includes(query)
		)
	}

	// Filter by role
	if (selectedRole.value) {
		filtered = filtered.filter(item =>
				item.role === selectedRole.value
		)
	}

	return filtered.sort((a, b) => {
		const roleOrder: Record<string, number> = {
			Administrator: 1,
			Staff: 2
		}

		const roleComparison = (roleOrder[a.role] ?? 99) - (roleOrder[b.role] ?? 99)

		if (roleComparison !== 0) {
			return roleComparison
		}

		return a.username.localeCompare(b.username, undefined, {
			sensitivity: 'base'
		})
	})
})

const paginatedData = computed(() => {
	const start = (currentPage.value - 1) * itemsPerPage.value
	const end = start + itemsPerPage.value
	return filteredAccounts.value.slice(start, end)
})

const totalPages = computed(() => {
	return Math.ceil(filteredAccounts.value.length / itemsPerPage.value)
})

const fetchAccounts = async () => {
	isLoading.value = true
	error.value = null
	try {
		const response = await axiosInstance.get('account/')
		accounts.value = response.data
		currentPage.value = 1
	} catch (err) {
		error.value = 'Failed to load accounts. Please try again.'
		console.error('Error fetching accounts:', err)
	} finally {
		isLoading.value = false
	}
}

const handleView = (account: Account) => {
	selectedAccountId.value = account.id
	showViewAccountDialog.value = true
}

const handleEdit = (account: Account) => {
	selectedAccountId.value = account.id
	showUpdateAccountDialog.value = true
}

const handleDelete = (account: Account) => {
	selectedAccountId.value = account.id
	showDeleteAccountDialog.value = true
}

const handleAddNew = () => {
	showNewAccountDialog.value = true
}

const goToPage = (page: number) => {
	if (page >= 1 && page <= totalPages.value) {
		currentPage.value = page
	}
}

onMounted(() => {
	fetchAccounts()
})
</script>

<template>
	<MainLayout>
		<div class="space-y-4">
			<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
				<div>
					<h2 class="text-2xl font-bold text-gray-800">Account Management</h2>
					<p class="text-sm text-gray-500 mt-1">Manage all registered accounts in the system.</p>
				</div>
				<button
						@click="handleAddNew"
						class="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg transition-colors shadow-sm hover:shadow-md">
					<i class="bx bx-plus-circle text-xl"></i>
					New Account
				</button>
			</div>

			<div class="flex flex-col sm:flex-row gap-3">
				<!-- Search -->
				<div class="relative flex-1">
					<i class="bx bx-search absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
					<input
							v-model="searchQuery"
							@input="currentPage = 1"
							type="text"
							placeholder="Search by username..."
							class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors">
				</div>

				<!-- Role Filter -->
				<div class="relative w-full sm:w-64">
					<i class="bx bx-user-circle absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
					<select
							v-model="selectedRole"
							@change="currentPage = 1"
							class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg bg-white text-gray-600 focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors appearance-none cursor-pointer">
						<option value="">All Roles</option>
						<option value="Administrator">Administrator</option>
						<option value="Staff">Staff</option>
					</select>
					<i class="bx bx-chevron-down absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 pointer-events-none"></i>
				</div>
			</div>

			<!-- Data Table -->
			<div class="bg-white rounded-lg shadow-sm border border-emerald-100 overflow-hidden">
				<div class="overflow-x-auto">
					<table class="w-full">
						<thead class="bg-emerald-50 border-b border-emerald-100">
						<tr>
							<th class="w-[10%] px-4 py-3 text-left text-sm font-semibold text-gray-700">No.</th>
							<th class="w-[40%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Username</th>
							<th class="w-[40%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Role</th>
							<th class="w-[10%] px-4 py-3 text-center text-sm font-semibold text-gray-700">Actions</th>
						</tr>
						</thead>
						<tbody>
						<tr v-if="isLoading && accounts.length === 0"
						    class="border-b border-gray-100">
							<td colspan="6" class="px-4 py-8 text-center text-gray-500">
								<i class="bx bx-loader-alt text-4xl block text-gray-300 animate-spin"></i>
								Loading accounts...
							</td>
						</tr>
						<tr v-else-if="paginatedData.length === 0 && !isLoading"
						    class="border-b border-gray-100">
							<td colspan="6" class="px-4 py-8 text-center text-gray-500">
								<i class="bx bx-data text-4xl block text-gray-300"></i>
								No accounts found
							</td>
						</tr>
						<tr v-for="(account, index) in paginatedData"
						    :key="account.id"
						    class="border-b border-gray-100 hover:bg-emerald-50/50 transition-colors text-md text-gray-500 font-medium">
							<td class="px-4 py-3">
								{{ (currentPage - 1) * itemsPerPage + index + 1 }}
							</td>
							<td class="px-4 py-3">
								{{ account.username }}
							</td>
							<td class="px-4 py-3">
								{{ account.role }}
							</td>
							<td class="px-4 py-3 text-center">
								<div class="flex items-center justify-center gap-1">
									<button
											@click="handleView(account)"
											class="py-1.5 px-2 bg-blue-500 text-white hover:bg-blue-600 rounded-lg transition-colors cursor-pointer"
											title="View Details">
										<i class="bx bx-show text-sm"></i>
									</button>
									<button
											@click="handleEdit(account)"
											class="py-1.5 px-2 bg-amber-500 text-white hover:bg-amber-600 rounded-lg transition-colors cursor-pointer"
											title="Edit">
										<i class="bx bx-edit-alt text-sm"></i>
									</button>
									<button
											@click="handleDelete(account)"
											class="py-1.5 px-2 bg-red-500 text-white hover:bg-red-600 rounded-lg transition-colors cursor-pointer"
											title="Delete">
										<i class="bx bx-trash text-sm"></i>
									</button>
								</div>
							</td>
						</tr>
						</tbody>
					</table>
				</div>

				<!-- Pagination -->
				<div v-if="totalPages > 1"
				     class="px-4 py-3 bg-emerald-50/50 border-t border-emerald-100 flex flex-col sm:flex-row items-center justify-between gap-3">
					<div class="text-sm text-gray-600">
						Page {{ currentPage }} of {{ totalPages }}
					</div>
					<div class="flex gap-1 flex-wrap justify-center">
						<button
								@click="goToPage(1)"
								:disabled="currentPage === 1"
								class="px-3 py-1 rounded-lg border border-gray-200 bg-white hover:bg-emerald-50 hover:border-emerald-300 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:bg-white transition-colors text-sm">
							<i class="bx bx-chevrons-left"></i>
						</button>
						<button
								@click="goToPage(currentPage - 1)"
								:disabled="currentPage === 1"
								class="px-3 py-1 rounded-lg border border-gray-200 bg-white hover:bg-emerald-50 hover:border-emerald-300 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:bg-white transition-colors">
							<i class="bx bx-chevron-left"></i>
						</button>
						<button
								v-for="page in totalPages"
								:key="page"
								@click="goToPage(page)"
								class="px-3 py-1 rounded-lg border transition-colors text-sm min-w-8"
								:class="[
                page === currentPage
                  ? 'bg-emerald-600 text-white border-emerald-600'
                  : 'bg-white border-gray-200 hover:bg-emerald-50 hover:border-emerald-300'
              ]">
							{{ page }}
						</button>
						<button
								@click="goToPage(currentPage + 1)"
								:disabled="currentPage === totalPages"
								class="px-3 py-1 rounded-lg border border-gray-200 bg-white hover:bg-emerald-50 hover:border-emerald-300 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:bg-white transition-colors">
							<i class="bx bx-chevron-right"></i>
						</button>
						<button
								@click="goToPage(totalPages)"
								:disabled="currentPage === totalPages"
								class="px-3 py-1 rounded-lg border border-gray-200 bg-white hover:bg-emerald-50 hover:border-emerald-300 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:bg-white transition-colors text-sm">
							<i class="bx bx-chevrons-right"></i>
						</button>
					</div>
				</div>

				<!-- Items per page selector -->
				<div v-if="filteredAccounts.length > 0"
				     class="px-4 py-2 bg-gray-50 border-t border-gray-100 flex items-center justify-end gap-2 text-sm text-gray-600">
					<label for="itemsPerPage" class="text-sm">Show:</label>
					<select
							id="itemsPerPage"
							v-model="itemsPerPage"
							@change="currentPage = 1"
							class="border border-gray-200 rounded-lg px-2 py-1 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-200">
						<option :value="5">5</option>
						<option :value="10">10</option>
						<option :value="25">25</option>
						<option :value="50">50</option>
					</select>
					<span class="text-sm text-gray-500">per page</span>
				</div>
			</div>
		</div>

		<NewAccountModal
				v-model:visible="showNewAccountDialog"
				@success="fetchAccounts" />

		<ViewAccountModal
				:id="selectedAccountId"
				v-model:visible="showViewAccountDialog" />

		<UpdateAccountModal
				:id="selectedAccountId"
				v-model:visible="showUpdateAccountDialog"
				@success="fetchAccounts" />

		<DeleteAccountModal
				:id="selectedAccountId"
				v-model:visible="showDeleteAccountDialog"
				@success="fetchAccounts" />
	</MainLayout>
</template>