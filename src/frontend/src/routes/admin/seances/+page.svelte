<script>
    import CrudPage from '$lib/components/CrudPage.svelte';
    import { seancesApi } from '$lib/api/index.js';

    const typeColors = { CM: 'bg-blue-100 text-blue-800', TD: 'bg-emerald-100 text-emerald-800', TP: 'bg-orange-100 text-orange-800' };

    const columns = [
        { key: 'id',           label: '#' },
        { key: 'dateSeance',   label: 'Date',       sortable: true },
        { key: '_professeur',  label: 'Professeur', sortable: true,
          render: s => s.professeur ? `${s.professeur.nom} ${s.professeur.prenom}` : '—' },
        { key: '_module',      label: 'Module',     sortable: true,
          render: s => s.cours?.module?.nom
              ? `<span class="bg-blue-100 text-blue-800 text-xs font-semibold px-2.5 py-1 rounded-full">${s.cours.module.nom}</span>` : '—' },
        { key: '_type', label: 'Type', sortable: false,
          render: s => {
              if (!s.type) return '—';
              const cls = typeColors[s.type.nom] ?? 'bg-slate-100 text-slate-700';
              return `<span class="${cls} text-xs font-bold px-2.5 py-1 rounded-full">${s.type.nom}</span>`;
          }},
    ];
</script>

<CrudPage
    title="Gestion des Séances"
    icon="📅"
    {columns}
    loadFn={seancesApi.findAll}
    deleteFn={(id) => seancesApi.delete(id)}
    newHref="/admin/seances/new"
    editHref={(s) => `/admin/seances/${s.id}`}
/>
