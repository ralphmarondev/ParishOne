<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import type {Member} from '@/types/members.ts'
import axiosInstance from '@/axiosInstance.ts'

interface Props {
	id: number
	visible: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
	(e: 'update:visible', value: boolean): void
	(e: 'success'): void
}>()

const memberForm = ref<Member>({
	id: 0,
	family: 0,
	firstName: '',
	middleName: '',
	lastName: '',
	suffix: '',
	sex: '',
	dateOfBirth: '',
	placeOfBirth: '',
	phoneNumber: '',
	civilStatus: '',
	nationality: 'Filipino',
	religion: 'Roman Catholic',
	occupation: '',
	educationalAttainment: '',
	relationshipToHead: 'Child',
	indigenousGroup: ''
})

const isLoading = ref<boolean>(false)
const loadError = ref<string | null>(null)

const isDeleting = ref<boolean>(false)
const deleteError = ref<string | null>(null)

const dialogVisible = computed({
	get: (): boolean => props.visible,
	set: (value: boolean): void => emit('update:visible', value)
})

function handleClose() {
	if (isLoading.value) return
	dialogVisible.value = false
}

async function getMemberDetail() {
	if (!props.id || isLoading.value) {
		return
	}

	isLoading.value = true
	loadError.value = null

	try {
		const {data} = await axiosInstance.get(`member/${props.id}/`)
		memberForm.value = data
	} catch (err: any) {
		console.error('Error fetching member:', err)
		loadError.value = 'Failed to load member details. Please try again.'
	} finally {
		isLoading.value = false
	}
}

async function deleteMember() {
	if (!props.id || isDeleting.value) {
		return
	}

	isDeleting.value = true
	deleteError.value = null

	try {
		await axiosInstance.delete(`member/${props.id}/`)
		emit('success')
		dialogVisible.value = false
	} catch (err: any) {
		console.error('Error deleting member:', err)
		loadError.value = 'Failed to delete member details. Please try again.'
	} finally {
		isDeleting.value = false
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

watch(() => [props.visible, props.id] as const,
		([visible]) => {
			if (visible) {
				getMemberDetail()
			}
		},
		{immediate: true}
)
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
							Delete Member
						</h4>
						<p class="text-sm text-gray-500">
							<span v-if="!isLoading">
							Personal information of {{ memberForm.firstName + ' ' + memberForm.lastName }}
							</span>
							<span v-else>Loading Personal Information.</span>
						</p>
					</div>
					<button
							@click="handleClose"
							:disabled="isDeleting"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-2xl"></i>
					</button>
				</div>

				<div class="md:hidden flex items-center justify-between px-3 py-2 border-b border-gray-200 shrink-0">
					<h4 class="text-sm font-semibold text-gray-800">
						Delete Member
					</h4>
					<button
							type="button"
							@click="handleClose"
							:disabled="isDeleting"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-xl"></i>
					</button>
				</div>

				<form @submit.prevent="deleteMember" class="flex flex-col flex-1 min-h-0 overflow-hidden">
					<div class="flex-1 min-h-0 overflow-y-auto px-3 sm:px-4 md:px-6 py-3 sm:py-4">
						<div v-if="loadError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ loadError }}
						</div>
						<div v-if="deleteError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ deleteError }}
						</div>
						<div v-if="isLoading" class="py-10 text-center text-gray-500 min-h-20">
							<i class="bx bx-loader-alt text-4xl animate-spin"></i>
							<p>Loading member details...</p>
						</div>
						<div v-if="!isLoading" class="space-y-3 sm:space-y-4">
							<div class="grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4">
								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										First Name
									</label>
									<input
											v-model="memberForm.firstName"
											type="text"
											placeholder="e.g., Ralph Maron"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Last Name
									</label>
									<input
											v-model="memberForm.lastName"
											type="text"
											placeholder="e.g., Eda"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Middle Name
									</label>
									<input
											v-model="memberForm.middleName"
											type="text"
											placeholder="e.g., Avila"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Suffix
									</label>
									<input
											v-model="memberForm.suffix"
											type="text"
											placeholder="e.g., Jr."
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Sex
									</label>
									<input
											v-model="memberForm.sex"
											type="text"
											placeholder="e.g., Male"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Date of Birth
									</label>
									<input
											:value="formatDate(memberForm.dateOfBirth)"
											type="text"
											placeholder="e.g., 2003-08-04"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Place of Birth
									</label>
									<input
											v-model="memberForm.placeOfBirth"
											type="text"
											placeholder="e.g., Flora District Hospital"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Phone Number
									</label>
									<input
											v-model="memberForm.phoneNumber"
											type="text"
											placeholder="e.g., 09617906582"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Civil Status
									</label>
									<input
											v-model="memberForm.civilStatus"
											type="text"
											placeholder="e.g., Single"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Nationality
									</label>
									<input
											v-model="memberForm.nationality"
											type="text"
											placeholder="e.g., Filipino"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Religion
									</label>
									<input
											v-model="memberForm.religion"
											type="text"
											placeholder="e.g., Roman Catholic"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Occupation
									</label>
									<input
											v-model="memberForm.occupation"
											type="text"
											placeholder="e.g., Farmer"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Educational Attainment
									</label>
									<input
											v-model="memberForm.educationalAttainment"
											type="text"
											placeholder="e.g., College Graduate"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Relationship to Head
									</label>
									<input
											v-model="memberForm.relationshipToHead"
											type="text"
											placeholder="e.g., College Graduate"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Indigenous Group
									</label>
									<input
											v-model="memberForm.indigenousGroup"
											type="text"
											placeholder="e.g., College Graduate"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											readonly>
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
									:disabled="isDeleting"
									class="hidden sm:inline-block px-3 sm:px-4 py-2 text-xs sm:text-sm font-medium text-gray-700 hover:bg-gray-100 rounded-lg transition-colors disabled:opacity-50">
								Cancel
							</button>

							<button
									type="submit"
									class="px-6 sm:px-8 py-2 text-xs sm:text-sm font-medium text-white bg-red-600 hover:bg-red-700 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1">
								<i v-if="isDeleting" class="bx bx-loader-alt animate-spin"></i>
								<span>{{ isDeleting ? 'Deleting...' : 'Delete' }}</span>
							</button>
						</div>
					</div>
				</form>
			</div>
		</div>
	</div>
</template>