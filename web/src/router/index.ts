import {createRouter, createWebHashHistory} from 'vue-router'
import {useAuthStore} from '@/stores/auth.ts'

const router = createRouter({
	history: createWebHashHistory(import.meta.env.BASE_URL),
	routes: [
		{
			path: '/',
			name: 'welcome',
			meta: {title: 'Welcome'},
			component: () => import('@/views/welcome/WelcomeIndex.vue')
		},
		{
			path: '/login',
			name: 'login',
			meta: {title: 'Login'},
			component: () => import('@/views/auth/login/LoginIndex.vue')
		},
		{
			path: '/dashboard',
			name: 'dashboard',
			meta: {requiresAuth: true, title: 'Dashboard'},
			component: () => import('@/views/dashboard/DashboardIndex.vue')
		},
		{
			path: '/families',
			name: 'families',
			meta: {requiresAuth: true, title: 'Families'},
			component: () => import('@/views/families/FamiliesIndex.vue')
		},
		{
			path: '/members',
			name: 'members',
			meta: {requiresAuth: true, title: 'Members'},
			component: () => import('@/views/members/MembersIndex.vue')
		},
		{
			path: '/reports',
			name: 'reports',
			meta: {requiresAuth: true, title: 'Reports'},
			component: () => import('@/views/reports/ReportsIndex.vue')
		},
		{
			path: '/accounts',
			name: 'accounts',
			meta: {requiresAuth: true, title: 'Accounts'},
			component: () => import('@/views/accounts/account-list/AccountListIndex.vue')
		},
		{
			path: '/profile',
			name: 'profile',
			meta: {requiresAuth: true, title: 'Profile'},
			component: () => import('@/views/profile/ProfileIndex.vue')
		},
		{
			path: '/settings',
			name: 'settings',
			meta: {requiresAuth: true, title: 'Settings'},
			component: () => import('@/views/settings/SettingsIndex.vue')
		},
		{
			path: '/:pathMatch(.*)*',
			name: 'not-found',
			component: () => import('@/views/errors/NotFound.vue'),
			meta: {title: 'Page Not Found'}
		}
	]
})

router.beforeEach((to) => {
	const authStore = useAuthStore()
	authStore.loadTokens()

	if (to.meta.requiresAuth && !authStore.accessToken) {
		return {name: 'login'}
	}

	document.title = `${to.meta.title ?? 'Registry'} | Registry`
})

export default router
