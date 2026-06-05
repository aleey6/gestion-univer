<script>
    import CrudPage from '$lib/components/CrudPage.svelte';
    import { typesApi } from '$lib/api/index.js';

    const typeColors = {
        CM: 'bg-blue-100 text-blue-800',
        TD: 'bg-emerald-100 text-emerald-800',
        TP: 'bg-orange-100 text-orange-800',
    };
    const typeIcons = { CM: '📚', TD: '✏️', TP: '🔬' };

    const columns = [
        { key: 'id',  label: '#' },
        { key: 'nom', label: 'Type de séance', sortable: true,
          render: t => {
              const cls  = typeColors[t.nom] ?? 'bg-slate-100 text-slate-700';
              const icon = typeIcons[t.nom]  ?? '🏷️';
              return `<span class="${cls} text-sm font-bold px-4 py-1.5 rounded-full">${icon} ${t.nom}</span>`;
          }},
        { key: '_desc', label: 'Description', sortable: false,
          render: t => {
              const descs = {
                  CM: 'Cours Magistral — enseignement théorique',
                  TD: 'Travaux Dirigés — exercices encadrés',
                  TP: 'Travaux Pratiques — manipulation en laboratoire',
              };
              return `<span class="text-slate-500 text-xs">${descs[t.nom] ?? '—'}</span>`;
          }},
    ];
</script>

<CrudPage
    title="Types de Séance"
    icon="🏷️"
    {columns}
    loadFn={typesApi.findAll}
    deleteFn={(id) => typesApi.delete(id)}
    newHref="/admin/types/new"
    editHref={(t) => `/admin/types/${t.id}`}
/>
