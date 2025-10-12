<script>
  import { goto } from "$app/navigation";
	import { getAuth } from "$lib/api/auth";
  import { toast } from '@zerodevx/svelte-toast';
	import { onMount } from "svelte";

  const API_BASE = "http://localhost:8082/api/prompts";

  let title = "";
  let text = "";
  let tool = "";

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
      toast.push("Please fill in all fields.");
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
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });

      if (!res.ok) {
        const err = await res.json();
        throw new Error(err.message || "Failed to create prompt");
      }

      toast.push("Prompt created successfully!");
      goto("/prompts");
    } catch (err) {
      console.error(err);
      toast.push("Error creating prompt. Check console for details.");
    }
  }
</script>

<h2 class="text-2xl font-bold mb-6">Create New Prompt</h2>

<div class="bg-white shadow rounded-lg p-6 max-w-4xl">
  <label class="block font-semibold mb-2">Title</label>
  <input
    type="text"
    bind:value={title}
    placeholder="Enter prompt title"
    class="border rounded-md w-full p-2 mb-4"
  />

  <label class="block font-semibold mb-2">Prompt Text</label>
  <textarea
    rows="6"
    bind:value={text}
    placeholder="Enter your prompt content here..."
    class="border rounded-md w-full p-2 mb-4"
  ></textarea>

  <label class="block font-semibold mb-2">Tool</label>
  <select
    bind:value={tool}
    class="border rounded-md w-full p-2 mb-4 bg-white"
  >
    <option value="">Select a tool</option>
    <option value="ChatGPT">ChatGPT</option>
    <option value="Gemini">Gemini</option>
    <option value="Claude">Claude</option>
    <option value="Copilot">Copilot</option>
  </select>

  <button
    on:click={handleSubmit}
    class="bg-blue-700 text-white px-6 py-2 rounded hover:bg-blue-800"
  >
    Create Prompt
  </button>
</div>
