<script lang="ts">
	import '../app.css';
	import favicon from '$lib/assets/favicon.svg';
	import Topbar from '$lib/components/Topbar.svelte';
	import Sidebar from '$lib/components/Sidebar.svelte';
	import { SvelteToast } from '@zerodevx/svelte-toast';
	import { page } from '$app/stores';
	import { getAuth } from '$lib/api/auth';
	import { goto } from '$app/navigation';

	let { children } = $props();

	let user = $state(null);

	$effect(() => {
		// Re-evaluate auth state whenever the route changes (like after login/logout)
		const currentPath = $page.url.pathname;
		const authData = getAuth();
		user = authData.user;
		
		// Auth Guard
		const isAuthPage = ['/login', '/register'].includes(currentPath);
		if (!authData.token && !isAuthPage) {
			goto('/login');
		}
	});

	const options = {
		duration: 3000,
		intro: { x: 256 }
	};

	// ✅ Use $derived instead of $:
	const hideLayout = $derived(
		['/login', '/register'].includes($page.url.pathname)
	);

</script>

<svelte:head>
	<link rel="icon" href={favicon} />
</svelte:head>

{#if !hideLayout}
	<Topbar {user}/>
{/if}

<div class={hideLayout ? "flex items-center justify-center min-h-screen bg-gray-50" : "flex min-h-screen bg-gray-50"}>
	{#if !hideLayout}
		<Sidebar />
	{/if}

	<main class={hideLayout ? "w-full max-w-md bg-white rounded-xl shadow p-8" : "flex-1 p-6"}>
		{@render children?.()}
	</main>
</div>

<SvelteToast {options} />
