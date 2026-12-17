<script setup lang="ts">
import {computed, ref, watch} from 'vue'
import Docxtemplater from 'docxtemplater'
import PizZip from 'pizzip'
import axiosInstance from '@/axiosInstance.ts'

interface Props {
	visible: boolean
}

interface Confirmation {
	name: string
	fatherName: string
	motherName: string
	baptisedDate: string
	churchOf: string
	baptisedBy: string
	baptismalBookNo: string
	baptismalPageNo: string
	confirmationDate: string
	confirmedBy: string
	sponsor1: string
	sponsor2: string
	confirmationBookNo: string
	confirmationPageNo: string
	preparedBy: string
	parishPriest: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
	(e: 'update:visible', value: boolean): void
	(e: 'success'): void
}>()

const confirmationForm = ref<Confirmation>({
	name: '',
	fatherName: '',
	motherName: '',
	baptisedDate: '',
	churchOf: '',
	baptisedBy: '',
	baptismalBookNo: '',
	baptismalPageNo: '',
	confirmationDate: '',
	confirmedBy: '',
	sponsor1: '',
	sponsor2: '',
	confirmationBookNo: '',
	confirmationPageNo: '',
	preparedBy: '',
	parishPriest: ''
})

interface Errors {
	confirmationForm: Record<string, string>
}

const errors = ref<Errors>({
	confirmationForm: {}
})

const isGenerating = ref<boolean>(false)
const generateError = ref<string | null>(null)

const dialogVisible = computed({
	get: (): boolean => props.visible,
	set: (value: boolean): void => emit('update:visible', value)
})

const resetForm = (): void => {
	confirmationForm.value = {
		name: '',
		fatherName: '',
		motherName: '',
		baptisedDate: '',
		churchOf: '',
		baptisedBy: '',
		baptismalBookNo: '',
		baptismalPageNo: '',
		confirmationDate: '',
		confirmedBy: '',
		sponsor1: '',
		sponsor2: '',
		confirmationBookNo: '',
		confirmationPageNo: '',
		preparedBy: '',
		parishPriest: ''
	}
	generateError.value = null
}

function validateForm() {
	errors.value.confirmationForm = {}
	const form = confirmationForm.value

	if (!form.name.trim()) {
		errors.value.confirmationForm.name = 'Name is required.'
	}
	if (!form.fatherName.trim()) {
		errors.value.confirmationForm.fatherName = 'Father name is required.'
	}
	if (!form.motherName.trim()) {
		errors.value.confirmationForm.motherName = 'Mother name is required.'
	}
	if (!form.baptisedDate.trim()) {
		errors.value.confirmationForm.baptisedDay = 'Baptised day is required.'
	}
	if (!form.churchOf.trim()) {
		errors.value.confirmationForm.baptisedDay = 'Baptised day is required.'
	}
	if (!form.baptisedBy.trim()) {
		errors.value.confirmationForm.baptisedBy = 'Minister is required.'
	}
	if (!form.baptismalBookNo.trim()) {
		errors.value.confirmationForm.registerBookNo = 'Register Book No. is required.'
	}
	if (!form.baptismalPageNo.trim()) {
		errors.value.confirmationForm.registerPageNo = 'Register Page No. is required.'
	}
	if (!form.confirmationDate.trim()) {
		errors.value.confirmationForm.registerPageNo = 'Register Page No. is required.'
	}
	if (!form.confirmedBy.trim()) {
		errors.value.confirmationForm.registerPageNo = 'Register Page No. is required.'
	}
	if (!form.sponsor1.trim()) {
		errors.value.confirmationForm.sponsor1 = 'Sponsor 1 is required.'
	}
	if (!form.sponsor2.trim()) {
		errors.value.confirmationForm.sponsor2 = 'Sponsor 2 is required.'
	}
	if (!form.confirmationBookNo.trim()) {
		errors.value.confirmationForm.preparedBy = 'Prepared by is required.'
	}
	if (!form.confirmationPageNo.trim()) {
		errors.value.confirmationForm.sponsor2 = 'Sponsor 2 is required.'
	}
	if (!form.preparedBy.trim()) {
		errors.value.confirmationForm.preparedBy = 'Prepared by is required.'
	}
	if (!form.parishPriest.trim()) {
		errors.value.confirmationForm.parishPriest = 'Parish priest is required.'
	}

	return Object.keys(errors.value.confirmationForm).length === 0
}

async function generateCertificate() {
	if (!validateForm()) {
		return
	}

	isGenerating.value = true
	generateError.value = null

	try {
		const response = await fetch('/certificate/confirmation/confirmation_certificate_portrait.docx')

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

		const form = confirmationForm.value
		const baptisedDate = new Date(`${form.baptisedDate}T00:00:00`)
		const baptisedDay = baptisedDate.getDate()
		const baptisedMonthYear = baptisedDate.toLocaleDateString('en-US', {
			month: 'long',
			year: 'numeric'
		})

		const confirmationDate = new Date(`${form.confirmationDate}T00:00:00`)
		const confirmationDay = confirmationDate.getDate()
		const confirmationMonthYear = confirmationDate.toLocaleDateString('en-US', {
			month: 'long',
			year: 'numeric'
		})

		const currentDate = new Date().toLocaleDateString('en-US', {
			month: 'long',
			day: 'numeric',
			year: 'numeric'
		})

		doc.render({
			name: form.name,
			fatherName: form.fatherName,
			motherName: form.motherName,
			baptisedDay: baptisedDay,
			baptisedMonthYear: baptisedMonthYear,
			churchOf: form.churchOf,
			baptisedBy: form.baptisedBy,
			baptismalBookNo: form.baptismalBookNo,
			baptismalPageNo: form.baptismalPageNo,
			confirmationDay: confirmationDay,
			confirmationMonthYear: confirmationMonthYear,
			confirmedBy: form.confirmedBy,
			sponsor1: form.sponsor1,
			sponsor2: form.sponsor2,
			confirmationBookNo: form.confirmationBookNo,
			confirmationPageNo: form.confirmationPageNo,
			currentDate: currentDate,
			preparedBy: form.preparedBy,
			parishPriest: form.parishPriest
		})

		const blob = doc.getZip().generate({
			type: 'blob',
			mimeType: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
		})

		await axiosInstance.post('certificate-issuance/', {
			certificateType: 'Confirmation'
		})

		const url = URL.createObjectURL(blob)
		const link = document.createElement('a')

		link.href = url
		link.download = `${confirmationForm.value.name}-Confirmation-Certificate.docx`
		link.click()

		URL.revokeObjectURL(url)
		emit('success')
	} catch (err: unknown) {
		const error = err as { response?: { data?: { message?: string } } }
		generateError.value = error.response?.data?.message || 'Failed to generate confirmation certificate. Please try again.'
		console.error('Error generating confirmation certificate:', err)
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
							Confirmation Certificate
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
						Confirmation Certificate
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
											v-model="confirmationForm.name"
											type="text"
											placeholder="e.g., Ralph Maron Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.name ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.name" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.name }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Father Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.fatherName"
											type="text"
											placeholder="e.g., Marlon Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.fatherName ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.fatherName" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.fatherName }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Mother Name <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.motherName"
											type="text"
											placeholder="e.g., Vivian Eda"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.motherName ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.motherName" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.motherName }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Date Baptised <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.baptisedDate"
											type="date"
											:max="new Date().toISOString().split('T')[0]"
											placeholder="e.g., 2003-08-04"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.baptisedDate ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.baptisedDate" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.baptisedDate }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Church Of <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.churchOf"
											type="text"
											placeholder="e.g., St. Joseph, Flora, Apayao"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.churchOf ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.churchOf" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.churchOf }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Baptised By <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.baptisedBy"
											type="text"
											placeholder="e.g., Fr. Jeff"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.baptisedBy ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.baptisedBy" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.baptisedBy }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Baptismal Book No. <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.baptismalBookNo"
											type="text"
											placeholder="e.g., 12"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.baptismalBookNo ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.baptismalBookNo" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.baptismalBookNo }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Baptismal Page No. <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.baptismalPageNo"
											type="text"
											placeholder="e.g., 25"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.baptismalPageNo ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.baptismalPageNo" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.baptismalPageNo }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Confirmation Date <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.confirmationDate"
											type="date"
											:max="new Date().toISOString().split('T')[0]"
											placeholder="e.g., 2003-08-04"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.confirmationDate ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.confirmationDate" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.confirmationDate }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Confirmed By <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.confirmedBy"
											type="text"
											placeholder="e.g., Fr. Joey"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.confirmedBy ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.confirmedBy" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.confirmedBy }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Sponsor 1 <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.sponsor1"
											type="text"
											placeholder="e.g., John Doe"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.sponsor1 ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.sponsor1" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.sponsor1 }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Sponsor 2 <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.sponsor2"
											type="text"
											placeholder="e.g., Jane Doe"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.sponsor2 ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.sponsor2" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.sponsor2 }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Confirmation Book No. <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.confirmationBookNo"
											type="text"
											placeholder="e.g., 13"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.confirmationBookNo ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.confirmationBookNo" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.confirmationBookNo }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Confirmation Page No. <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.confirmationPageNo"
											type="text"
											placeholder="e.g., 20"
											class="w-full px-3 py-2 text-sm border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.confirmationPageNo ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.confirmationPageNo" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.confirmationPageNo }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Prepared By <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.preparedBy"
											type="text"
											placeholder="e.g., Parish Secretary"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.preparedBy ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.preparedBy" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.preparedBy }}
									</p>
								</div>

								<div class="col-span-1">
									<label class="block text-sm font-medium text-gray-700 mb-1">
										Parish Priest <span class="text-red-500">*</span>
									</label>
									<input
											v-model="confirmationForm.parishPriest"
											type="text"
											placeholder="e.g., Fr. Parish Priest"
											class="w-full px-3 py-2 text-sm border rounded-lg focus:outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-200 transition-colors"
											:class="errors.confirmationForm.parishPriest ? 'border-red-500' : 'border-gray-300'"
											required>
									<p v-if="errors.confirmationForm.parishPriest" class="mt-1 text-xs text-red-500">
										{{ errors.confirmationForm.parishPriest }}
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