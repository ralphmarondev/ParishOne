<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import {useAuthStore} from '@/stores/auth.ts'
import axiosInstance from '@/axiosInstance.ts'
import MainLayout from '@/layouts/MainLayout.vue'

import type {ChartData, ChartOptions} from 'chart.js'
import {
	BarElement,
	CategoryScale,
	Chart as ChartJS,
	Filler,
	Legend,
	LinearScale,
	LineElement,
	PointElement,
	Tooltip
} from 'chart.js'
import {Bar, Line} from 'vue-chartjs'

ChartJS.register(
		CategoryScale,
		LinearScale,
		PointElement,
		LineElement,
		BarElement,
		Tooltip,
		Legend,
		Filler
)

interface MonthlyReport {
	month: string
	count: number
}

interface RecentActivity {
	title: string
	description: string
	date: string
	generatedBy: string | null
	type: 'FAMILY' | 'MEMBER' | 'CERTIFICATE'
}

interface DashboardReport {
	totalFamilies: number
	totalMembers: number
	totalCertificates: number
	monthlyFamilyRegistrations: MonthlyReport[]
	monthlyCertificates: MonthlyReport[]
	recentActivities: RecentActivity[]
}

const authStore = useAuthStore()

const username = computed(
		() => authStore.account?.username ?? 'Administrator'
)

const report = ref<DashboardReport | null>(null)
const isLoading = ref(true)
const errorMessage = ref('')

const fetchDashboardReport = async () => {
	isLoading.value = true
	errorMessage.value = ''

	try {
		const response = await axiosInstance.get<DashboardReport>(
				'report/dashboard/'
		)

		report.value = response.data
	} catch (error) {
		console.error('Failed to fetch dashboard report:', error)
		errorMessage.value = 'Unable to load dashboard reports. Please try again.'
	} finally {
		isLoading.value = false
	}
}

onMounted(fetchDashboardReport)

// Overview statistics
const statistics = computed(() => [
	{
		title: 'Total Families',
		value: report.value?.totalFamilies ?? 0,
		description: 'Registered families',
		icon: 'bx bx-home',
		color: 'text-emerald-600',
		background: 'bg-emerald-50'
	},
	{
		title: 'Total Members',
		value: report.value?.totalMembers ?? 0,
		description: 'Registered individuals',
		icon: 'bx bx-group',
		color: 'text-blue-600',
		background: 'bg-blue-50'
	},
	{
		title: 'Certificates Generated',
		value: report.value?.totalCertificates ?? 0,
		description: 'Total certificates generated',
		icon: 'bx bx-file',
		color: 'text-purple-600',
		background: 'bg-purple-50'
	}
])

// Monthly family registrations
const familyChartData = computed<ChartData<'line'>>(() => ({
	labels: report.value?.monthlyFamilyRegistrations.map(
			item => item.month
	) ?? [],
	datasets: [
		{
			label: 'New Families',
			data: report.value?.monthlyFamilyRegistrations.map(
					item => item.count
			) ?? [],
			borderColor: '#059669',
			backgroundColor: 'rgba(5, 150, 105, 0.10)',
			fill: true,
			tension: 0.4,
			pointRadius: 3,
			pointHoverRadius: 6
		}
	]
}))

const familyChartOptions: ChartOptions<'line'> = {
	responsive: true,
	maintainAspectRatio: false,
	plugins: {
		legend: {
			display: false
		}
	},
	scales: {
		y: {
			beginAtZero: true,
			ticks: {
				precision: 0
			},
			grid: {
				color: '#f1f5f9'
			}
		},
		x: {
			grid: {
				display: false
			}
		}
	}
}

// Monthly certificates generated
const certificateChartData = computed<ChartData<'bar'>>(() => ({
	labels: report.value?.monthlyCertificates.map(
			item => item.month
	) ?? [],
	datasets: [
		{
			label: 'Certificates',
			data: report.value?.monthlyCertificates.map(
					item => item.count
			) ?? [],
			backgroundColor: '#6366f1',
			borderRadius: 5,
			maxBarThickness: 30
		}
	]
}))

const certificateChartOptions: ChartOptions<'bar'> = {
	responsive: true,
	maintainAspectRatio: false,
	plugins: {
		legend: {
			display: false
		}
	},
	scales: {
		y: {
			beginAtZero: true,
			ticks: {
				precision: 0
			},
			grid: {
				color: '#f1f5f9'
			}
		},
		x: {
			grid: {
				display: false
			}
		}
	}
}

// Recent activities
const recentActivities = computed(
		() => report.value?.recentActivities ?? []
)

const getActivityStyle = (type: RecentActivity['type']) => {
	switch (type) {
		case 'FAMILY':
			return {
				icon: 'bx bx-home',
				color: 'text-emerald-600',
				background: 'bg-emerald-50'
			}
		case 'MEMBER':
			return {
				icon: 'bx bx-user-plus',
				color: 'text-blue-600',
				background: 'bg-blue-50'
			}
		case 'CERTIFICATE':
			return {
				icon: 'bx bx-file',
				color: 'text-purple-600',
				background: 'bg-purple-50'
			}
	}
}

const formatDate = (date: string) => {
	return new Date(date).toLocaleString('en-PH', {
		month: 'short',
		day: 'numeric',
		year: 'numeric',
		hour: 'numeric',
		minute: '2-digit'
	})
}
</script>

<template>
	<MainLayout>
		<div class="space-y-4">
			<div>
				<h2 class="text-2xl font-bold text-gray-800">
					Dashboard
				</h2>
				<p class="mt-1 text-lg text-gray-500">
					Welcome back, {{ username }}. Here's an overview of your parish records.
				</p>
			</div>

			<!-- Error -->
			<div
					v-if="errorMessage"
					class="flex items-center justify-between rounded-lg border border-red-200 bg-red-50 px-4 py-3">
				<p class="text-sm text-red-600">
					{{ errorMessage }}
				</p>
				<button
						@click="fetchDashboardReport"
						class="text-sm font-medium text-red-700 hover:text-red-800">
					Retry
				</button>
			</div>

			<!-- Statistics -->
			<div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">
				<div
						v-for="stat in statistics"
						:key="stat.title"
						class="rounded-xl border border-gray-200 bg-white p-5">
					<div class="flex items-center justify-between">
						<div>
							<p class="text-lg font-medium text-gray-500">
								{{ stat.title }}
							</p>
							<h2 class="mt-2 text-3xl font-semibold text-gray-800">
								{{ isLoading ? '—' : stat.value.toLocaleString() }}
							</h2>
							<p class="mt-2 text-sm text-gray-400">
								{{ stat.description }}
							</p>
						</div>
						<div
								class="flex h-12 w-12 items-center justify-center rounded-xl"
								:class="stat.background">
							<i :class="[stat.icon, stat.color]" class="text-2xl" />
						</div>
					</div>
				</div>
			</div>

			<!-- Charts -->
			<div class="grid grid-cols-1 gap-5 xl:grid-cols-2">
				<!-- Family Registrations -->
				<div class="rounded-xl border border-gray-200 bg-white p-5">
					<div class="mb-5">
						<h2 class="text-lg font-semibold text-gray-800">
							Family Registrations
						</h2>
						<p class="mt-1 text-sm text-gray-500">
							Monthly overview of newly registered families
						</p>
					</div>

					<div class="flex h-72 items-center justify-center">
            <span v-if="isLoading"
                  class="text-sm text-gray-400">
              Loading chart...
            </span>
						<Line
								v-else-if="report"
								:data="familyChartData"
								:options="familyChartOptions"
						/>
					</div>
				</div>

				<!-- Certificates Generated -->
				<div class="rounded-xl border border-gray-200 bg-white p-5">
					<div class="mb-5">
						<h2 class="text-lg font-semibold text-gray-800">
							Certificates Generated
						</h2>
						<p class="mt-1 text-sm text-gray-500">
							Monthly overview of generated certificates
						</p>
					</div>

					<div class="flex h-72 items-center justify-center">
            <span v-if="isLoading"
                  class="text-sm text-gray-400">
              Loading chart...
            </span>

						<Bar
								v-else-if="report"
								:data="certificateChartData"
								:options="certificateChartOptions"
						/>
					</div>
				</div>
			</div>

			<!-- Recent Activities -->
			<div class="rounded-xl border border-gray-200 bg-white">
				<div class="border-b border-gray-100 px-5 py-4">
					<h2 class="text-lg font-semibold text-gray-800">
						Recent Activities
					</h2>
					<p class="mt-1 text-sm text-gray-500">
						Latest activities recorded in the system
					</p>
				</div>

				<div class="divide-y divide-gray-100">
					<!-- Loading -->
					<div v-if="isLoading"
					     class="px-5 py-8 text-center text-sm text-gray-400">
						Loading recent activities...
					</div>

					<!-- Empty -->
					<div v-else-if="recentActivities.length === 0"
					     class="px-5 py-8 text-center text-sm text-gray-400">
						No recent activities found.
					</div>

					<!-- Activities -->
					<div v-else
					     v-for="(activity, index) in recentActivities"
					     :key="`${activity.type}-${activity.date}-${index}`"
					     class="flex items-center gap-4 px-5 py-4">
						<div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg"
						     :class="getActivityStyle(activity.type).background">
							<i :class="[ getActivityStyle(activity.type).icon, getActivityStyle(activity.type).color ]"
							   class="text-xl" />
						</div>

						<div class="min-w-0 flex-1">
							<p class="text-sm font-medium text-gray-800">
								{{ activity.title }}
							</p>
							<p class="mt-1 text-xs text-gray-500">
								{{ activity.description }}
							</p>
							<p v-if="activity.generatedBy"
							   class="mt-1 text-xs text-gray-400">
								Generated by {{ activity.generatedBy }}
							</p>
						</div>
						<span class="shrink-0 text-right text-xs text-gray-400">
              {{ formatDate(activity.date) }}
            </span>
					</div>
				</div>
			</div>
		</div>
	</MainLayout>
</template>