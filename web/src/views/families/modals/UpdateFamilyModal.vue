<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import axiosInstance from '@/axiosInstance.ts'
import type {Family} from '@/types/families.ts'

interface Props {
	id: number
	visible: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
	(e: 'update:visible', value: boolean): void
	(e: 'success'): void
}>()

const familyForm = ref<Family>({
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

interface Errors {
	family: Record<string, string>
}

const errors = ref<Errors>({
	family: {}
})

const isLoading = ref<boolean>(false)
const loadError = ref<string | null>(null)

const isUpdating = ref<boolean>(false)
const updateError = ref<string | null>(null)

const dialogVisible = computed({
	get: (): boolean => props.visible,
	set: (value: boolean): void => emit('update:visible', value)
})

const resetForm = (): void => {
	familyForm.value = {
		id: 0,
		code: '',
		name: '',
		blockNumber: '',
		barangay: '',
		city: 'Flora',
		province: 'Apayao',
		landline: '',
		householdNumber: ''
	}
	updateError.value = null
}

function validateForm() {
	errors.value.family = {}
	const family = familyForm.value

	if (!family.name.trim()) {
		errors.value.family.name = 'Family name is required.'
	}
	if (!family.blockNumber.trim()) {
		errors.value.family.blockNumber = 'Block number is required.'
	}
	if (!family.householdNumber.trim()) {
		errors.value.family.householdNumber = 'Household number is required.'
	}
	if (!family.barangay.trim()) {
		errors.value.family.barangay = 'Please select a barangay.'
	}
	if (!family.city.trim()) {
		errors.value.family.city = 'City is required.'
	}
	if (!family.province.trim()) {
		errors.value.family.province = 'Province is required.'
	}

	return Object.keys(errors.value.family).length === 0
}

async function updateFamily() {
	if (!validateForm()) {
		return
	}

	isUpdating.value = true
	updateError.value = null

	const family = familyForm.value

	try {
		await axiosInstance.put(`family/${props.id}/`, {
			name: family.name,
			blockNumber: family.blockNumber,
			barangay: family.barangay,
			city: family.city,
			province: family.province,
			landline: family.landline.trim() || null,
			householdNumber: family.householdNumber.trim() || null
		})
		emit('success')
		dialogVisible.value = false
		resetForm()
	} catch (err: unknown) {
		const error = err as { response?: { data?: { message?: string } } }
		updateError.value = error.response?.data?.message || 'Failed to update family. Please try again.'
		console.error('Error updating family:', err)
	} finally {
		isUpdating.value = false
	}
}

function handleClose() {
	if (isUpdating.value) return
	dialogVisible.value = false
	resetForm()
}

async function getFamilyDetail() {
	if (!props.id || isLoading.value) {
		return
	}

	isLoading.value = true
	loadError.value = null

	try {
		const {data} = await axiosInstance.get(`family/${props.id}/`)
		familyForm.value = data
	} catch (err: any) {
		console.error('Error fetching family:', err)
		loadError.value = 'Failed to load family details. Please try again.'
	} finally {
		isLoading.value = false
	}
}

watch(() => [props.visible, props.id] as const,
		([visible]) => {
			if (visible) {
				getFamilyDetail()
			}
		},
		{immediate: true}
)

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
		<div class="bg-white rounded-xl shadow-2xl w-full max-w-3xl max-h-[90vh] flex flex-col md:flex-row overflow-hidden">
			<div class="flex-1 flex flex-col min-w-0 max-h-[90vh] md:max-h-none">
				<div class="hidden md:flex items-center justify-between px-6 py-4 border-b border-gray-200 shrink-0">
					<div>
						<h4 class="text-lg font-semibold text-gray-800">
							Update Family
						</h4>
						<p class="text-sm text-gray-500">
							Please provide the updated Family Details.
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
						Update Family
					</h4>
					<button
							type="button"
							@click="handleClose"
							:disabled="isUpdating"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-xl"></i>
					</button>
				</div>

				<form @submit.prevent="updateFamily" class="flex flex-col flex-1 min-h-0 overflow-hidden">
					<div class="flex-1 min-h-0 overflow-y-auto px-3 sm:px-4 md:px-6 py-3 sm:py-4">
						<div v-if="updateError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ updateError }}
						</div>
						<div v-if="loadError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ loadError }}
						</div>
						<div v-if="isLoading" class="py-10 text-center text-gray-500 min-h-20">
							<i class="bx bx-loader-alt text-4xl animate-spin"></i>
							<p>Loading family details...</p>
						</div>
						<div v-if="!isLoading" class="space-y-3 sm:space-y-4">
							<div class="grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4">
								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Family Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="familyForm.name"
											type="text"
											placeholder="e.g., Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.family.name ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.family.name" class="mt-1 text-xs text-red-500">{{ errors.family.name }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Block Number <span class="text-red-500">*</span>
									</label>
									<input
											v-model="familyForm.blockNumber"
											type="text"
											placeholder="e.g., 972A"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.family.blockNumber ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.family.blockNumber" class="mt-1 text-xs text-red-500">
										{{ errors.family.blockNumber }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Household Number <span class="text-red-500">*</span>
									</label>
									<input
											v-model="familyForm.householdNumber"
											type="text"
											placeholder="e.g., 3501"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.family.householdNumber ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.family.householdNumber" class="mt-1 text-xs text-red-500">
										{{ errors.family.householdNumber }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Barangay <span class="text-red-500">*</span>
									</label>
									<select
											v-model="familyForm.barangay"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.family.barangay ? 'border-red-500' : 'border-gray-300'"
											required>
										<option value="">Select Barangay</option>
										<option value="Allig">Allig</option>
										<option value="Anninipan">Anninipan</option>
										<option value="Atok">Atok</option>
										<option value="Bagutong">Bagutong</option>
										<option value="Balasi">Balasi</option>
										<option value="Balluyan">Balluyan</option>
										<option value="Malayugan">Malayugan</option>
										<option value="Mallig">Mallig</option>
										<option value="MalubibitNorte">Malubibit Norte</option>
										<option value="MalubibitSur">Malubibit Sur</option>
										<option value="PoblacionEast">Poblacion East</option>
										<option value="PoblacionWest">Poblacion West</option>
										<option value="SanJose">San Jose</option>
										<option value="SantaMaria">Santa Maria</option>
										<option value="Tamalunog">Tamalunog</option>
										<option value="UpperAtok">Upper Atok</option>
									</select>
									<p v-if="errors.family.barangay" class="mt-1 text-xs text-red-500">
										{{ errors.family.barangay }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										City <span class="text-red-500">*</span>
									</label>
									<input
											v-model="familyForm.city"
											type="text"
											placeholder="e.g., Flora"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.family.city ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.family.city" class="mt-1 text-xs text-red-500">{{ errors.family.city }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Province <span class="text-red-500">*</span>
									</label>
									<input
											v-model="familyForm.province"
											type="text"
											placeholder="e.g., Apayao"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.family.province ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.family.province" class="mt-1 text-xs text-red-500">
										{{ errors.family.province }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Landline Number
									</label>
									<input
											v-model="familyForm.landline"
											type="text"
											placeholder="e.g., 333-000-222"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors">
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
									class="px-6 sm:px-8 py-2 text-xs sm:text-sm font-medium text-white bg-amber-600 hover:bg-amber-700 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1">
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