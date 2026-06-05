<script>
    import CrudPage from '$lib/components/CrudPage.svelte';
    import { modulesApi } from '$lib/api/index.js';

    const columns = [
        { key: 'id',  label: '#' },
        { key: 'nom', label: 'Module', sortable: true },
        { key: '_filiere',    label: 'Filière',    sortable: true,
          render: m => m.filiere ? `<span class="bg-blue-100 text-blue-800 text-xs font-semibold px-2.5 py-1 rounded-full">${m.filiere.nom}</span>` : '—' },
        { key: '_professeur', label: 'Professeur', sortable: true,
          render: m => m.professeur ? `${m.professeur.nom} ${m.professeur.prenom}` : '—' },
    ];
</script>

<CrudPage
    title="Gestion des Modules"
    icon="📚"
    {columns}
    loadFn={modulesApi.findAll}
    deleteFn={(id) => modulesApi.delete(id)}
    newHref="/admin/modules/new"
    editHref={(m) => `/admin/modules/${m.id}`}
/>
