<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import axiosInstance from '@/axiosInstance.ts'
import type {Member} from '@/types/members.ts'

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

interface Errors {
	member: Record<string, string>
}

const errors = ref<Errors>({
	member: {}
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
	memberForm.value = {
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
	}
	updateError.value = null
}

function validateForm() {
	errors.value.member = {}
	const member = memberForm.value

	if (!member.firstName.trim()) {
		errors.value.member.firstName = 'First name is required.'
	}
	if (!member.lastName.trim()) {
		errors.value.member.lastName = 'Last name is required.'
	}
	if (!member.sex.trim()) {
		errors.value.member.sex = 'Sex is required.'
	}
	if (!member.dateOfBirth.trim()) {
		errors.value.member.dateOfBirth = 'Date of birth is required.'
	}
	if (!member.placeOfBirth.trim()) {
		errors.value.member.placeOfBirth = 'Place of birth is required.'
	}
	if (!member.civilStatus.trim()) {
		errors.value.member.civilStatus = 'Civil status is required.'
	}
	if (!member.nationality.trim()) {
		errors.value.member.nationality = 'Nationality is required.'
	}
	if (!member.religion.trim()) {
		errors.value.member.religion = 'Religion is required.'
	}
	if (!member.relationshipToHead.trim()) {
		errors.value.member.relationshipToHead = 'Relationship to head is required.'
	}

	return Object.keys(errors.value.member).length === 0
}

async function updateMember() {
	if (!validateForm()) {
		return
	}

	isUpdating.value = true
	updateError.value = null

	const member = memberForm.value

	try {
		await axiosInstance.put(`member/${props.id}/`, {
			familyId: member.family,
			firstName: member.firstName,
			lastName: member.lastName,
			middleName: member.middleName,
			suffix: member.suffix,
			sex: member.sex,
			dateOfBirth: member.dateOfBirth,
			placeOfBirth: member.placeOfBirth,
			phoneNumber: member.phoneNumber,
			civilStatus: member.civilStatus,
			nationality: member.nationality,
			religion: member.religion,
			occupation: member.occupation,
			educationalAttainment: member.educationalAttainment,
			relationshipToHead: member.relationshipToHead,
			indigenousGroup: member.indigenousGroup
		})
		emit('success')
		dialogVisible.value = false
		resetForm()
	} catch (err: unknown) {
		const error = err as { response?: { data?: { message?: string } } }
		updateError.value = error.response?.data?.message || 'Failed to create member. Please try again.'
		console.error('Error creating member:', err)
	} finally {
		isUpdating.value = false
	}
}

function handleClose() {
	if (isUpdating.value) return
	dialogVisible.value = false
	resetForm()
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

watch(() => [props.visible, props.id] as const,
		([visible]) => {
			if (visible) {
				getMemberDetail()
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
							Update Member
						</h4>
						<p class="text-sm text-gray-500">
							Please fill in the updated details.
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
						Update Member
					</h4>
					<button
							type="button"
							@click="handleClose"
							:disabled="isUpdating"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-xl"></i>
					</button>
				</div>

				<form @submit.prevent="updateMember" class="flex flex-col flex-1 min-h-0 overflow-hidden">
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
							<p>Loading member details...</p>
						</div>
						<div v-if="!isLoading" class="space-y-3 sm:space-y-4">
							<div class="grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4">
								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										First Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="memberForm.firstName"
											type="text"
											placeholder="e.g., Ralph Maron"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.firstName ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.member.firstName" class="mt-1 text-xs text-red-500">{{ errors.member.firstName }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Last Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="memberForm.lastName"
											type="text"
											placeholder="e.g., Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.lastName ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.member.lastName" class="mt-1 text-xs text-red-500">{{ errors.member.lastName }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Middle Name
									</label>
									<input
											v-model="memberForm.middleName"
											type="text"
											placeholder="e.g., Avila"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.middleName ? 'border-red-500' : 'border-gray-300'">
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Suffix
									</label>
									<input
											v-model="memberForm.suffix"
											type="text"
											placeholder="e.g., Jr."
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.suffix ? 'border-red-500' : 'border-gray-300'">
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Sex <span class="text-red-500">*</span>
									</label>
									<select
											v-model="memberForm.sex"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.sex ? 'border-red-500' : 'border-gray-300'"
											required>
										<option value="">Select Sex</option>
										<option value="Male">Male</option>
										<option value="Female">Female</option>
									</select>
									<p v-if="errors.member.sex" class="mt-1 text-xs text-red-500">
										{{ errors.member.sex }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Date of Birth <span class="text-red-500">*</span>
									</label>
									<input
											v-model="memberForm.dateOfBirth"
											type="date"
											:max="new Date().toISOString().split('T')[0]"
											placeholder="e.g., 2003-08-04"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.dateOfBirth ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.member.dateOfBirth" class="mt-1 text-xs text-red-500">
										{{ errors.member.dateOfBirth }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Place of Birth <span class="text-red-500">*</span>
									</label>
									<input
											v-model="memberForm.placeOfBirth"
											type="text"
											placeholder="e.g., Flora District Hospital"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.placeOfBirth ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.member.placeOfBirth" class="mt-1 text-xs text-red-500">
										{{ errors.member.placeOfBirth }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Phone Number
									</label>
									<input
											v-model="memberForm.phoneNumber"
											type="text"
											placeholder="e.g., 09617906582"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.phoneNumber ? 'border-red-500' : 'border-gray-300'">
									<p v-if="errors.member.phoneNumber" class="mt-1 text-xs text-red-500">
										{{ errors.member.phoneNumber }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Civil Status <span class="text-red-500">*</span>
									</label>
									<select
											v-model="memberForm.civilStatus"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.civilStatus ? 'border-red-500' : 'border-gray-300'"
											required>
										<option value="">Select Status</option>
										<option value="Single">Single</option>
										<option value="Married">Married</option>
										<option value="Separated">Separated</option>
										<option value="Divorced">Divorced</option>
										<option value="Widowed">Widowed</option>
									</select>
									<p v-if="errors.member.civilStatus" class="mt-1 text-xs text-red-500">
										{{ errors.member.civilStatus }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Nationality <span class="text-red-500">*</span>
									</label>
									<input
											v-model="memberForm.nationality"
											type="text"
											placeholder="e.g., Filipino"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.nationality ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.member.nationality" class="mt-1 text-xs text-red-500">
										{{ errors.member.nationality }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Religion <span class="text-red-500">*</span>
									</label>
									<input
											v-model="memberForm.religion"
											type="text"
											placeholder="e.g., Roman Catholic"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.dateOfBirth ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.member.religion" class="mt-1 text-xs text-red-500">
										{{ errors.member.religion }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Occupation
									</label>
									<input
											v-model="memberForm.occupation"
											type="text"
											placeholder="e.g., Farmer"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.occupation ? 'border-red-500' : 'border-gray-300'">
									<p v-if="errors.member.occupation" class="mt-1 text-xs text-red-500">
										{{ errors.member.occupation }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Educational Attainment
									</label>
									<input
											v-model="memberForm.educationalAttainment"
											type="text"
											placeholder="e.g., College Graduate"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.educationalAttainment ? 'border-red-500' : 'border-gray-300'">
									<p v-if="errors.member.educationalAttainment" class="mt-1 text-xs text-red-500">
										{{ errors.member.educationalAttainment }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Relationship to Head <span class="text-red-500">*</span>
									</label>
									<select
											v-model="memberForm.relationshipToHead"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.relationshipToHead ? 'border-red-500' : 'border-gray-300'"
											required>
										<option value="">Select Relationship</option>
										<option value="Self">Self</option>
										<option value="Spouse">Spouse</option>
										<option value="Child">Child</option>
									</select>
									<p v-if="errors.member.relationshipToHead" class="mt-1 text-xs text-red-500">
										{{ errors.member.relationshipToHead }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Indigenous Group
									</label>
									<select
											v-model="memberForm.indigenousGroup"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.member.indigenousGroup ? 'border-red-500' : 'border-gray-300'">
										<option value="">Select Group</option>
										<option value="Agta">Agta</option>
										<option value="Isneg">Isneg</option>
										<option value="Itawes">Itawes</option>
									</select>
									<p v-if="errors.member.indigenousGroup" class="mt-1 text-xs text-red-500">
										{{ errors.member.indigenousGroup }}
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