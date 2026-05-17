<script>
	import { goto } from '$app/navigation';
	import { getAuth } from '$lib/api/auth';
	import { toast } from '@zerodevx/svelte-toast';
	import { onMount } from 'svelte';

	const API_BASE = 'http://localhost:8082/api/prompts';

	let title = '';
	let text = '';
	let tool = '';
	let suggestedTool = '';
	/**
	 * @type {number | NodeJS.Timeout}
	 */
	let predictTimer;

	$: {
		if (title || text) {
			clearTimeout(predictTimer);
			predictTimer = setTimeout(async () => {
				try {
					const res = await fetch('http://localhost:8002/predict', {
						method: 'POST',
						headers: { 'Content-Type': 'application/json' },
						body: JSON.stringify({ title, content: text })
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

	/**
	 * @type {string | null}
	 */
	let userId = null;

	onMount(async () => {
		// Get auth info
		const auth = getAuth();
		// @ts-ignore
		userId = auth.userId;
	});

	async function handleSubmit() {
		if (!title || !text || !tool) {
			toast.push('Please fill in all fields.');
			return;
		}

		const payload = {
			title,
			content: text,
			aiTool: tool,
			favorite: false,
			createdBy: userId
		};

		try {
			const res = await fetch(API_BASE, {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(payload)
			});

			if (!res.ok) {
				const err = await res.json();
				throw new Error(err.message || 'Failed to create prompt');
			}

			toast.push('Prompt created successfully!');
			goto('/prompts');
		} catch (err) {
			console.error(err);
			toast.push('Error creating prompt.');
		}
	}
</script>

<h2 class="mb-6 text-2xl font-bold">Create New Prompt</h2>

<div class="max-w-4xl rounded-lg bg-white p-6 shadow">
	<label class="mb-2 block font-semibold">Title</label>
	<input
		type="text"
		bind:value={title}
		placeholder="Enter prompt title"
		class="mb-4 w-full rounded-md border p-2"
	/>

	<label class="mb-2 block font-semibold">Prompt Text</label>
	<textarea
		rows="6"
		bind:value={text}
		placeholder="Enter your prompt content here..."
		class="mb-4 w-full rounded-md border p-2"
	></textarea>

	<label class="mb-2 block flex items-center gap-2 font-semibold">
		Tool
		{#if suggestedTool}
			<button
				type="button"
				class="rounded-full bg-blue-100 px-2 py-1 text-xs text-blue-800 transition hover:bg-blue-200"
				on:click={() => (tool = suggestedTool)}
			>
				Auto-suggested: {suggestedTool}
			</button>
		{/if}
	</label>
	<select bind:value={tool} class="mb-4 w-full rounded-md border bg-white p-2">
		<option value="">Select a tool</option>
		<option value="ChatGPT">ChatGPT</option>
		<option value="Gemini">Gemini</option>
		<option value="Claude">Claude</option>
		<option value="Copilot">Copilot</option>
		<option value="Perplexity">Perplexity</option>
	</select>

	<button
		on:click={handleSubmit}
		class="rounded bg-blue-700 px-6 py-2 text-white hover:bg-blue-800"
	>
		Create Prompt
	</button>
</div>
