<script>
    import CrudPage from '$lib/components/CrudPage.svelte';
    import { coursApi } from '$lib/api/index.js';

    const columns = [
        { key: 'id',           label: '#' },
        { key: 'titre',        label: 'Titre', sortable: true },
        { key: 'description',  label: 'Description', sortable: false,
          render: c => c.description
              ? `<span class="text-slate-600 text-xs line-clamp-1 max-w-xs">${c.description}</span>`
              : `<span class="text-slate-300 text-xs italic">—</span>` },
        { key: '_module',  label: 'Module', sortable: true,
          render: c => c.module
              ? `<span class="bg-blue-100 text-blue-800 text-xs font-semibold px-2.5 py-1 rounded-full">📚 ${c.module.nom}</span>`
              : '—' },
        { key: '_prof',    label: 'Professeur', sortable: false,
          render: c => c.professeur
              ? `<span class="text-slate-600 text-sm">${c.professeur.nom} ${c.professeur.prenom}</span>`
              : '<span class="text-slate-300 text-xs italic">Non assigné</span>' },
    ];
</script>

<CrudPage
    title="Gestion des Cours"
    icon="📖"
    {columns}
    loadFn={coursApi.findAll}
    deleteFn={(id) => coursApi.delete(id)}
    newHref="/admin/cours/new"
    editHref={(c) => `/admin/cours/${c.id}`}
/>
