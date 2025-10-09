<script>
  let title = "Improve cold email subject";
  let text = "You are an expert copywriter. Generate 10 variations...";
</script>

<h2 class="text-2xl font-bold mb-6">Edit Prompt - {title}</h2>

<div class="bg-white shadow rounded-lg p-6 max-w-4xl">
  <label class="block font-semibold mb-2">Title</label>
  <input
    type="text"
    bind:value={title}
    class="border rounded-md w-full p-2 mb-4"
  />

  <label class="block font-semibold mb-2">Prompt Text</label>
  <textarea
    rows="6"
    bind:value={text}
    class="border rounded-md w-full p-2 mb-6"
  ></textarea>

  <button class="bg-blue-700 text-white px-6 py-2 rounded hover:bg-blue-800">
    Save Changes
  </button>
</div>
