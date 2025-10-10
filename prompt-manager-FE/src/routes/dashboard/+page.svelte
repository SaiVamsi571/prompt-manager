<script>
  import { onMount } from 'svelte';
  import { getAuth } from '$lib/api/auth';

  let token = null;
  let user = null;

  onMount(() => {
    const a = getAuth();
    token = a.token;
    user = a.user;
  });
  let stats = {
    totalPrompts: 34,
    favorites: 12,
    copied: 87,
    views: '5.4K'
  };

  let recentActivity = [
    { text: "You created 'Improve cold email subject'", time: "2h ago" },
    { text: "You favorited 'Landing Page CTA ideas'", time: "yesterday" },
    { text: "You copied 'Social Media Hooks'", time: "3d ago" },
  ];
</script>

<h2 class="text-2xl font-bold mb-6">Dashboard Overview</h2>

<div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Total Prompts</p>
    <p class="text-2xl font-bold text-blue-700">{stats.totalPrompts}</p>
  </div>
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Favorites</p>
    <p class="text-2xl font-bold text-blue-700">{stats.favorites}</p>
  </div>
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Copied</p>
    <p class="text-2xl font-bold text-blue-700">{stats.copied}</p>
  </div>
  <div class="bg-white shadow p-4 rounded-lg">
    <p class="font-semibold text-gray-500">Views</p>
    <p class="text-2xl font-bold text-blue-700">{stats.views}</p>
  </div>
</div>

<h3 class="text-xl font-bold mb-2">Recent Activity</h3>
<ul class="list-disc ml-6 text-gray-600">
  {#each recentActivity as activity}
    <li>{activity.text} <span class="text-gray-400">({activity.time})</span></li>
  {/each}
</ul>
