import type {RouteRecordRaw} from 'vue-router'

export const familiesRoutes: RouteRecordRaw[] = [
	{
		path: '/families',
		name: 'families',
		component: () => import('@/views/families/FamilyIndex.vue'),
		meta: {requiresAuth: true, title: 'Families'}
	},
	{
		path: '/families/:id/members',
		name: 'members',
		component: () => import('@/views/families/members/MembersIndex.vue'),
		meta: {requiresAuth: true, title: 'Members'}
	}
]