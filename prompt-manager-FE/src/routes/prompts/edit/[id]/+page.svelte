<script>
  import { page } from "$app/stores";
  import { onMount } from "svelte";
  import { toast } from '@zerodevx/svelte-toast';
	import { getAuth } from "$lib/api/auth";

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

  // Load prompt from API
  onMount(async () => {
    promptId = $page.params.id;

    // Get auth info
    const auth = getAuth();
    userId = auth.userId;

    try {
      const res = await fetch(`${API_BASE}/${promptId}?userId=${userId}`, {
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${token}` // if you use auth
        }
      });

      if (!res.ok) throw new Error("Failed to fetch prompt");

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
      toast.push("Error loading prompt");
    }
  });

  // Save changes
  async function saveChanges() {
    try {
      const updatedPrompt = { 
        ...prompt, 
        title, 
        content,
      };

      const res = await fetch(`${API_BASE}/${promptId}?userId=${userId}`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${token}` // if required
        },
        body: JSON.stringify(updatedPrompt)
      });

      if (!res.ok) throw new Error("Failed to update prompt");

      const saved = await res.json();
      toast.push("Prompt updated successfully!");
      prompt = saved; // update local copy
    } catch (err) {
      console.error(err);
      toast.push("Error updating prompt");
    }
  }
</script>

{#if prompt}
<h2 class="text-2xl font-bold mb-6">Edit Prompt - {title}</h2>

<div class="bg-white shadow rounded-lg p-6 max-w-4xl">
  <label class="block font-semibold mb-2">Title</label>
  <input
    type="text"
    bind:value={title}
    class="border rounded-md w-full p-2 mb-4"
  />

  <label class="block font-semibold mb-2">Content</label>
  <textarea
    rows="6"
    bind:value={content}
    class="border rounded-md w-full p-2 mb-4"
  ></textarea>

  <button
    on:click={saveChanges}
    class="bg-blue-700 text-white px-6 py-2 rounded hover:bg-blue-800"
  >
    Save Changes
  </button>
</div>
{:else}
<p>Loading prompt...</p>
{/if}
