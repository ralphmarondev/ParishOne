<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import axiosInstance from '@/axiosInstance.ts'
import MainLayout from '@/layouts/MainLayout.vue'
import type {Member} from '@/types/members.ts'
import NewMemberModal from '@/views/families/members/modals/NewMemberModal.vue'
import {useLayoutStore} from '@/stores/layout.ts'
import {useRoute} from 'vue-router'
import type {Family} from '@/types/families.ts'
import ViewMemberModal from '@/views/families/members/modals/ViewMemberModal.vue'
import DeleteMemberModal from '@/views/families/members/modals/DeleteMemberModal.vue'
import UpdateMemberModal from '@/views/families/members/modals/UpdateMemberModal.vue'

const layoutStore = useLayoutStore()
const route = useRoute()
const familyId = Number(route.params.id)

const family = ref<Family>({
	id: 0,
	code: '',
	name: '',
	blockNumber: '',
	barangay: '',
	city: 'Flora',
	province: 'Apayao',
	landline: '',
	householdNumber: ''
})

const members = ref<Member[]>([])
const isLoading = ref(false)
const error = ref<string | null>(null)

const showNewMemberDialog = ref(false)
const showViewMemberDialog = ref(false)
const showUpdateMemberDialog = ref(false)
const showDeleteMemberDialog = ref(false)

const selectedMemberId = ref(0)
const searchQuery = ref('')

const currentPage = ref(1)
const itemsPerPage = ref(10)

const filteredMember = computed(() => {
	let filtered = members.value

	if (searchQuery.value.trim()) {
		const query = searchQuery.value.toLowerCase().trim()
		filtered = filtered.filter(item => {
			return `${item.firstName} ${item.lastName}`
					.toLowerCase()
					.includes(query)
		})
	}

	return filtered
})

const paginatedData = computed(() => {
	const start = (currentPage.value - 1) * itemsPerPage.value
	const end = start + itemsPerPage.value
	return filteredMember.value.slice(start, end)
})

const totalPages = computed(() => {
	return Math.ceil(filteredMember.value.length / itemsPerPage.value)
})

async function fetchData() {
	isLoading.value = true
	error.value = null

	try {
		const response = await axiosInstance.get(`family/${familyId}/`)
		family.value = response.data
	} catch (err) {
		error.value = 'Failed to load family details. Please try again.'
		console.error('Error fetching family details:', err)
		isLoading.value = false
		return
	}

	try {
		const response = await axiosInstance.get(`member/family/${familyId}/`)

		const relationshipOrder: Record<string, number> = {
			Self: 1,
			Spouse: 2,
			Child: 3
		}

		members.value = [...response.data].sort((a: Member, b: Member) => {
			const orderA = relationshipOrder[a.relationshipToHead] ?? 4
			const orderB = relationshipOrder[b.relationshipToHead] ?? 4

			// Sort by relationship first
			if (orderA !== orderB) {
				return orderA - orderB
			}

			// Sort children by birthday (oldest first)
			if (a.relationshipToHead === 'Child' &&
					b.relationshipToHead === 'Child') {
				return new Date(a.dateOfBirth).getTime() -
						new Date(b.dateOfBirth).getTime()
			}

			return 0
		})

		currentPage.value = 1
	} catch (err) {
		error.value = 'Failed to load members. Please try again.'
		console.error('Error fetching members:', err)
	} finally {
		isLoading.value = false
	}
}

function formatDate(date: string) {
	if (!date) return ''

	return new Date(`${date}T00:00:00`).toLocaleDateString('en-US', {
		month: 'short',
		day: 'numeric',
		year: 'numeric'
	})
}

const handleView = (member: Member) => {
	selectedMemberId.value = member.id
	showViewMemberDialog.value = true
}

const handleEdit = (member: Member) => {
	selectedMemberId.value = member.id
	showUpdateMemberDialog.value = true
}

const handleDelete = (member: Member) => {
	selectedMemberId.value = member.id
	showDeleteMemberDialog.value = true
}

const handleAddNew = () => {
	showNewMemberDialog.value = true
}

const goToPage = (page: number) => {
	if (page >= 1 && page <= totalPages.value) {
		currentPage.value = page
	}
}

onMounted(() => {
	fetchData()
})

onMounted(() => {
	layoutStore.setCurrentPage('Families / Members')
})
</script>

<template>
	<MainLayout>
		<div class="space-y-4">
			<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
				<div>
					<h2 class="text-2xl font-bold text-gray-800">Members Management</h2>
					<p class="text-lg text-gray-500 mt-1">
						Manage
						<span class="bg-emerald-200 font-mono py-1 px-2 rounded">{{ family.name }}</span>
						family members.
					</p>
				</div>
				<button
						@click="handleAddNew"
						class="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg transition-colors shadow-sm hover:shadow-md">
					<i class="bx bx-plus-circle text-xl"></i>
					New Member
				</button>
			</div>

			<div class="z-0">
				<div class="flex relative">
					<i class="bx bx-search absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
					<input
							v-model="searchQuery"
							type="text"
							placeholder="Search by member name..."
							class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors">
				</div>
			</div>

			<!-- Data Table -->
			<div class="bg-white rounded-lg shadow-sm border border-emerald-100 overflow-hidden">
				<div class="overflow-x-auto">
					<table class="w-full">
						<thead class="bg-emerald-50 border-b border-emerald-100">
						<tr>
							<th class="w-[25%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Full Name</th>
							<th class="w-[15%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Phone No.</th>
							<th class="w-[15%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Birthday</th>
							<th class="w-[15%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Relation</th>
							<th class="w-[20%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Religion</th>
							<th class="w-[10%] px-4 py-3 text-center text-sm font-semibold text-gray-700">Actions</th>
						</tr>
						</thead>
						<tbody>
						<tr v-if="isLoading && members.length === 0"
						    class="border-b border-gray-100">
							<td colspan="6" class="px-4 py-8 text-center text-gray-500">
								<i class="bx bx-loader-alt text-4xl block text-gray-300 animate-spin"></i>
								Loading members...
							</td>
						</tr>
						<tr v-else-if="paginatedData.length === 0 && !isLoading"
						    class="border-b border-gray-100">
							<td colspan="6" class="px-4 py-8 text-center text-gray-500">
								<i class="bx bx-data text-4xl block text-gray-300"></i>
								No members found
							</td>
						</tr>
						<tr v-for="member in paginatedData"
						    :key="member.id"
						    class="border-b border-gray-100 hover:bg-emerald-50/50 transition-colors text-md text-gray-500 font-medium">
							<td class="px-4 py-3">
								{{ member.firstName + ' ' + member.lastName }}
							</td>
							<td class="px-4 py-3">
								<span v-if="member.phoneNumber">{{ member.phoneNumber }}</span>
								<span v-else>N/A</span>
							</td>
							<td class="px-4 py-3">
								{{ formatDate(member.dateOfBirth) }}
							</td>
							<td class="px-4 py-3">
								<span v-if="member.relationshipToHead === 'Self'">Head</span>
								<span v-else>{{ member.relationshipToHead }}</span>
							</td>
							<td class="px-4 py-3">
								{{ member.religion }}
							</td>
							<td class="px-4 py-3 text-center">
								<div class="flex items-center justify-center gap-1">
									<button
											@click="handleView(member)"
											class="py-1.5 px-2 bg-blue-500 text-white hover:bg-blue-600 rounded-lg transition-colors cursor-pointer"
											title="View Details">
										<i class="bx bx-show text-sm"></i>
									</button>
									<button
											@click="handleEdit(member)"
											class="py-1.5 px-2 bg-amber-500 text-white hover:bg-amber-600 rounded-lg transition-colors cursor-pointer"
											title="Edit">
										<i class="bx bx-edit-alt text-sm"></i>
									</button>
									<button
											@click="handleDelete(member)"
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
				<div v-if="filteredMember.length > 0"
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

		<NewMemberModal
				:id="familyId"
				v-model:visible="showNewMemberDialog"
				@success="fetchData" />

		<ViewMemberModal
				:id="selectedMemberId"
				v-model:visible="showViewMemberDialog"
				@success="fetchData" />

		<UpdateMemberModal
				:id="selectedMemberId"
				v-model:visible="showUpdateMemberDialog"
				@success="fetchData" />

		<DeleteMemberModal
				:id="selectedMemberId"
				v-model:visible="showDeleteMemberDialog"
				@success="fetchData" />
	</MainLayout>
</template>