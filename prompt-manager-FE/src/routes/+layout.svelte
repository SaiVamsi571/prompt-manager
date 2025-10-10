<script lang="ts">
	import '../app.css';
	import favicon from '$lib/assets/favicon.svg';
	import Topbar from '$lib/components/Topbar.svelte';
	import Sidebar from '$lib/components/Sidebar.svelte';
	import { SvelteToast } from '@zerodevx/svelte-toast';
	import { page } from '$app/stores';
	import { getAuth } from '$lib/api/auth';

	let { children } = $props();

	const a = getAuth();
    const user = a.user;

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

{#if hideLayout}
	<!-- Auth layout -->
	<main class="flex items-center justify-center min-h-screen bg-gray-50">
		<div class="w-full max-w-md bg-white rounded-xl shadow p-8">
			{@render children?.()}
		</div>
	</main>
{:else}
	<!-- Main app layout -->
	<Topbar {user}/>
	<div class="flex min-h-screen bg-gray-50">
		<Sidebar />
		<main class="flex-1 p-6">
			{@render children?.()}
		</main>
	</div>
{/if}

<SvelteToast {options} />
