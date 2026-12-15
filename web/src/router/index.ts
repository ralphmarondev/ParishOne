import {createRouter, createWebHashHistory} from 'vue-router'
import {useAuthStore} from '@/stores/auth.ts'

const router = createRouter({
	history: createWebHashHistory(import.meta.env.BASE_URL),
	routes: [
		{
			path: '/',
			name: 'welcome',
			component: () => import('@/views/welcome/WelcomeIndex.vue'),
			meta: {title: 'Welcome'}
		},
		{
			path: '/login',
			name: 'login',
			component: () => import('@/views/auth/login/LoginIndex.vue'),
			meta: {title: 'Login'}
		},
		{
			path: '/dashboard',
			name: 'dashboard',
			component: () => import('@/views/dashboard/DashboardIndex.vue'),
			meta: {requiresAuth: true, title: 'Dashboard'}
		},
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
		},
		{
			path: '/reports',
			name: 'reports',
			component: () => import('@/views/reports/ReportsIndex.vue'),
			meta: {requiresAuth: true, title: 'Reports'}
		},
		{
			path: '/accounts',
			name: 'accounts',
			component: () => import('@/views/accounts/account-list/AccountListIndex.vue'),
			meta: {requiresAuth: true, requiresAdmin: true, title: 'Accounts'}
		},
		{
			path: '/profile',
			name: 'profile',
			component: () => import('@/views/profile/ProfileIndex.vue'),
			meta: {requiresAuth: true, title: 'Profile'}
		},
		{
			path: '/settings',
			name: 'settings',
			component: () => import('@/views/settings/SettingsIndex.vue'),
			meta: {requiresAuth: true, title: 'Settings'}
		},
		{
			path: '/forbidden-page',
			name: 'forbidden-page',
			component: () => import('@/views/errors/ForbiddenIndex.vue'),
			meta: {title: 'Forbidden Page'}
		},
		{
			path: '/:pathMatch(.*)*',
			name: 'not-found',
			component: () => import('@/views/errors/NotFoundIndex.vue'),
			meta: {title: 'Page Not Found'}
		}
	],
	scrollBehavior(to) {
		if (to.hash) {
			return {
				el: to.hash,
				behavior: 'smooth'
			}
		}
		return {top: 0}
	}
})

router.beforeEach(async (to, _, next) => {
	const authStore = useAuthStore()
	authStore.loadTokens()

	if (to.meta.requiresAuth && !authStore.account) {
		await authStore.loadAccount()
	}

	if (to.meta.requiresAuth && !authStore.account) {
		return next({name: 'login'})
	}

	if (to.meta.requiresAdmin && authStore.account?.role !== 'Administrator') {
		return next({name: 'forbidden-page', replace: true})
	}

	if (to.name === 'login' && authStore.account) {
		return next({name: 'dashboard'})
	}

	document.title = `${to.meta.title ?? 'Welcome'} | Parish One`
	next()
})

export default router
