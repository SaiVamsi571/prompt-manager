<script>
  import { onMount, onDestroy } from 'svelte';
  import { getAuth } from '$lib/api/auth';

  /**
	 * @type {string | null}
	 */
  let token = null;
  /**
	 * @type {{ id: any; } | null}
	 */
  let user = null;

  /**
	 * @type {string | null}
	 */
  let userId = null;

  let stats = {
    totalPrompts: 0,
    favorites: 0,
    copied: 0,
    views: 0
  };

  /**
	 * @type {any[] | null | undefined}
	 */
  let recentActivityRaw = [];
  
  /**
	 * @type {any[] | null | undefined}
	 */
  $: recentActivity = [];

  /**
	 * @type {string | number | NodeJS.Timeout | undefined}
	 */
  let intervalId;

  // Helper to format large numbers
  /**
	 * @param {number} num
	 */
  function formatNumber(num) {
    if (num >= 1_000_000) return (num / 1_000_000).toFixed(1) + 'M';
    if (num >= 1_000) return (num / 1_000).toFixed(1) + 'K';
    return num;
  }

  async function fetchStats() {
    try {
      const res = await fetch('http://localhost:8082/api/prompts/stats', {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!res.ok) throw new Error('Failed to fetch stats');

      const data = await res.json();
      stats.totalPrompts = data.totalPrompts;
      stats.favorites = data.totalFavorites;
      stats.copied = data.totalCopies;
      stats.views = data.totalViews;
    } catch (err) {
      console.error(err);
    }
  }

  async function fetchRecentActivity() {
    try {
      const res = await fetch(`http://localhost:8083/api/analytics/user/${userId}/latest`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!res.ok) throw new Error('Failed to fetch recent activity');

      recentActivityRaw = await res.json();
     recentActivity = recentActivityRaw?.map((activity) => {
    let text = '';
    switch (activity.eventType) {
      case 'CREATE_PROMPT':
        text = `You created '${activity.title}'`;
        break;
      case 'VIEW_PROMPT':
        text = `You viewed '${activity.title}'`;
        break;
      case 'UPDATE_PROMPT':
        text = `You updated ${activity.title}`;
        break;
      case 'MARK_FAVORITE':
        text = `You favorited ${activity.title}`;
        break;
      case 'UNMARK_FAVORITE':
        text = `You unfavorited ${activity.title}`;
        break;
      case 'COPY_PROMPT':
        text = `You copied ${activity.title}`;
        break;
      default:
        text = `You did something with '${activity.title}'`;
    }

    return {
      text
    };
  });
    } catch (err) {
      console.error(err);
    }
  }

  onMount(() => {
    const a = getAuth();
    token = a.token;
    user = a.user;
    userId = a.userId;

    if (user && token) {
      // Initial fetch
      fetchStats();
      fetchRecentActivity();

      // Poll every 10 seconds
      intervalId = setInterval(() => {
        fetchStats();
        fetchRecentActivity();
      }, 10000);
    }
  });

  onDestroy(() => {
    clearInterval(intervalId);
  });
</script>

<h2 class="text-2xl font-bold mb-6">Dashboard Overview</h2>

<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Total Prompts</p>
    <p class="text-2xl font-bold text-blue-700">{formatNumber(stats.totalPrompts)}</p>
  </div>
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Favorites</p>
    <p class="text-2xl font-bold text-blue-700">{formatNumber(stats.favorites)}</p>
  </div>
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Copied</p>
    <p class="text-2xl font-bold text-blue-700">{formatNumber(stats.copied)}</p>
  </div>
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Views</p>
    <p class="text-2xl font-bold text-blue-700">{formatNumber(stats.views)}</p>
  </div>
</div>

<h3 class="text-xl font-bold mb-2">Recent Activity</h3>
<ul class="list-disc ml-6 text-gray-600">
  {#each recentActivity as activity}
    <li>{activity.text}</li>
  {/each}
</ul>
