<script>
  import { goto } from "$app/navigation";
  let email = "";
  let password = "";
  let error = "";

  async function login() {
    const res = await fetch("/login", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password }),
    });

    const data = await res.json();
    if (!res.ok) {
      error = data.error || "Login failed";
      return;
    }

    await goto("/dashboard", { invalidateAll: true });
  }
</script>

<h2 class="text-2xl font-bold mb-6">Login</h2>

<div class="bg-white shadow rounded-lg p-6 max-w-md">
  {#if error}
    <p class="text-red-500 mb-4">{error}</p>
  {/if}

  <input placeholder="Email" bind:value={email} class="border rounded-md p-2 w-full mb-4" />
  <input type="password" placeholder="Password" bind:value={password} class="border rounded-md p-2 w-full mb-6" />

  <button class="bg-blue-700 text-white px-6 py-2 rounded w-full" on:click={login}>
    Login
  </button>

  <p class="text-sm text-gray-600 mt-4">
    Don't have an account? <a href="/register" class="text-blue-600 hover:underline">Register</a>
  </p>
</div>
