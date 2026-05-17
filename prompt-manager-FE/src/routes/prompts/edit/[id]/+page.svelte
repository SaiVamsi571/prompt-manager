<script>
	import { page } from '$app/stores';
	import { onMount } from 'svelte';
	import { toast } from '@zerodevx/svelte-toast';
	import { getAuth } from '$lib/api/auth';
	import { goto } from '$app/navigation';

	const API_BASE = 'http://localhost:8082/api/prompts';

	/**
	 * @type {string | undefined}
	 */
	let promptId;

	/**
	 * @type {string | null}
	 */
	let token = null;
	let user = null;
	/**
	 * @type {string | null}
	 */
	let userId = null;

	/**
	 * @type {{ title: string; content: string; aiTool: string; } | null}
	 */
	let prompt = null;

	// Form fields
	let title = '';
	let content = '';
	let aiTool = '';
	let suggestedTool = '';
	/**
	 * @type {number | NodeJS.Timeout}
	 */
	let predictTimer;

	$: {
		if (title || content) {
			clearTimeout(predictTimer);
			predictTimer = setTimeout(async () => {
				try {
					const res = await fetch('http://localhost:8002/predict', {
						method: 'POST',
						headers: { 'Content-Type': 'application/json' },
						body: JSON.stringify({ title, content })
					});
					if (res.ok) {
						const data = await res.json();
						suggestedTool = data.suggested_tool || '';
					}
				} catch (err) {
					// ignore
				}
			}, 500);
		}
	}

	// Load prompt from API
	onMount(async () => {
		promptId = $page.params.id;

		// Get auth info
		const auth = getAuth();
		userId = auth.userId;

		try {
			const res = await fetch(`${API_BASE}/${promptId}?userId=${userId}`, {
				headers: {
					'Content-Type': 'application/json',
					Authorization: `Bearer ${token}` // if you use auth
				}
			});

			if (!res.ok) throw new Error('Failed to fetch prompt');

			prompt = await res.json();

			// Populate form fields
			// @ts-ignore
			title = prompt.title;
			// @ts-ignore
			content = prompt.content;
			// @ts-ignore
			aiTool = prompt.aiTool;
		} catch (err) {
			console.error(err);
			toast.push('Error loading prompt');
		}
	});

	// Save changes
	async function saveChanges() {
		try {
			const updatedPrompt = {
				...prompt,
				title,
				content,
				aiTool
			};

			if (!updatedPrompt.title || !updatedPrompt.content || !updatedPrompt.aiTool) {
				toast.push('Please fill in all fields.');
				return;
			}

			const res = await fetch(`${API_BASE}/${promptId}?userId=${userId}`, {
				method: 'PUT',
				headers: {
					'Content-Type': 'application/json',
					Authorization: `Bearer ${token}` // if required
				},
				body: JSON.stringify(updatedPrompt)
			});

			if (!res.ok) throw new Error('Failed to update prompt');

			const saved = await res.json();
			toast.push('Prompt updated successfully!');
			prompt = saved; // update local copy
			goto('/prompts');
		} catch (err) {
			console.error(err);
			toast.push('Error updating prompt');
		}
	}
</script>

{#if prompt}
	<h2 class="mb-6 text-2xl font-bold">Edit Prompt - {title}</h2>

	<div class="max-w-4xl rounded-lg bg-white p-6 shadow">
		<label class="mb-2 block font-semibold">Title</label>
		<input type="text" bind:value={title} class="mb-4 w-full rounded-md border p-2" />

		<label class="mb-2 block font-semibold">Content</label>
		<textarea rows="6" bind:value={content} class="mb-4 w-full rounded-md border p-2"></textarea>

		<label class="mb-2 block flex items-center gap-2 font-semibold">
			Tool
			{#if suggestedTool}
				<button
					type="button"
					class="rounded-full bg-blue-100 px-2 py-1 text-xs text-blue-800 transition hover:bg-blue-200"
					on:click={() => (aiTool = suggestedTool)}
				>
					Auto-suggested: {suggestedTool}
				</button>
			{/if}
		</label>
		<select bind:value={aiTool} class="mb-4 w-full rounded-md border bg-white p-2">
			<option value="">Select a tool</option>
			<option value="ChatGPT">ChatGPT</option>
			<option value="Gemini">Gemini</option>
			<option value="Claude">Claude</option>
			<option value="Copilot">Copilot</option>
			<option value="Perplexity">Perplexity</option>
		</select>

		<button
			on:click={saveChanges}
			class="rounded bg-blue-700 px-6 py-2 text-white hover:bg-blue-800"
		>
			Save Changes
		</button>
	</div>
{:else}
	<p>Loading prompt...</p>
{/if}
