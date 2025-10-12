<script>
  import { page } from "$app/stores";
  import { getAuth } from "$lib/api/auth";
  import { onMount } from "svelte";
  import { toast } from "@zerodevx/svelte-toast";
	import { goto } from "$app/navigation";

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
          "Content-Type": "application/json",
          ...(token ? { Authorization: `Bearer ${token}` } : {})
        }
      });

      if (!res.ok) {
        throw new Error("Failed to fetch prompt");
      }

      prompt = await res.json();
    } catch (err) {
      console.error(err);
      toast.push("Failed to load prompt.");
    }
  });

  async function handleDelete() {
		if (confirm(`Delete "${prompt?.title}"?`)) {
			const res = await fetch(`${API_BASE}/${prompt?.id}`, { method: 'DELETE' });
			if (res.ok) {
				toast.push('Prompt deleted');
        goto('/prompts')
			} else {
				toast.push('Error deleting prompt');
			}
		}
	}

</script>

{#if prompt}
  <h2 class="text-2xl font-bold mb-6">Prompt details</h2>

  <div class="bg-white shadow rounded-lg p-6 max-w-4xl">
    <div class="mb-4">
      <span class="font-semibold">Title:</span>
      <span class="ml-2 text-gray-700">{prompt.title}</span>
    </div>
    <div class="mb-4">
      <span class="font-semibold">Tool:</span>
      <span class="ml-2 text-gray-700">{prompt.aiTool}</span>
    </div>

    <div class="mb-6">
      <span class="font-semibold block mb-2">Prompt Content:</span>
      <p class="border rounded-md bg-gray-50 p-4 whitespace-pre-wrap text-gray-800">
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
        class="bg-blue-700 text-white px-6 py-2 rounded hover:bg-blue-800"
      >
        Edit Prompt
      </a>

      <button on:click={handleDelete}
         class="bg-red-600 text-white px-6 py-2 rounded hover:bg-red-700" > Delete </button>
    </div>
  </div>
{:else}
  <p>Loading prompt...</p>
{/if}
