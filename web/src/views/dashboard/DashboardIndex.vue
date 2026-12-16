<script setup lang="ts">
import {computed, onMounted} from 'vue'
import {useAuthStore} from '@/stores/auth.ts'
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

const authStore = useAuthStore()

onMounted(() => {
	console.log(`Username: ${authStore.account?.username}`)
})

const username = computed(() => authStore.account?.username ?? 'Administrator')

// Overview statistics
const statistics = [
	{
		title: 'Total Families',
		value: '1,250',
		description: 'Registered families',
		icon: 'bx bx-home',
		color: 'text-emerald-600',
		background: 'bg-emerald-50'
	},
	{
		title: 'Total Members',
		value: '3,840',
		description: 'Registered individuals',
		icon: 'bx bx-group',
		color: 'text-blue-600',
		background: 'bg-blue-50'
	},
	{
		title: 'Certificates Generated',
		value: '328',
		description: 'Total certificates generated',
		icon: 'bx bx-file',
		color: 'text-purple-600',
		background: 'bg-purple-50'
	}
]

// Monthly family registrations
const familyChartData: ChartData<'line'> = {
	labels: [
		'January', 'February', 'March', 'April',
		'May', 'June', 'July', 'August',
		'September', 'October', 'November', 'December'
	],
	datasets: [
		{
			label: 'New Families',
			data: [12, 19, 15, 28, 23, 34, 30, 41, 36, 48, 43, 52],
			borderColor: '#059669',
			backgroundColor: 'rgba(5, 150, 105, 0.10)',
			fill: true,
			tension: 0.4,
			pointRadius: 3,
			pointHoverRadius: 6
		}
	]
}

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
const certificateChartData: ChartData<'bar'> = {
	labels: [
		'January', 'February', 'March', 'April',
		'May', 'June', 'July', 'August',
		'September', 'October', 'November', 'December'
	],
	datasets: [
		{
			label: 'Certificates',
			data: [18, 24, 15, 32, 27, 40, 35, 48, 38, 55, 46, 62],
			backgroundColor: '#6366f1',
			borderRadius: 5,
			maxBarThickness: 30
		}
	]
}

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
const recentActivities = [
	{
		title: 'New family registered',
		description: 'Dela Cruz Family',
		date: 'Today, 9:30 AM',
		icon: 'bx bx-home',
		color: 'text-emerald-600',
		background: 'bg-emerald-50'
	},
	{
		title: 'Certificate generated',
		description: 'Baptismal Certificate',
		date: 'Today, 8:45 AM',
		icon: 'bx bx-file',
		color: 'text-purple-600',
		background: 'bg-purple-50'
	},
	{
		title: 'New member added',
		description: 'Juan Dela Cruz',
		date: 'Yesterday, 3:20 PM',
		icon: 'bx bx-user-plus',
		color: 'text-blue-600',
		background: 'bg-blue-50'
	},
	{
		title: 'Certificate generated',
		description: 'Marriage Certificate',
		date: 'Yesterday, 10:15 AM',
		icon: 'bx bx-file',
		color: 'text-purple-600',
		background: 'bg-purple-50'
	},
	{
		title: 'New family registered',
		description: 'Santos Family',
		date: 'December 14, 2026',
		icon: 'bx bx-home',
		color: 'text-emerald-600',
		background: 'bg-emerald-50'
	}
]
</script>

<template>
	<MainLayout>
		<div class="space-y-4">
			<div>
				<h2 class="text-2xl font-bold text-gray-800">Dashboard</h2>
				<p class="text-sm text-gray-500 mt-1">
					Welcome back, {{ username }}. Here's an overview of your parish records.
				</p>
			</div>

			<!-- Statistics -->
			<div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">
				<div v-for="stat in statistics"
				     :key="stat.title"
				     class="rounded-xl border border-gray-200 bg-white p-5">
					<div class="flex items-center justify-between">
						<div>
							<p class="text-sm font-medium text-gray-500">
								{{ stat.title }}
							</p>
							<h2 class="mt-2 text-3xl font-semibold text-gray-800">
								{{ stat.value }}
							</h2>
							<p class="mt-2 text-xs text-gray-400">
								{{ stat.description }}
							</p>
						</div>

						<div class="flex h-12 w-12 items-center justify-center rounded-xl"
						     :class="stat.background">
							<i :class="[stat.icon, stat.color]" class="text-2xl"></i>
						</div>
					</div>
				</div>
			</div>

			<!-- Charts -->
			<div class="grid grid-cols-1 gap-5 xl:grid-cols-2">
				<!-- Family Registrations -->
				<div class="rounded-xl border border-gray-200 bg-white p-5">
					<div class="mb-5">
						<h2 class="font-semibold text-gray-800">
							Family Registrations
						</h2>
						<p class="mt-1 text-sm text-gray-500">
							Monthly overview of newly registered families
						</p>
					</div>

					<div class="h-72">
						<Line
								:data="familyChartData"
								:options="familyChartOptions"
						/>
					</div>
				</div>

				<!-- Certificates Generated -->
				<div class="rounded-xl border border-gray-200 bg-white p-5">
					<div class="mb-5">
						<h2 class="font-semibold text-gray-800">
							Certificates Generated
						</h2>
						<p class="mt-1 text-sm text-gray-500">
							Monthly overview of generated certificates
						</p>
					</div>

					<div class="h-72">
						<Bar
								:data="certificateChartData"
								:options="certificateChartOptions"
						/>
					</div>
				</div>
			</div>

			<!-- Recent Activities -->
			<div class="rounded-xl border border-gray-200 bg-white">
				<div class="border-b border-gray-100 px-5 py-4">
					<h2 class="font-semibold text-gray-800">
						Recent Activities
					</h2>
					<p class="mt-1 text-sm text-gray-500">
						Latest activities recorded in the system
					</p>
				</div>

				<div class="divide-y divide-gray-100">
					<div
							v-for="(activity, index) in recentActivities"
							:key="index"
							class="flex items-center gap-4 px-5 py-4">
						<div
								class="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg"
								:class="activity.background">
							<i :class="[activity.icon, activity.color]"
							   class="text-xl"
							/>
						</div>

						<div class="min-w-0 flex-1">
							<p class="text-sm font-medium text-gray-800">
								{{ activity.title }}
							</p>
							<p class="mt-1 text-xs text-gray-500">
								{{ activity.description }}
							</p>
						</div>

						<span class="shrink-0 text-xs text-gray-400">
              {{ activity.date }}
            </span>
					</div>
				</div>
			</div>
		</div>
	</MainLayout>
</template>