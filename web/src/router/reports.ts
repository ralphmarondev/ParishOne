import type {RouteRecordRaw} from 'vue-router'

export const reportsRoutes: RouteRecordRaw[] = [
	{
		path: '/reports',
		name: 'reports',
		component: () => import('@/views/reports/ReportsIndex.vue'),
		meta: {requiresAuth: true, title: 'Reports'}
	},
	{
		path: '/baptismal',
		name: 'baptismal',
		component: () => import('@/views/reports/baptismal/BaptismalIndex.vue'),
		meta: {requiresAuth: true, title: 'Baptismal'}
	},
	{
		path: '/confirmation',
		name: 'confirmation',
		component: () => import('@/views/reports/confirmation/ConfirmationIndex.vue'),
		meta: {requiresAuth: true, title: 'Confirmation'}
	}
]