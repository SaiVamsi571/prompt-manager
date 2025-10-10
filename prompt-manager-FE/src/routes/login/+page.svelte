<script lang="ts">
  import { goto } from '$app/navigation';
  import { loginUser } from '$lib/api/auth';

  let email = '';
  let password = '';
  let error = '';

  async function login() {
    error = '';
    try {
      const data = await loginUser(email, password);
      setTimeout(() => goto("/dashboard"), 1000);
    } catch (err) {
      error = 'Login failed';
    }
  }
</script>

<h2 class="text-2xl font-bold mb-6">Login</h2>

<div class="bg-white shadow rounded-lg p-6 max-w-md">
  {#if error}
    <p class="text-red-500 mb-4">{error}</p>
  {/if}

  <input
    placeholder="Email"
    bind:value={email}
    class="border rounded-md p-2 w-full mb-4"
  />
  <input
    type="password"
    placeholder="Password"
    bind:value={password}
    class="border rounded-md p-2 w-full mb-6"
  />

  <button class="bg-blue-700 text-white px-6 py-2 rounded w-full" on:click={login}>
    Login
  </button>

  <p class="text-sm text-gray-600 mt-4">
    Don't have an account? <a href="/register" class="text-blue-600 hover:underline">Register</a>
  </p>
</div>
