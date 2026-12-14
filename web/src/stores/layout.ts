import {ref} from 'vue'
import {defineStore} from 'pinia'

export const useLayoutStore = defineStore('layout-store', () => {
	const currentPage = ref('Dashboard')

	function setCurrentPage(page: string) {
		currentPage.value = page
	}

	return {
		setCurrentPage,
		currentPage
	}
})