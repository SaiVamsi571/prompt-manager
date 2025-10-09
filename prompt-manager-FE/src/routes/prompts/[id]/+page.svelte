<script>
  import { page } from "$app/stores";
  import { onMount } from "svelte";

  let promptId;
  /**
	 * @type {{ title: any; tool: any; tags: any; text: any; createdAt: any; updatedAt: any; id: any; } | null}
	 */
  let prompt = null;

  // Simulated fetch — replace with your actual API endpoint
  onMount(async () => {
    promptId = $page.params.id;

    // Example mock data
    prompt = {
      id: promptId,
      title: "Improve cold email subject",
      text: "You are an expert copywriter. Generate 10 variations of a compelling cold email subject line for outreach to startup founders.",
      tool: "ChatGPT",
      tags: ["email", "marketing", "copywriting"],
      createdAt: "2025-10-05",
      updatedAt: "2025-10-05",
    };
  });
</script>

{#if prompt}
  <h2 class="text-2xl font-bold mb-6">{prompt.title}</h2>

  <div class="bg-white shadow rounded-lg p-6 max-w-4xl">
    <div class="mb-4">
      <span class="font-semibold">Tool:</span>
      <span class="ml-2 text-gray-700">{prompt.tool}</span>
    </div>

    <div class="mb-4">
      <span class="font-semibold">Tags:</span>
      {#if prompt.tags?.length}
        <div class="flex flex-wrap gap-2 mt-1">
          {#each prompt.tags as tag}
            <span
              class="bg-blue-100 text-blue-700 px-2 py-1 rounded text-sm"
            >
              {tag}
            </span>
          {/each}
        </div>
      {:else}
        <span class="ml-2 text-gray-500">No tags</span>
      {/if}
    </div>

    <div class="mb-6">
      <span class="font-semibold block mb-2">Prompt Text:</span>
      <p class="border rounded-md bg-gray-50 p-4 whitespace-pre-wrap text-gray-800">
        {prompt.text}
      </p>
    </div>

    <div class="text-sm text-gray-500">
      <p>Created: {prompt.createdAt}</p>
      <p>Last Updated: {prompt.updatedAt}</p>
    </div>

    <div class="mt-6 flex gap-4">
      <a
        href={`/prompts/edit/${prompt.id}`}
        class="bg-blue-700 text-white px-6 py-2 rounded hover:bg-blue-800"
      >
        Edit Prompt
      </a>

      <button
        on:click={() => alert("Prompt deleted (mock)")}
        class="bg-red-600 text-white px-6 py-2 rounded hover:bg-red-700"
      >
        Delete
      </button>
    </div>
  </div>
{:else}
  <p>Loading prompt...</p>
{/if}
