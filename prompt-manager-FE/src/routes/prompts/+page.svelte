<script>
	import { goto } from '$app/navigation';
	import { Edit, Trash2, Heart, Copy } from 'lucide-svelte';

	import { toast } from '@zerodevx/svelte-toast';

	let prompts = [
		{ id: 1, title: 'Cold Email Subject Lines', tool: 'ChatGPT', isFavourite: true },
		{ id: 2, title: 'Social Media Caption Ideas', tool: 'Gemini', isFavourite: false },
		{ id: 3, title: 'Blog Title Generator', tool: 'Claude', isFavourite: false },
		{ id: 4, title: 'Product Description Helper', tool: 'ChatGPT', isFavourite: true },
		{ id: 5, title: 'YouTube Video Script', tool: 'ChatGPT', isFavourite: false },
		{ id: 6, title: 'Newsletter Introduction', tool: 'Gemini', isFavourite: false }
	];

	let selectedTool = 'All';
	let search = '';
	let showFavourites = false;

	// --- Logic ---

	/**
	 * @param {number} id
	 */
	function toggleFavorite(id) {
		prompts = prompts.map((p) => (p.id === id ? { ...p, isFavourite: !p.isFavourite } : p));
	}

	/**
	 * @param {{ id: any; title: any; tool?: string; isFavourite?: boolean; }} prompt
	 */
	function handleDelete(prompt) {
		if (confirm(`Delete "${prompt.title}"?`)) {
			prompts = prompts.filter((p) => p.id !== prompt.id);
		}
	}

	/**
	 * @param {{ id?: number; title: any; tool?: string; isFavourite?: boolean; }} prompt
	 */
	function copyPrompt(prompt) {
		navigator.clipboard.writeText(prompt.title);
		toast.push('Prompt copied!');
	}

	// --- Derived filtered list ---
	$: filteredPrompts = prompts.filter((p) => {
		const matchesSearch = p.title.toLowerCase().includes(search.toLowerCase());
		const matchesTool = selectedTool === 'All' || p.tool === selectedTool;
		const matchesFav = !showFavourites || p.isFavourite;
		return matchesSearch && matchesTool && matchesFav;
	});
</script>

<h2 class="mb-6 text-2xl font-bold">My Prompts</h2>

<!-- Filters -->
<div class="mb-6 flex flex-col justify-between gap-4 md:flex-row">
	<!-- Search -->
	<input
		type="text"
		placeholder="Search by keyword..."
		bind:value={search}
		class="flex-1 rounded-md border p-2"
	/>

	<!-- Tool Filter -->
	<div class="flex items-center gap-3">
		<label class="font-semibold text-gray-600">Tool:</label>
		<select bind:value={selectedTool} class="rounded-md border p-2">
			<option>All</option>
			<option>ChatGPT</option>
			<option>Gemini</option>
			<option>Claude</option>
		</select>
	</div>

	<!-- Favorite Filter -->
	<div class="flex items-center gap-2">
		<input type="checkbox" id="favFilter" bind:checked={showFavourites} class="h-4 w-4" />
		<label for="favFilter" class="cursor-pointer font-semibold text-gray-600">
			Favourites only
		</label>
	</div>
</div>

<!-- Prompts Grid -->
{#if filteredPrompts.length > 0}
	<div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
		{#each filteredPrompts as prompt (prompt.id)}
			<div
				class="cursor-pointer rounded-lg bg-white p-4 shadow transition hover:shadow-lg"
				on:click={() => goto(`/prompts/${prompt.id}`)}
				aria-hidden="true"
			>
				<h3 class="mb-1 text-lg font-bold">{prompt.title}</h3>
				<p class="mb-3 text-sm text-gray-500">AI Tool: {prompt.tool}</p>

				<div class="flex items-center gap-3 text-gray-600">
					<!-- Edit -->
					<a
						href={'/prompts/edit/' + prompt.id}
						on:click|stopPropagation
						class="hover:text-blue-600"
						title="Edit"
					>
						<Edit size="18" />
					</a>

					<!-- Delete -->
					<button
						on:click|stopPropagation={() => handleDelete(prompt)}
						class="hover:text-red-600"
						title="Delete"
					>
						<Trash2 size="18" />
					</button>

					<!-- Favourite -->
					<button
						on:click|stopPropagation={() => toggleFavorite(prompt.id)}
						title={prompt.isFavourite ? 'Unfavorite' : 'Favorite'}
						class="transition"
					>
						<Heart
							size="18"
							class={prompt.isFavourite
								? 'fill-red-500 text-red-500 hover:text-red-600'
								: 'text-gray-600 hover:text-red-500'}
						/>
					</button>

					<!-- Copy -->
					<button
						on:click|stopPropagation={() => copyPrompt(prompt)}
						title="Copy"
						class="hover:text-green-600"
					>
						<Copy size="18" />
					</button>
				</div>
			</div>
		{/each}
	</div>
{:else}
	<p class="mt-6 text-center text-gray-500">No prompts match your filters.</p>
{/if}
