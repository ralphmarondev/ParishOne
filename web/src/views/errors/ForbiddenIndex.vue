<template>
	<div class="min-h-screen flex items-center justify-center bg-emerald-50 px-4">
		<div class="w-full max-w-md text-center">
			<div class="flex justify-center mb-6">
				<div class="w-24 h-24 rounded-full bg-emerald-100 flex items-center justify-center">
					<i class="bx bx-lock-alt text-5xl text-emerald-600" />
				</div>
			</div>
			<h1 class="text-7xl font-bold text-emerald-600">
				403
			</h1>
			<h2 class="text-2xl font-bold text-gray-800 mt-4">
				Access Forbidden
			</h2>
			<p class="text-gray-500 mt-3 leading-relaxed">
				Sorry, you don't have permission to access this page.
				Please contact your administrator if you believe this is a mistake.
			</p>
			<RouterLink
					to="/dashboard"
					class="mt-8 inline-flex items-center gap-2 px-6 py-3 bg-emerald-600 hover:bg-emerald-700 text-white font-medium rounded-lg transition-colors duration-200">
				Back to Dashboard
			</RouterLink>
			<p class="text-xs text-gray-400 mt-8">
				&copy; {{ new Date().getFullYear() }} Parish One. All Rights Reserved.
			</p>
		</div>
	</div>
</template>