<script setup lang="ts">
import {ref} from 'vue'
import MainLayout from '@/layouts/MainLayout.vue'
import BaptismalCertificateModal from '@/views/certificates/modals/BaptismalCertificateModal.vue'
import ConfirmationCertificateModal from '@/views/certificates/modals/ConfirmationCertificateModal.vue'

const showBaptismalModal = ref(false)
const showConfirmationModal = ref(false)
const showMarriageModal = ref(false)

const certificates = [
	{
		title: 'Baptismal Certificate',
		subtitle: 'Sacrament of Baptism',
		description: 'Generate an official certificate containing the baptismal details of an individual, including parents and sponsors.',
		image: '/certificate/preview/baptismal.png',
		action: () => showBaptismalModal.value = true
	},
	{
		title: 'Confirmation Certificate',
		subtitle: 'Sacrament of Confirmation',
		description: 'Generate an official certificate documenting an individual\'s confirmation, sponsor, and minister.',
		image: '/certificate/preview/confirmation.png',
		action: () => showConfirmationModal.value = true
	},
	{
		title: 'Marriage Certificate',
		subtitle: 'Sacrament of Matrimony',
		description: 'Generate an official certificate documenting the marriage of two individuals and its sacramental details.',
		image: '/certificate/preview/marriage.png',
		action: () => showMarriageModal.value = true
	}
]
</script>

<template>
	<MainLayout>
		<div class="space-y-4">
			<div>
				<h2 class="text-2xl font-bold text-gray-800">
					Certificate Generation
				</h2>
				<p class="text-lg text-gray-500 mt-1">
					Generate official parish certificates for baptism, confirmation, and marriage.
				</p>
			</div>

			<!-- Certificate Grid -->
			<div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-5">
				<div v-for="certificate in certificates"
				     :key="certificate.title"
				     class="bg-white rounded-lg shadow-sm border border-emerald-100 overflow-hidden flex flex-col">
					<div class="h-56 bg-gray-50 border-b border-gray-100 overflow-hidden">
						<img
								:src="certificate.image"
								:alt="certificate.title + ' preview'"
								class="w-full h-full object-cover object-top"
						/>
					</div>

					<div class="p-5 flex flex-col flex-1">
						<div>
							<h3 class="font-semibold text-gray-800">
								{{ certificate.title }}
							</h3>
							<p class="text-xs text-emerald-600 font-medium mt-1">
								{{ certificate.subtitle }}
							</p>
						</div>
						<p class="text-sm text-gray-500 leading-relaxed mt-3 flex-1">
							{{ certificate.description }}
						</p>

						<button
								@click="certificate.action"
								class="mt-5 w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-sm font-medium transition-colors">
							<i class="bx bx-edit-alt text-lg"></i>
							Fill Out Details
						</button>
					</div>
				</div>
			</div>
		</div>

		<BaptismalCertificateModal v-model:visible="showBaptismalModal" />
		<ConfirmationCertificateModal v-model:visible="showConfirmationModal" />
	</MainLayout>
</template>