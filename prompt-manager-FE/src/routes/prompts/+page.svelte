<script lang="ts">
	import { goto } from '$app/navigation';
	import { Edit, Trash2, Heart, Copy } from 'lucide-svelte';
	import { toast } from '@zerodevx/svelte-toast';
	import { getAuth } from '$lib/api/auth';

	const API_BASE = 'http://localhost:8082/api/prompts';

	/**
	 * @type {string | null}
	 */
	let token = null;
	/**
	 * @type {{ id: any; } | null}
	 */
	let user = null;

	/**
	 * @type {string | null}
	 */
	let userId: string | null = null;

	let prompts: any[] | null | undefined = [];
	let selectedTool = 'All';
	let search = '';
	let isSemanticSearch = false;
	let showFavourites = false;
	let currentPage = 0;
	let totalPages = 0;
	let loading = false;

	// --- Fetch Prompts from Backend ---
	async function fetchPrompts(page = 0) {
		try {
			loading = true;

			if (isSemanticSearch && search.trim()) {
				// Call Python LLM microservice
				const res = await fetch('http://localhost:8003/prompt-assistant/search', {
					method: 'POST',
					headers: { 'Content-Type': 'application/json' },
					body: JSON.stringify({
						query: search,
						limit: 12,
						ai_tool: selectedTool,
						favorites_only: showFavourites
					})
				});
				if (!res.ok) throw new Error('Failed to load semantic search');
				const data = await res.json();
				prompts = data.results || [];
				totalPages = 1;
				currentPage = 0;
			} else {
				// Normal keyword search
				const params = new URLSearchParams();
				if (search.trim()) params.append('search', search);
				if (selectedTool !== 'All') params.append('aiTool', selectedTool);
				if (showFavourites) params.append('favorite', 'true');
				params.append('page', page.toString());
				params.append('size', '8');

				const res = await fetch(`${API_BASE}/search?${params.toString()}`);
				if (!res.ok) throw new Error('Failed to load prompts');
				const data = await res.json();

				prompts = data.content || [];
				totalPages = data.totalPages || 0;
				currentPage = page;
			}
		} catch (err) {
			console.error(err);
			toast.push('Error fetching prompts');
		} finally {
			loading = false;
		}
	}

	const a = getAuth();
	token = a.token;
	user = a.user;
	userId = a.userId;

	$: {
		// Only track these variables for reactivity
		search;
		selectedTool;
		showFavourites;
		isSemanticSearch;

		// Run fetch when they change
		fetchPrompts(0);
	}

	// --- Actions ---
	async function toggleFavorite(prompt: { favorite: boolean; isFavourite: boolean; id: any }) {
		if (prompt) {
			prompt.favorite = !prompt.favorite;
			prompts = Array.isArray(prompts) ? prompts : [];
			prompts = [...prompts]; // ✅ trigger reactivity
			try {
				const body = JSON.stringify({ favorite: prompt.favorite, userId });
				await fetch(`${API_BASE}/${prompt.id}/favorite`, {
					method: 'PUT',
					headers: {
						'Content-Type': 'application/json'
					},
					body
				});
				toast.push(prompt.favorite ? 'Prompt added to favorites' : 'Prompt removed from favorites');
			} catch {
				console.warn('Failed to record copy event');
				prompt.favorite = !prompt.favorite;
				prompts = [...prompts];
				toast.push('Failed to update favorite');
			}
		}
	}

	async function handleDelete(prompt: { title: any; id: any }) {
		if (confirm(`Delete "${prompt.title}"?`)) {
			const res = await fetch(`${API_BASE}/${prompt.id}`, { method: 'DELETE' });
			if (res.ok) {
				toast.push('Prompt deleted');
				fetchPrompts(currentPage);
			} else {
				toast.push('Error deleting prompt');
			}
		}
	}

	async function copyPrompt(prompt: { content: any; title: any; id: any }) {
		navigator.clipboard.writeText(prompt.content || prompt.title);
		toast.push('Prompt copied!');
		try {
			await fetch(`${API_BASE}/${prompt.id}/copy?userId=${userId}`, { method: 'GET' });
		} catch {
			console.warn('Failed to record copy event');
		}
	}
</script>

<h2 class="mb-6 text-2xl font-bold">My Prompts</h2>

<!-- Filters -->
<div class="mb-6 flex flex-col justify-between gap-4 md:flex-row">
	<div class="flex flex-1 items-center gap-2">
		<input
			type="text"
			placeholder={isSemanticSearch ? 'Describe what you need...' : 'Search by keyword...'}
			bind:value={search}
			class="flex-1 rounded-md border p-2"
		/>
		<label
			class="flex cursor-pointer items-center gap-2 text-sm font-semibold whitespace-nowrap text-gray-600"
		>
			<input type="checkbox" bind:checked={isSemanticSearch} class="h-4 w-4" />
			Semantic Search
		</label>
	</div>

	<div class="flex items-center gap-3">
		<label class="font-semibold text-gray-600">Tool:</label>
		<select bind:value={selectedTool} class="rounded-md border p-2">
			<option>All</option>
			<option>ChatGPT</option>
			<option>Gemini</option>
			<option>Claude</option>
			<option>Copilot</option>
			<option>Perplexity</option>
		</select>
	</div>

	<div class="flex items-center gap-2">
		<input type="checkbox" id="favFilter" bind:checked={showFavourites} class="h-4 w-4" />
		<label for="favFilter" class="cursor-pointer font-semibold text-gray-600">
			Favourites only
		</label>
	</div>
</div>

{#if loading}
	<p class="text-gray-500">Loading prompts...</p>
{:else if prompts && prompts.length > 0}
	<div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
		{#each prompts as prompt (prompt.id)}
			<div
				class="cursor-pointer rounded-lg bg-white p-4 shadow transition hover:shadow-lg"
				on:click={() => goto(`/prompts/${prompt.id}`)}
				aria-hidden="true"
			>
				<h3 class="mb-1 text-lg font-bold">{prompt.title}</h3>
				<p class="mb-3 text-sm text-gray-500">AI Tool: {prompt.aiTool}</p>
				{#if prompt.similarity !== undefined}
					<p
						class="mb-3 inline-block rounded bg-green-50 px-2 py-1 text-xs font-semibold text-green-600"
					>
						Similarity: {(prompt.similarity * 100).toFixed(1)}%
					</p>
				{/if}

				<div class="flex items-center gap-3 text-gray-600">
					<a
						href={'/prompts/edit/' + prompt.id}
						on:click|stopPropagation
						class="hover:text-blue-600"
						title="Edit"
					>
						<Edit size="18" />
					</a>

					<button
						on:click|stopPropagation={() => handleDelete(prompt)}
						class="hover:text-red-600"
						title="Delete"
					>
						<Trash2 size="18" />
					</button>

					<button
						on:click|stopPropagation={() => toggleFavorite(prompt)}
						title={prompt.favorite ? 'Unfavorite' : 'Favorite'}
						class="transition"
					>
						<Heart
							size="18"
							class={prompt.favorite
								? 'fill-red-500 text-red-500 hover:text-red-600'
								: 'text-gray-600 hover:text-red-500'}
						/>
					</button>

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

	<!-- Pagination -->
	<div class="mt-6 flex justify-center gap-3">
		<button
			on:click={() => fetchPrompts(currentPage - 1)}
			disabled={currentPage === 0}
			class="rounded-md bg-gray-200 px-3 py-1 disabled:opacity-50"
		>
			Prev
		</button>
		<span>Page {currentPage + 1} of {totalPages}</span>
		<button
			on:click={() => fetchPrompts(currentPage + 1)}
			disabled={currentPage + 1 >= totalPages}
			class="rounded-md bg-gray-200 px-3 py-1 disabled:opacity-50"
		>
			Next
		</button>
	</div>
{:else}
	<p class="mt-6 text-center text-gray-500">No prompts found.</p>
{/if}
