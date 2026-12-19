<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import axiosInstance from '@/axiosInstance.ts'
import MainLayout from '@/layouts/MainLayout.vue'
import type {Family} from '@/types/families.ts'
import NewFamilyModal from '@/views/families/modals/NewFamilyModal.vue'
import ViewFamilyModal from '@/views/families/modals/ViewFamilyModal.vue'
import DeleteFamilyModal from '@/views/families/modals/DeleteFamilyModal.vue'
import UpdateFamilyModal from '@/views/families/modals/UpdateFamilyModal.vue'

const families = ref<Family[]>([])
const isLoading = ref(false)
const error = ref<string | null>(null)

const showNewFamilyDialog = ref(false)
const showViewFamilyDialog = ref(false)
const showUpdateFamilyDialog = ref(false)
const showDeleteFamilyDialog = ref(false)

const barangayNames: Record<string, string> = {
	Allig: 'Allig',
	Anninipan: 'Anninipan',
	Atok: 'Atok',
	Bagutong: 'Bagutong',
	Balasi: 'Balasi',
	Balluyan: 'Balluyan',
	Malayugan: 'Malayugan',
	Mallig: 'Mallig',
	MalubibitNorte: 'Malubibit Norte',
	MalubibitSur: 'Malubibit Sur',
	PoblacionEast: 'Poblacion East',
	PoblacionWest: 'Poblacion West',
	SanJose: 'San Jose',
	SantaMaria: 'Santa Maria',
	Tamalunog: 'Tamalunog',
	UpperAtok: 'Upper Atok'
}

const selectedFamilyId = ref(0)
const searchQuery = ref('')

const currentPage = ref(1)
const itemsPerPage = ref(10)

const paginatedData = computed(() => {
	const start = (currentPage.value - 1) * itemsPerPage.value
	const end = start + itemsPerPage.value
	return filteredFamilies.value.slice(start, end)
})

const totalPages = computed(() => {
	return Math.ceil(filteredFamilies.value.length / itemsPerPage.value)
})

const fetchFamilies = async () => {
	isLoading.value = true
	error.value = null
	try {
		const response = await axiosInstance.get('family/')
		families.value = [...response.data].sort((a: Family, b: Family) =>
				a.name.localeCompare(b.name, undefined, {
					sensitivity: 'base'
				})
		)
		currentPage.value = 1
	} catch (err) {
		error.value = 'Failed to load families. Please try again.'
		console.error('Error fetching families:', err)
	} finally {
		isLoading.value = false
	}
}

const handleView = (family: Family) => {
	selectedFamilyId.value = family.id
	showViewFamilyDialog.value = true
}

const handleEdit = (family: Family) => {
	selectedFamilyId.value = family.id
	showUpdateFamilyDialog.value = true
}

const handleDelete = (family: Family) => {
	selectedFamilyId.value = family.id
	showDeleteFamilyDialog.value = true
}

const handleAddNew = () => {
	showNewFamilyDialog.value = true
}

const goToPage = (page: number) => {
	if (page >= 1 && page <= totalPages.value) {
		currentPage.value = page
	}
}

const selectedBarangay = ref('')

const barangays = computed(() => {
	return [...new Set(
			families.value
					.map(family => family.barangay?.trim())
					.filter((barangay): barangay is string => !!barangay)
	)].sort()
})

const filteredFamilies = computed(() => {
	let filtered = [...families.value]

	// Search by code or family name
	if (searchQuery.value.trim()) {
		const query = searchQuery.value.toLowerCase().trim()

		filtered = filtered.filter(item =>
				item.code?.toLowerCase().includes(query) ||
				item.name?.toLowerCase().includes(query)
		)
	}

	// Filter by barangay
	if (selectedBarangay.value) {
		filtered = filtered.filter(item =>
				item.barangay?.trim() === selectedBarangay.value
		)
	}

	return filtered
})

onMounted(() => {
	fetchFamilies()
})
</script>

<template>
	<MainLayout>
		<div class="space-y-4">
			<div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
				<div>
					<h2 class="text-2xl font-bold text-gray-800">Family Management</h2>
					<p class="text-lg text-gray-500 mt-1">Manage all registered families in the system.</p>
				</div>
				<button
						@click="handleAddNew"
						class="inline-flex items-center gap-2 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg transition-colors shadow-sm hover:shadow-md">
					<i class="bx bx-plus-circle text-xl"></i>
					New Family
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
							placeholder="Search by code or family name..."
							class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors">
				</div>

				<!-- Barangay Filter -->
				<div class="relative w-full sm:w-64">
					<i class="bx bx-map absolute left-3 top-1/2 -translate-y-1/2 text-gray-400"></i>
					<select
							v-model="selectedBarangay"
							@change="currentPage = 1"
							class="w-full pl-10 pr-4 py-2 border border-gray-200 rounded-lg bg-white text-gray-600 focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors appearance-none cursor-pointer">
						<option value="">All Barangays</option>
						<option
								v-for="barangay in barangays"
								:key="barangay"
								:value="barangay">
							{{ barangayNames[barangay] }}
						</option>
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
							<th class="w-[15%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Code</th>
							<th class="w-[20%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Name</th>
							<th class="w-[20%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Barangay</th>
							<th class="w-[20%] px-4 py-3 text-left text-sm font-semibold text-gray-700">Landline</th>
							<th class="w-[15%] px-4 py-3 text-left text-sm font-semibold text-gray-700">House No.</th>
							<th class="w-[10%] px-4 py-3 text-center text-sm font-semibold text-gray-700">Actions</th>
						</tr>
						</thead>
						<tbody>
						<tr v-if="isLoading && families.length === 0"
						    class="border-b border-gray-100">
							<td colspan="6" class="px-4 py-8 text-center text-gray-500">
								<i class="bx bx-loader-alt text-4xl block text-gray-300 animate-spin"></i>
								Loading families...
							</td>
						</tr>
						<tr v-else-if="paginatedData.length === 0 && !isLoading"
						    class="border-b border-gray-100">
							<td colspan="6" class="px-4 py-8 text-center text-gray-500">
								<i class="bx bx-data text-4xl block text-gray-300"></i>
								No families found
							</td>
						</tr>
						<tr v-for="family in paginatedData"
						    :key="family.id"
						    class="border-b border-gray-100 hover:bg-emerald-50/50 transition-colors text-md text-gray-500 font-medium">
							<td class="px-4 py-3">
								{{ family.code }}
							</td>
							<td class="px-4 py-3">
								{{ family.name }}
							</td>
							<td class="px-4 py-3">
								{{ barangayNames[family.barangay] }}
							</td>
							<td class="px-4 py-3">
								<span v-if="family.landline">{{ family.landline }}</span>
								<span v-else>N/A</span>
							</td>
							<td class="px-4 py-3">
								{{ family.householdNumber }}
							</td>
							<td class="px-4 py-3 text-center">
								<div class="flex items-center justify-center gap-1">
									<button
											@click="handleView(family)"
											class="py-1.5 px-2 bg-blue-500 text-white hover:bg-blue-600 rounded-lg transition-colors cursor-pointer"
											title="View Details">
										<i class="bx bx-show text-sm"></i>
									</button>
									<button
											@click="handleEdit(family)"
											class="py-1.5 px-2 bg-amber-500 text-white hover:bg-amber-600 rounded-lg transition-colors cursor-pointer"
											title="Edit">
										<i class="bx bx-edit-alt text-sm"></i>
									</button>
									<button
											@click="handleDelete(family)"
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
				<div v-if="filteredFamilies.length > 0"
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

		<NewFamilyModal
				v-model:visible="showNewFamilyDialog"
				@success="fetchFamilies" />

		<ViewFamilyModal
				:id="selectedFamilyId"
				v-model:visible="showViewFamilyDialog" />

		<UpdateFamilyModal
				:id="selectedFamilyId"
				v-model:visible="showUpdateFamilyDialog"
				@success="fetchFamilies" />

		<DeleteFamilyModal
				:id="selectedFamilyId"
				v-model:visible="showDeleteFamilyDialog"
				@success="fetchFamilies" />
	</MainLayout>
</template>