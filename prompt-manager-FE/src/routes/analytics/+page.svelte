<script>
  import { onMount, onDestroy } from "svelte";

  // sample data (replace with API call)
  let promptsByTool = [
    { tool: "ChatGPT", prompts: 50 },
    { tool: "Gemini", prompts: 30 },
    { tool: "Claude", prompts: 20 },
    { tool: "Perplexity", prompts: 10 }
  ];

  let mostViewed = [
    { tool: "ChatGPT", views: 125 },
    { tool: "Claude", views: 89 },
    { tool: "Gemini", views: 60 }
  ];
  let mostFavorited = [
    { title: "Brainstorm Ideas", count: 42 },
    { title: "Bug Fix Helper", count: 30 }
  ];
  let mostCopied = [
    { title: "Marketing Email", count: 53 },
    { title: "Poem Generator", count: 25 }
  ];

  /**
	 * @type {import("chart.js").ChartItem}
	 */
  let chartCanvas;
  /**
	 * @type {import("chart.js").Chart<"bar", number[], string> | null}
	 */
  let chartInstance = null;

  onMount(async () => {
    // Dynamic import to keep SSR happy
    const module = await import("chart.js/auto");
    const Chart = module?.default ?? module.Chart ?? module;

    // create chart
    chartInstance = new Chart(chartCanvas, {
      type: "bar",
      data: {
        labels: promptsByTool.map((p) => p.tool),
        datasets: [
          {
            label: "Prompts",
            data: promptsByTool.map((p) => p.prompts),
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
          x: {
            grid: { display: false },
            ticks: { color: "#374151" } // gray-700
          },
          y: {
            beginAtZero: true,
            ticks: { precision: 0, color: "#374151" }
          }
        }
      }
    });
  });

  // Clean up
  onDestroy(() => {
    if (chartInstance) {
      chartInstance.destroy();
      chartInstance = null;
    }
  });

  // reactive update: if promptsByTool changes, update chart
  $: if (chartInstance) {
    chartInstance.data.labels = promptsByTool.map((p) => p.tool);
    chartInstance.data.datasets[0].data = promptsByTool.map((p) => p.prompts);
    chartInstance.update();
  }
</script>

<div>
  <h2 class="text-2xl font-bold mb-6">Analytics</h2>

  <!-- other stats -->
  <div class="grid grid-cols-1 sm:grid-cols-3 gap-6 mb-6">
    <div class="bg-white rounded-xl shadow-sm p-4 border border-gray-100">
      <h2 class="text-lg font-medium text-gray-600 mb-2">Most Viewed Prompts</h2>
      <ul class="space-y-2">
        {#each mostViewed as item}
          <li class="flex justify-between text-sm text-gray-700">
            <span>{item.tool}</span>
            <span class="font-semibold">{item.views}</span>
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

  <!-- Bar Chart card -->
  <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
    <h2 class="text-lg font-medium text-gray-700 mb-4">Prompts by AI Tool</h2>
    <div class="w-full h-64">
      <!-- Chart.js canvas -->
      <canvas bind:this={chartCanvas} class="w-full h-full"></canvas>
    </div>
  </div>

</div>
