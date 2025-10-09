<script>
  import { sidebarOpen } from "$lib/stores/ui";
  import { onDestroy } from "svelte";
  import { page } from "$app/stores";

  const navItems = [
    { name: "Dashboard", href: "/dashboard" },
    { name: "My Prompts", href: "/prompts" },
    { name: "Create Prompt", href: "/create-prompt" },
    { name: "Analytics", href: "/analytics" }
  ];

  /**
	 * @type {boolean}
	 */
  let open;
  const unsubscribe = sidebarOpen.subscribe(v => (open = v));
  onDestroy(unsubscribe);

  // ✅ Correct logic: match full path segments
  const isActive = (/** @type {string} */ href, /** @type {string} */ current) => {
    // exact match
    if (href === current) return true;

    // split paths by '/'
    const hrefParts = href.split('/').filter(Boolean);
    const currentParts = current.split('/').filter(Boolean);

    // if all parts match but not more (so /prompts only matches /prompts or /prompts/edit)
    return (
      hrefParts.every((part, i) => part === currentParts[i]) &&
      currentParts.length > hrefParts.length &&
      !href.endsWith('/create') // exclude the create page
    );
  };
</script>

<!-- Desktop Sidebar -->
<aside class="hidden sm:flex sm:flex-col w-60 h-screen bg-white border-r border-gray-200">
  <nav class="flex-1 px-4 py-6 space-y-2">
    {#each navItems as item}
      <a
        href={item.href}
        class="block rounded-lg px-3 py-2 text-sm font-medium 
          {isActive(item.href, $page.url.pathname)
            ? 'bg-indigo-100 text-indigo-700 font-semibold border-l-4 border-indigo-600'
            : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'}"
      >
        {item.name}
      </a>
    {/each}
  </nav>
</aside>

<!-- Mobile Drawer -->
{#if open}
  <div class="fixed inset-0 z-40 flex sm:hidden">
    <div class="fixed inset-0 bg-black bg-opacity-25" on:click={() => sidebarOpen.set(false)}></div>

    <div class="relative flex w-64 flex-col bg-white shadow-xl">
      <div class="flex items-center justify-between px-4 py-3 border-b border-gray-200">
        <h2 class="text-lg font-semibold text-gray-700">Menu</h2>
        <button on:click={() => sidebarOpen.set(false)} class="text-gray-600 hover:text-black">✕</button>
      </div>
      <nav class="flex-1 px-4 py-6 space-y-2">
        {#each navItems as item}
          <a
            href={item.href}
            class="block rounded-lg px-3 py-2 text-sm font-medium 
              {isActive(item.href, $page.url.pathname)
                ? 'bg-indigo-100 text-indigo-700 font-semibold border-l-4 border-indigo-600'
                : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'}"
            on:click={() => sidebarOpen.set(false)}
          >
            {item.name}
          </a>
        {/each}
      </nav>
    </div>
  </div>
{/if}
