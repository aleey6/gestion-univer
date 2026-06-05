<script>
    import { onMount }      from 'svelte';
    import { etudiantsApi } from '$lib/api/index.js';
    import DataTable        from '$lib/components/DataTable.svelte';
    import ExcelToolbar     from '$lib/components/ExcelToolbar.svelte';

    let etudiants = [];
    let loading   = true;
    let error     = '';
    let success   = '';

    const columns = [
        { key: 'id',       label: '#',          sortable: false },
        { key: 'nom',      label: 'Nom',         sortable: true  },
        { key: 'prenom',   label: 'Prénom',      sortable: true  },
        { key: 'cne',      label: 'CNE',         sortable: true  },
        { key: '_filiere', label: 'Filière',     sortable: true  },
        { key: '_annee',   label: 'Année Univ.', sortable: false },
    ];

    onMount(loadEtudiants);

    async function loadEtudiants() {
        loading = true;
        try {
            const data = await etudiantsApi.findAll();
            etudiants = data.map(e => ({
                ...e,
                _filiere: e.filiere?.nom     ?? '—',
                _annee:   e.anneeUniv?.annee ?? '—',
            }));
        } catch(e) {
            error = 'Erreur de chargement.';
        } finally {
            loading = false;
        }
    }

    async function deleteEtudiant(id) {
        if (!confirm('Supprimer cet étudiant ? Cette action est irréversible.')) return;
        try {
            await etudiantsApi.delete(id);
            success = 'Étudiant supprimé avec succès.';
            setTimeout(() => success = '', 4000);
            await loadEtudiants();
        } catch(e) {
            error = e.message;
        }
    }
</script>

<svelte:head><title>Étudiants — Admin</title></svelte:head>

<div class="max-w-7xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">👨‍🎓</span> Gestion des Étudiants
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {etudiants.length} étudiant{etudiants.length > 1 ? 's' : ''} enregistré{etudiants.length > 1 ? 's' : ''}
            </p>
        </div>
        <a href="/admin/etudiants/new"
           class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                  text-white text-sm font-semibold px-5 py-2.5 rounded-xl
                  shadow-sm shadow-indigo-200 transition-all hover:-translate-y-0.5">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
            </svg>
            Ajouter un étudiant
        </a>
    </div>

    <!-- Barre Excel -->
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 px-5 py-4 mb-5">
        <ExcelToolbar entity="etudiants" onImported={loadEtudiants} />
    </div>

    <!-- Alertes -->
    {#if success}
        <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200 text-emerald-800
                    rounded-xl px-4 py-3 mb-4 text-sm">
            <svg class="w-5 h-5 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
            <span class="flex-1">{success}</span>
            <button on:click={() => success = ''} class="text-emerald-400 hover:text-emerald-600">✕</button>
        </div>
    {/if}
    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                    rounded-xl px-4 py-3 mb-4 text-sm">
            <svg class="w-5 h-5 text-red-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            <span class="flex-1">{error}</span>
            <button on:click={() => error = ''} class="text-red-400 hover:text-red-600">✕</button>
        </div>
    {/if}

    <!-- Tableau -->
    <DataTable {columns} items={etudiants} {loading} emptyMsg="Aucun étudiant enregistré.">

        <svelte:fragment slot="cell" let:col let:item>
            {#if col.key === 'cne'}
                <span class="bg-indigo-100 text-indigo-800 text-xs font-semibold
                             px-2.5 py-1 rounded-full font-mono">
                    {item.cne}
                </span>
            {:else if col.key === '_filiere' && item._filiere !== '—'}
                <span class="bg-blue-50 text-blue-700 text-xs font-medium px-2.5 py-1 rounded-lg border border-blue-100">
                    {item._filiere}
                </span>
            {:else if col.key === '_annee' && item._annee !== '—'}
                <span class="bg-slate-100 text-slate-600 text-xs font-medium px-2.5 py-1 rounded-lg">
                    {item._annee}
                </span>
            {:else if col.key === 'id'}
                <span class="text-slate-400 text-xs font-mono">{item[col.key]}</span>
            {:else}
                <span class="text-slate-700 font-medium">{item[col.key] ?? '—'}</span>
            {/if}
        </svelte:fragment>

        <svelte:fragment slot="actions" let:item>
            <div class="flex items-center gap-2">
                <a href="/admin/etudiants/{item.id}"
                   class="inline-flex items-center gap-1.5
                          bg-amber-50 hover:bg-amber-100 border border-amber-200
                          text-amber-700 text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                              d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                    </svg>
                    Modifier
                </a>
                <button on:click={() => deleteEtudiant(item.id)}
                        class="inline-flex items-center gap-1.5
                               bg-red-50 hover:bg-red-100 border border-red-200
                               text-red-600 text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                              d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                    </svg>
                    Supprimer
                </button>
            </div>
        </svelte:fragment>

    </DataTable>
</div>
