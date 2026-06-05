<script>
    import CrudPage from '$lib/components/CrudPage.svelte';
    import { anneesApi } from '$lib/api/index.js';

    const columns = [
        { key: 'id',    label: '#' },
        { key: 'annee', label: 'Année Universitaire', sortable: true,
          render: a => `<span class="bg-indigo-100 text-indigo-800 text-xs font-bold px-3 py-1 rounded-full">🗓️ ${a.annee}</span>` },
    ];
</script>

<CrudPage
    title="Années Universitaires"
    icon="🗓️"
    {columns}
    loadFn={anneesApi.findAll}
    deleteFn={(id) => anneesApi.delete(id)}
    newHref="/admin/annees/new"
    editHref={(a) => `/admin/annees/${a.id}`}
/>
