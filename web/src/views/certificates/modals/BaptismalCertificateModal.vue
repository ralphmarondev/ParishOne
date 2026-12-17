<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import Docxtemplater from 'docxtemplater'
import PizZip from 'pizzip'
import axiosInstance from '@/axiosInstance.ts'

interface Props {
	visible: boolean
}

interface Baptismal {
	name: string
	dateOfBirth: string
	addressOfBirth: string
	fatherName: string
	motherName: string
	baptisedDate: string
	baptisedBy: string
	sponsor1: string
	sponsor2: string
	registerBookNo: string
	registerPageNo: string
	preparedBy: string
	parishPriest: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
	(e: 'update:visible', value: boolean): void
	(e: 'success'): void
}>()

const baptismalForm = ref<Baptismal>({
	name: '',
	dateOfBirth: '',
	addressOfBirth: '',
	fatherName: '',
	motherName: '',
	baptisedDate: '',
	baptisedBy: '',
	sponsor1: '',
	sponsor2: '',
	registerBookNo: '',
	registerPageNo: '',
	preparedBy: '',
	parishPriest: ''
})

interface Errors {
	baptismalForm: Record<string, string>
}

const errors = ref<Errors>({
	baptismalForm: {}
})

const isGenerating = ref<boolean>(false)
const generateError = ref<string | null>(null)

const dialogVisible = computed({
	get: (): boolean => props.visible,
	set: (value: boolean): void => emit('update:visible', value)
})

const resetForm = (): void => {
	baptismalForm.value = {
		name: '',
		dateOfBirth: '',
		addressOfBirth: '',
		fatherName: '',
		motherName: '',
		baptisedDate: '',
		baptisedBy: '',
		sponsor1: '',
		sponsor2: '',
		registerBookNo: '',
		registerPageNo: '',
		preparedBy: '',
		parishPriest: ''
	}
	generateError.value = null
}

function validateForm() {
	errors.value.baptismalForm = {}
	const form = baptismalForm.value

	if (!form.name.trim()) {
		errors.value.baptismalForm.name = 'Name is required.'
	}
	if (!form.dateOfBirth.trim()) {
		errors.value.baptismalForm.dateOfBirth = 'Date of birth is required.'
	}
	if (!form.addressOfBirth.trim()) {
		errors.value.baptismalForm.addressOfBirth = 'Place of birth is required.'
	}
	if (!form.fatherName.trim()) {
		errors.value.baptismalForm.fatherName = 'Father name is required.'
	}
	if (!form.motherName.trim()) {
		errors.value.baptismalForm.motherName = 'Mother name is required.'
	}
	if (!form.baptisedDate.trim()) {
		errors.value.baptismalForm.baptisedDay = 'Baptised day is required.'
	}
	if (!form.baptisedBy.trim()) {
		errors.value.baptismalForm.baptisedBy = 'Minister is required.'
	}
	if (!form.sponsor1.trim()) {
		errors.value.baptismalForm.sponsor1 = 'Sponsor 1 is required.'
	}
	if (!form.sponsor2.trim()) {
		errors.value.baptismalForm.sponsor2 = 'Sponsor 2 is required.'
	}
	if (!form.registerBookNo.trim()) {
		errors.value.baptismalForm.registerBookNo = 'Register Book No. is required.'
	}
	if (!form.registerPageNo.trim()) {
		errors.value.baptismalForm.registerPageNo = 'Register Page No. is required.'
	}
	if (!form.preparedBy.trim()) {
		errors.value.baptismalForm.preparedBy = 'Prepared by is required.'
	}
	if (!form.parishPriest.trim()) {
		errors.value.baptismalForm.parishPriest = 'Parish priest is required.'
	}

	return Object.keys(errors.value.baptismalForm).length === 0
}

async function generateCertificate() {
	if (!validateForm()) {
		return
	}

	isGenerating.value = true
	generateError.value = null

	try {
		const response = await fetch('/certificate/baptismal/baptismal_certificate_portrait.docx')

		if (!response.ok) {
			throw new Error('Unable to load certificate template.')
		}

		const buffer = await response.arrayBuffer()
		const zip = new PizZip(buffer)

		const doc = new Docxtemplater(zip, {
			paragraphLoop: true,
			linebreaks: true,
			delimiters: {
				start: '<',
				end: '>'
			}
		})

		const form = baptismalForm.value
		const baptisedDate = new Date(`${form.baptisedDate}T00:00:00`)
		const baptisedDay = baptisedDate.getDate()
		const baptisedMonthYear = baptisedDate.toLocaleDateString('en-US', {
			month: 'long',
			year: 'numeric'
		})
		const currentDate = new Date().toLocaleDateString('en-US', {
			month: 'long',
			day: 'numeric',
			year: 'numeric'
		})
		const dateOfBirth = new Date(`${form.dateOfBirth}T00:00:00`).toLocaleDateString('en-US', {
			month: 'long',
			day: 'numeric',
			year: 'numeric'
		})

		doc.render({
			name: form.name,
			dateOfBirth: dateOfBirth,
			addressOfBirth: form.addressOfBirth,
			fatherName: form.fatherName,
			motherName: form.motherName,
			baptisedDay: baptisedDay,
			baptisedMonthYear: baptisedMonthYear,
			baptisedBy: form.baptisedBy,
			sponsor1: form.sponsor1,
			sponsor2: form.sponsor2,
			registerBookNo: form.registerBookNo,
			registerPageNo: form.registerPageNo,
			currentDate: currentDate,
			preparedBy: form.preparedBy,
			parishPriest: form.parishPriest
		})

		const blob = doc.getZip().generate({
			type: 'blob',
			mimeType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
		})

		await axiosInstance.post('certificate-issuance/', {
			certificateType: 'Baptismal'
		})

		const url = URL.createObjectURL(blob)
		const link = document.createElement('a')

		link.href = url
		link.download = `${baptismalForm.value.name}-Baptismal-Certificate.docx`
		link.click()

		URL.revokeObjectURL(url)
		emit('success')
	} catch (err: unknown) {
		const error = err as { response?: { data?: { message?: string } } }
		generateError.value = error.response?.data?.message || 'Failed to generate baptismal certificate. Please try again.'
		console.error('Error generating baptismal certificate:', err)
	} finally {
		isGenerating.value = false
	}
}

function handleClose() {
	if (isGenerating.value) return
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
		<div class="bg-white rounded-xl shadow-2xl w-full max-w-3xl max-h-[90vh] flex flex-col md:flex-row overflow-hidden">
			<div class="flex-1 flex flex-col min-w-0 max-h-[90vh] md:max-h-none">
				<div class="hidden md:flex items-center justify-between px-6 py-4 border-b border-gray-200 shrink-0">
					<div>
						<h4 class="text-lg font-semibold text-gray-800">
							Baptismal Certificate
						</h4>
						<p class="text-sm text-gray-500">
							Please fill in the details to continue.
						</p>
					</div>
					<button
							@click="handleClose"
							:disabled="isGenerating"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-2xl"></i>
					</button>
				</div>

				<div class="md:hidden flex items-center justify-between px-3 py-2 border-b border-gray-200 shrink-0">
					<h4 class="text-sm font-semibold text-gray-800">
						Baptismal Certificate
					</h4>
					<button
							type="button"
							@click="handleClose"
							:disabled="isGenerating"
							class="px-2 py-1 hover:bg-gray-100 rounded-lg transition-colors text-gray-500 hover:text-gray-700 disabled:opacity-50">
						<i class="bx bx-x text-xl"></i>
					</button>
				</div>

				<form @submit.prevent="generateCertificate" class="flex flex-col flex-1 min-h-0 overflow-hidden">
					<div class="flex-1 min-h-0 overflow-y-auto px-3 sm:px-4 md:px-6 py-3 sm:py-4">
						<div v-if="generateError"
						     class="bg-red-50 border border-red-200 text-red-700 px-3 py-2 rounded-lg flex items-center gap-2 mb-3 text-sm">
							<i class="bx bx-error-circle text-lg"></i>
							{{ generateError }}
						</div>
						<div class="space-y-3 sm:space-y-4">
							<div class="grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4">
								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Full Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.name"
											type="text"
											placeholder="e.g., Ralph Maron Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.name ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.name" class="mt-1 text-xs text-red-500">{{
											errors.baptismalForm.name
									                                                                      }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Date of Birth <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.dateOfBirth"
											type="date"
											:max="new Date().toISOString().split('T')[0]"
											placeholder="e.g., 2003-08-04"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.dateOfBirth ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.dateOfBirth" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.dateOfBirth }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Place of birth <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.addressOfBirth"
											type="text"
											placeholder="e.g., General Trias, Cavite"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.addressOfBirth ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.addressOfBirth" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.addressOfBirth }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Father Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.fatherName"
											type="text"
											placeholder="e.g., Marlon Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.fatherName ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.fatherName" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.fatherName }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Mother Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.motherName"
											type="text"
											placeholder="e.g., Vivian Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.motherName ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.motherName" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.motherName }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Date Baptised <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.baptisedDate"
											type="date"
											:max="new Date().toISOString().split('T')[0]"
											placeholder="e.g., 2003-08-04"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.baptisedDate ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.baptisedDate" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.baptisedDate }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Minister <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.baptisedBy"
											type="text"
											placeholder="e.g., Fr. Jeff"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.baptisedBy ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.baptisedBy" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.baptisedBy }}</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Sponsor 1 <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.sponsor1"
											type="text"
											placeholder="e.g., John Doe"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.sponsor1 ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.sponsor1" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.sponsor1 }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Sponsor 2 <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.sponsor2"
											type="text"
											placeholder="e.g., Jane Doe"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.sponsor2 ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.sponsor2" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.sponsor2 }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Register Book No. <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.registerBookNo"
											type="text"
											placeholder="e.g., 12"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.registerBookNo ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.registerBookNo" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.registerBookNo }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Register Page No. <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.registerPageNo"
											type="text"
											placeholder="e.g., 25"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.registerPageNo ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.registerPageNo" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.registerPageNo }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Prepared By <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.preparedBy"
											type="text"
											placeholder="e.g., Parish Secretary"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.preparedBy ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.preparedBy" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.preparedBy }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Parish Priest <span class="text-red-500">*</span>
									</label>
									<input
											v-model="baptismalForm.parishPriest"
											type="text"
											placeholder="e.g., Fr. Parish Priest"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.baptismalForm.parishPriest ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.baptismalForm.parishPriest" class="mt-1 text-xs text-red-500">
										{{ errors.baptismalForm.parishPriest }}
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
									:disabled="isGenerating"
									class="hidden sm:inline-block px-3 sm:px-4 py-2 text-xs sm:text-sm font-medium text-gray-700 hover:bg-gray-100 rounded-lg transition-colors disabled:opacity-50">
								Cancel
							</button>

							<button
									type="submit"
									class="px-6 sm:px-8 py-2 text-xs sm:text-sm font-medium text-white bg-emerald-600 hover:bg-emerald-700 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed flex items-center gap-1">
								<i v-if="isGenerating" class="bx bx-loader-alt animate-spin"></i>
								<span>{{ isGenerating ? 'Generating...' : 'Generate' }}</span>
							</button>
						</div>
					</div>
				</form>
			</div>
		</div>
	</div>
</template>