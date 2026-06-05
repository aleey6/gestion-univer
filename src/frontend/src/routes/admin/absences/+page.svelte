<script>
    import { onMount }     from 'svelte';
    import { absencesApi } from '$lib/api/index.js';
    import DataTable       from '$lib/components/DataTable.svelte';

    let absences = [];
    let loading  = true;
    let error    = '';

    const columns = [
        { key: 'date',      label: 'Date',       sortable: true,
          render: a => `<span class="font-semibold text-slate-700">${a.date ?? '—'}</span>` },
        { key: '_etudiant', label: 'Etudiant',   sortable: true,
          render: a => a.etudiant
              ? `<div>
                    <div class="font-medium text-slate-800 text-sm">${a.etudiant.nom} ${a.etudiant.prenom}</div>
                    <div class="text-xs text-slate-400 font-mono">${a.etudiant.cne}</div>
                 </div>` : '—' },
        { key: '_module',   label: 'Module',     sortable: false,
          render: a => a.seance?.cours?.module?.nom
              ? `<span class="bg-blue-100 text-blue-800 text-xs font-semibold px-2.5 py-1 rounded-full">
                     ${a.seance.cours.module.nom}
                 </span>` : '—' },
        { key: '_prof',     label: 'Professeur', sortable: false,
          render: a => a.seance?.professeur
              ? `${a.seance.professeur.nom} ${a.seance.professeur.prenom}` : '—' },
        { key: '_filiere',  label: 'Filiere',    sortable: false,
          render: a => a.seance?.cours?.module?.filiere?.nom
              ? `<span class="text-slate-500 text-xs">${a.seance.cours.module.filiere.nom}</span>` : '—' },
    ];

    onMount(load);

    async function load() {
        loading = true;
        try { absences = await absencesApi.findAll(); }
        catch(e) { error = e.message; }
        finally { loading = false; }
    }
</script>

<svelte:head><title>Absences — Admin</title></svelte:head>

<div class="max-w-7xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">📋</span> Suivi des Absences
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                Vue globale — {absences.length} absence{absences.length > 1 ? 's' : ''} enregistree{absences.length > 1 ? 's' : ''}
            </p>
        </div>
        <div class="bg-amber-50 border border-amber-200 rounded-xl px-4 py-2.5 text-xs text-amber-700
                    flex items-center gap-2">
            <svg class="w-4 h-4 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            Saisies par les professeurs — consultation uniquement
        </div>
    </div>

    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                    rounded-xl px-4 py-3 mb-4 text-sm justify-between">
            <span>❌ {error}</span>
            <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    <!-- Tableau lecture seule — pas d'actions -->
    <DataTable {columns} items={absences} {loading} emptyMsg="Aucune absence enregistree.">

        <svelte:fragment slot="cell" let:col let:item>
            {@html col.render ? col.render(item) : (item[col.key] ?? '—')}
        </svelte:fragment>

        <!-- Aucune action pour l'admin -->
        <svelte:fragment slot="actions" let:item>
            <span class="text-slate-300 text-xs italic">—</span>
        </svelte:fragment>

    </DataTable>
</div>
