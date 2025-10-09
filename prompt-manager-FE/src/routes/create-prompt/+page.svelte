<script>
  import { goto } from "$app/navigation";

  let title = "";
  let text = "";
  let tool = "";
  let tags = "";

  function handleSubmit() {
    // Mock submit for now — replace with actual API call later
    console.log({ title, text, tool, tags });
    alert("Prompt created successfully!");
    goto("/prompts");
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

  <label class="block font-semibold mb-2">Tags (comma-separated)</label>
  <input
    type="text"
    bind:value={tags}
    placeholder="e.g. email, marketing, copywriting"
    class="border rounded-md w-full p-2 mb-6"
  />

  <button
    on:click={handleSubmit}
    class="bg-blue-700 text-white px-6 py-2 rounded hover:bg-blue-800"
  >
    Create Prompt
  </button>
</div>
