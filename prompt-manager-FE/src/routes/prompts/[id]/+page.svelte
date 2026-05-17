<script>
	// @ts-nocheck

	import { page } from '$app/stores';
	import { getAuth } from '$lib/api/auth';
	import { onMount } from 'svelte';
	import { toast } from '@zerodevx/svelte-toast';
	import { goto } from '$app/navigation';
	import { Copy } from 'lucide-svelte';

	let promptId;
	/**
	 * @type {{ id: number; title: string; aiTool: string; content: string; views: number; copies: number; favorite: boolean; createdBy: number } | null}
	 */
	let prompt = null;

	const API_BASE = 'http://localhost:8082/api/prompts';

	/**
	 * @type {string | null}
	 */
	let token = null;
	let user = null;
	/**
	 * @type {string | null}
	 */
	let userId = null;

	onMount(async () => {
		promptId = $page.params.id;

		// Get auth info
		const auth = getAuth();
		token = auth.token;
		user = auth.user;
		userId = auth.userId;

		try {
			const res = await fetch(`${API_BASE}/${promptId}?userId=${userId}`, {
				headers: {
					'Content-Type': 'application/json',
					...(token ? { Authorization: `Bearer ${token}` } : {})
				}
			});

			if (!res.ok) {
				throw new Error('Failed to fetch prompt');
			}

			prompt = await res.json();
		} catch (err) {
			console.error(err);
			toast.push('Failed to load prompt.');
		}
	});

	let isImproving = false;
	/**
	 * @type {string | null}
	 */
	let improvedPrompt = null;
	/**
	 * @type {string | null}
	 */
	let improvedTitle = null;
	let improvementExplanation = '';

	async function handleDelete() {
		if (confirm(`Delete "${prompt?.title}"?`)) {
			const res = await fetch(`${API_BASE}/${prompt?.id}`, { method: 'DELETE' });
			if (res.ok) {
				toast.push('Prompt deleted');
				goto('/prompts');
			} else {
				toast.push('Error deleting prompt');
			}
		}
	}

	async function improvePrompt() {
		isImproving = true;
		improvedPrompt = null;
		improvedTitle = null;
		improvementExplanation = '';
		try {
			const res = await fetch('http://localhost:8003/prompt-assistant/improve', {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify({ prompt_id: prompt?.id, prompt_text: prompt?.content })
			});
			if (!res.ok) throw new Error('Failed to improve prompt');
			const data = await res.json();
			improvedPrompt = data.improved_prompt;
			improvedTitle = data.improved_title;
			improvementExplanation = data.explanation;
			toast.push('Prompt improved successfully!');
		} catch (err) {
			console.error(err);
			toast.push('Error improving prompt. Ensure local Ollama is running.');
		} finally {
			isImproving = false;
		}
	}

	async function applyImprovement() {
		if (!improvedPrompt || !prompt) return;
		try {
			const updatedPrompt = {
				...prompt,
				content: improvedPrompt,
				title: improvedTitle || prompt.title
			};

			const res = await fetch(`${API_BASE}/${prompt.id}?userId=${userId}`, {
				method: 'PUT',
				headers: {
					'Content-Type': 'application/json',
					...(token ? { Authorization: `Bearer ${token}` } : {})
				},
				body: JSON.stringify(updatedPrompt)
			});

			if (!res.ok) throw new Error('Failed to update prompt');
			const saved = await res.json();
			prompt = saved;
			improvedPrompt = null;
			improvedTitle = null;
			toast.push('Improvement applied successfully!');
		} catch (err) {
			console.error(err);
			toast.push('Error applying improvement');
		}
	}
</script>

{#if prompt}
	<h2 class="mb-6 text-2xl font-bold">Prompt details</h2>

	<div class="max-w-4xl rounded-lg bg-white p-6 shadow">
		<div class="mb-4">
			<span class="font-semibold">Title:</span>
			<span class="ml-2 text-gray-700">{prompt.title}</span>
		</div>
		<div class="mb-4">
			<span class="font-semibold">Tool:</span>
			<span class="ml-2 text-gray-700">{prompt.aiTool}</span>
		</div>

		<div class="mb-6">
			<span class="mb-2 block font-semibold">Prompt Content:</span>
			<p class="rounded-md border bg-gray-50 p-4 whitespace-pre-wrap text-gray-800">
				{prompt.content}
			</p>
		</div>

		<div class="text-sm text-gray-500">
			<p>No. of views: {prompt.views}</p>
			<p>No. of copies: {prompt.copies}</p>
		</div>

		<div class="mt-6 flex gap-4">
			<a
				href={`/prompts/edit/${prompt.id}`}
				class="rounded bg-blue-700 px-6 py-2 text-white transition hover:bg-blue-800"
			>
				Edit Prompt
			</a>

			<button
				on:click={handleDelete}
				class="cursor-pointer rounded bg-red-600 px-6 py-2 text-white transition hover:bg-red-700"
			>
				Delete
			</button>

			<button
				on:click={improvePrompt}
				disabled={isImproving}
				class="flex cursor-pointer items-center gap-2 rounded bg-purple-600 px-6 py-2 text-white transition hover:bg-purple-700 disabled:opacity-50"
			>
				{#if isImproving}
					<span class="animate-pulse">Improving...</span>
				{:else}
					<span>Improve with AI</span>
				{/if}
			</button>
		</div>

		{#if improvedPrompt}
			<div
				class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4 backdrop-blur-sm transition-all"
			>
				<div class="w-full max-w-2xl rounded-lg bg-white p-6 shadow-2xl">
					<h3 class="mb-4 text-xl font-bold text-gray-800">AI Suggested Improvement</h3>

					<div class="mb-4">
						<label class="mb-1 block font-semibold text-gray-600">Suggested Title</label>
						<div class="rounded border border-gray-200 bg-gray-50 p-3 text-gray-800">
							{improvedTitle}
						</div>
					</div>

					<div class="mb-4">
						<div class="mb-1 flex items-center justify-between">
							<label class="font-semibold text-gray-600">Suggested Content</label>
							<button
								class="flex cursor-pointer items-center gap-1 text-sm text-blue-600 transition hover:text-blue-800"
								on:click={() => {
									navigator.clipboard.writeText(improvedPrompt || '');
									toast.push('Copied to clipboard!');
								}}
							>
								<Copy size="16" /> Copy
							</button>
						</div>
						<div
							class="rounded border border-blue-100 bg-blue-50 p-3 whitespace-pre-wrap text-gray-800"
						>
							{improvedPrompt}
						</div>
					</div>

					{#if improvementExplanation}
						<div
							class="mb-6 rounded border border-yellow-200 bg-yellow-50 p-3 text-sm text-yellow-800"
						>
							<p class="mb-1 font-semibold">Why this is better:</p>
							{improvementExplanation}
						</div>
					{/if}

					<div class="flex justify-end gap-3">
						<button
							class="cursor-pointer rounded border px-4 py-2 text-gray-600 transition hover:bg-gray-100"
							on:click={() => {
								improvedPrompt = null;
								improvedTitle = null;
								improvementExplanation = null;
							}}
						>
							Discard
						</button>
						<button
							class="cursor-pointer rounded bg-purple-600 px-4 py-2 font-semibold text-white transition hover:bg-purple-700"
							on:click={applyImprovement}
						>
							Apply Improvement
						</button>
					</div>
				</div>
			</div>
		{/if}
	</div>
{:else}
	<p>Loading prompt...</p>
{/if}
