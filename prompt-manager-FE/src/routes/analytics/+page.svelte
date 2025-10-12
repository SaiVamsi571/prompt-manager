<script>
  import { onMount, onDestroy } from "svelte";

  const API_BASE = "http://localhost:8082/api/prompts/stats";

  /**
	 * @type {any[]}
	 */
  let promptsByTool = [];
  /**
	 * @type {any[] | null | undefined}
	 */
  let mostViewed = [];
  /**
	 * @type {any[] | null | undefined}
	 */
  let mostFavorited = [];
  /**
	 * @type {any[] | null | undefined}
	 */
  let mostCopied = [];

  /** @type {import("chart.js").ChartItem} */
  let chartCanvas;
  /** @type {import("chart.js").Chart<"bar", number[], string> | null} */
  let chartInstance = null;

  onMount(async () => {
    // fetch Prompts by tool
    const resTools = await fetch(`${API_BASE}/tool-count`);
    promptsByTool = await resTools.json();

    // fetch top viewed prompts
    const resViewed = await fetch(`${API_BASE}/top-views`);
    mostViewed = await resViewed.json();

    // fetch top favorited prompts
    const resFav = await fetch(`${API_BASE}/top-favorites`);
    mostFavorited = await resFav.json();

    // fetch top copied prompts
    const resCopied = await fetch(`${API_BASE}/top-copies`);
    mostCopied = await resCopied.json();

    // create chart
    const module = await import("chart.js/auto");
    const Chart = module?.default ?? module.Chart ?? module;

    chartInstance = new Chart(chartCanvas, {
      type: "bar",
      data: {
        labels: promptsByTool.map((/** @type {{ tool: any; }} */ p) => p.tool),
        datasets: [
          {
            label: "Prompts",
            data: promptsByTool.map((/** @type {{ count: any; }} */ p) => p.count),
            backgroundColor: "rgba(99,102,241,0.85)", // Tailwind indigo-500-ish
            borderRadius: 8,
            barThickness: "flex"
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { display: false },
          tooltip: { mode: "index", intersect: false }
        },
        scales: {
          x: { grid: { display: false }, ticks: { color: "#374151" } },
          y: { beginAtZero: true, ticks: { precision: 0, color: "#374151" } }
        }
      }
    });
  });

  onDestroy(() => {
    if (chartInstance) {
      chartInstance.destroy();
      chartInstance = null;
    }
  });

  // reactive update if promptsByTool changes
  $: if (chartInstance) {
    chartInstance.data.labels = promptsByTool.map(p => p.tool);
    chartInstance.data.datasets[0].data = promptsByTool.map(p => p.count);
    chartInstance.update();
  }
</script>

<div>
  <h2 class="text-2xl font-bold mb-6">Analytics</h2>

  <div class="grid grid-cols-1 sm:grid-cols-3 gap-6 mb-6">
    <div class="bg-white rounded-xl shadow-sm p-4 border border-gray-100">
      <h2 class="text-lg font-medium text-gray-600 mb-2">Most Viewed Prompts</h2>
      <ul class="space-y-2">
        {#each mostViewed as item}
          <li class="flex justify-between text-sm text-gray-700">
            <span>{item.title ?? item.tool}</span>
            <span class="font-semibold">{item.count}</span>
          </li>
        {/each}
      </ul>
    </div>

    <div class="bg-white rounded-xl shadow-sm p-4 border border-gray-100">
      <h2 class="text-lg font-medium text-gray-600 mb-2">Most Favorited</h2>
      <ul class="space-y-2">
        {#each mostFavorited as item}
          <li class="flex justify-between text-sm text-gray-700">
            <span>{item.title}</span>
            <span class="font-semibold">{item.count}</span>
          </li>
        {/each}
      </ul>
    </div>

    <div class="bg-white rounded-xl shadow-sm p-4 border border-gray-100">
      <h2 class="text-lg font-medium text-gray-600 mb-2">Most Copied</h2>
      <ul class="space-y-2">
        {#each mostCopied as item}
          <li class="flex justify-between text-sm text-gray-700">
            <span>{item.title}</span>
            <span class="font-semibold">{item.count}</span>
          </li>
        {/each}
      </ul>
    </div>
  </div>

  <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
    <h2 class="text-lg font-medium text-gray-700 mb-4">Prompts by AI Tool</h2>
    <div class="w-full h-64">
      <canvas bind:this={chartCanvas} class="w-full h-full"></canvas>
    </div>
  </div>
</div>
