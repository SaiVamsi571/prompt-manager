<script>
  import { sidebarOpen } from "$lib/stores/ui";
  export let user = { name: "John Doe", email: "john@example.com" };

  function toggleSidebar() {
    sidebarOpen.update(v => !v);
  }
</script>

<header class="bg-white border-b border-gray-200 shadow-sm">
  <div class="mx-2 px-4 sm:px-6 lg:px-8">
    <div class="flex justify-between h-16">
      <!-- Left: Brand -->
      <div class="flex">
        <a href="/" class="flex items-center text-indigo-600 font-bold text-xl">
          Prompt Manager
        </a>
      </div>

      <!-- Right: User Info + Mobile Menu -->
      <div class="flex items-center">
        <span class="hidden sm:block text-gray-700 mr-4">
          {user.email}
        </span>
        <!-- Mobile menu button -->
        <button
          class="sm:hidden p-2 rounded-md text-gray-600 hover:bg-gray-100"
          on:click={toggleSidebar}
        >
          <svg class="h-6 w-6" xmlns="http://www.w3.org/2000/svg" fill="none"
            viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
              d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>
      </div>
    </div>
  </div>
</header>
