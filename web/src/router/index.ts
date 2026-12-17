import {createRouter, createWebHashHistory} from 'vue-router'
import {useAuthStore} from '@/stores/auth.ts'
import {familiesRoutes} from '@/router/families.ts'
import {useLayoutStore} from '@/stores/layout.ts'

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
		...familiesRoutes,
		{
			path: '/certificates',
			name: 'certificates',
			component: () => import('@/views/certificates/CertificatesIndex.vue'),
			meta: {requiresAuth: true, title: 'Certificates'}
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
			component: () => import('@/views/accounts/AccountsIndex.vue'),
			meta: {requiresAuth: true, requiresAdmin: true, title: 'Accounts'}
		},
		{
			path: '/profile',
			name: 'profile',
			component: () => import('@/views/profile/ProfileIndex.vue'),
			meta: {requiresAuth: true, title: 'Profile'}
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
	const layoutStore = useLayoutStore()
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

	if (to.meta.title) {
		layoutStore.setCurrentPage(to.meta.title as string)
	}

	document.title = `${to.meta.title ?? 'Welcome'} | Parish One`
	next()
})

export default router
