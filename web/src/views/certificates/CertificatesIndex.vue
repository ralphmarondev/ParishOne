<script setup lang="ts">
import MainLayout from '@/layouts/MainLayout.vue'
import Docxtemplater from 'docxtemplater'
import PizZip from 'pizzip'

async function generateCertificate() {
	try {
		const response = await fetch('/certificate/baptismal/baptismal_certificate_portrait.docx')

		if (!response.ok) {
			throw new Error('Failed to load template.')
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

		// Replace placeholders
		doc.render({
			name: 'Ralph Maron Eda',
			dateOfBirth: 'August 4, 2003',
			addressOfBirth: 'General Trias, Cavite',
			fatherName: 'Marlon Eda',
			motherName: 'Vivian Eda',
			baptisedDay: '16',
			baptisedMonthYear: 'December 2026',
			baptisedBy: 'Pastor Jeff',
			sponsor1: 'Karl Evallo',
			sponsor2: 'Dante Sapalo',
			registerBookNo: 12,
			registerPageNo: 25,
			currentDate: 'December 16, 2026',
			preparedBy: 'Parish Secretary',
			parishPriest: 'Parish Priest'
		})

		const blob = doc.getZip().generate({
			type: 'blob',
			mimeType:
					'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
		})

		const url = URL.createObjectURL(blob)
		const link = document.createElement('a')

		link.href = url
		link.download = 'test-certificate.docx'
		link.click()

		URL.revokeObjectURL(url)

	} catch (error) {
		console.error('Certificate generation failed:', error)
	}
}
</script>

<template>
	<MainLayout>
		<div class="p-6">
			<button
					@click="generateCertificate"
					class="rounded-lg bg-emerald-600 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-700">
				Generate Certificate
			</button>
		</div>
	</MainLayout>
</template>