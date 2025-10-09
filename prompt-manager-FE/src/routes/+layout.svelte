<script lang="ts">
	import '../app.css';
	import favicon from '$lib/assets/favicon.svg';
	import Topbar from "$lib/components/Topbar.svelte";
  import Sidebar from "$lib/components/Sidebar.svelte";
	import { SvelteToast } from '@zerodevx/svelte-toast';
	let { children } = $props();
	const options = {
		duration: 3000, // 3 seconds
		intro: { x: 256 } // slide from right
	};
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
</svelte:head>

<!-- Top navigation bar -->
<Topbar />

<div class="flex min-h-screen bg-gray-50">
  <!-- Sidebar (responsive) -->
  <Sidebar />

  <!-- Page content -->
  <main class="flex-1 p-6">
    {@render children?.()}
  </main>
</div>

<SvelteToast {options} />


