<script>
  import { goto } from "$app/navigation";
	import { register } from "$lib/api/auth";
  let email = "";
  let password = "";
  let error = "";
  let success = "";

  async function registerUser() {
    error = '';
    try {
      const data = await register(email, password);
      success = "Registration successful! Redirecting...";
      setTimeout(() => goto("/login"), 1000);
    } catch (err) {
      error = 'Login failed';
    }
  }
</script>

<h2 class="text-2xl font-bold mb-6">Register</h2>

<div class="bg-white shadow rounded-lg p-6 max-w-md">
  {#if error}
    <p class="text-red-500 mb-4">{error}</p>
  {/if}

  {#if success}
    <p class="text-green-500 mb-4">{success}</p>
  {/if}

  <input placeholder="Email" bind:value={email} class="border rounded-md p-2 w-full mb-4" />
  <input type="password" placeholder="Password" bind:value={password} class="border rounded-md p-2 w-full mb-6" />

  <button class="bg-green-700 text-white px-6 py-2 rounded w-full" on:click={registerUser}>
    Register
  </button>

  <p class="text-sm text-gray-600 mt-4">
    Already have an account? <a href="/login" class="text-blue-600 hover:underline">Login</a>
  </p>
</div>
