<script lang="ts">
	import { goto } from '$app/navigation';
	import { sidebarOpen } from '$lib/stores/ui';
	import { LogOut } from 'lucide-svelte';
	export let user: { userId: number; email: string } | null = null;

	function toggleSidebar() {
		sidebarOpen.update((v) => !v);
	}

	async function logout() {
		localStorage.removeItem('token');
		localStorage.removeItem('user');
		localStorage.removeItem('userId');
		// Redirect to login page after logout
		await goto('/login', { invalidateAll: true });
	}
</script>

<header class="border-b border-gray-200 bg-white shadow-sm">
	<div class="mx-2 px-4 sm:px-6 lg:px-8">
		<div class="flex h-16 items-center justify-between">
			<!-- Left: Brand -->
			<div class="flex items-center">
				<a href="/" class="text-xl font-bold text-indigo-600">Prompt Manager</a>
			</div>

			<!-- Right: User Info + Logout + Mobile Menu -->
			<div class="flex items-center space-x-4">
				{#if user}
					<span class="hidden text-gray-700 sm:block">{user.email}</span>

					<button
						on:click={logout}
						class="text-gray-600 transition-colors hover:text-red-600"
						title="Logout"
					>
						<LogOut size="18" />
					</button>
				{/if}

				<!-- Mobile menu button -->
				<button
					title="toggle-side-bar"
					class="rounded-md p-2 text-gray-600 hover:bg-gray-100 sm:hidden"
					on:click={toggleSidebar}
				>
					<svg
						class="h-6 w-6"
						xmlns="http://www.w3.org/2000/svg"
						fill="none"
						viewBox="0 0 24 24"
						stroke="currentColor"
					>
						<path
							stroke-linecap="round"
							stroke-linejoin="round"
							stroke-width="2"
							d="M4 6h16M4 12h16M4 18h16"
						/>
					</svg>
				</button>
			</div>
		</div>
	</div>
</header>
