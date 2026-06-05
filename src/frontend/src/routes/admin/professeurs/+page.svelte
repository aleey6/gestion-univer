<script>
    import { onMount }        from 'svelte';
    import { professeursApi } from '$lib/api/index.js';
    import DataTable          from '$lib/components/DataTable.svelte';
    import ExcelToolbar       from '$lib/components/ExcelToolbar.svelte';

    let professeurs = [];
    let loading     = true;
    let error       = '';
    let success     = '';

    const columns = [
        { key: 'id',         label: '#',           sortable: false },
        { key: 'nom',        label: 'Nom',          sortable: true  },
        { key: 'prenom',     label: 'Prénom',       sortable: true  },
        { key: 'specialite', label: 'Spécialité',   sortable: true  },
    ];

    onMount(loadProfesseurs);

    async function loadProfesseurs() {
        loading = true;
        try {
            professeurs = await professeursApi.findAll();
        } catch(e) {
            error = 'Erreur de chargement.';
        } finally {
            loading = false;
        }
    }

    async function deleteProf(id) {
        if (!confirm('Supprimer ce professeur ?')) return;
        try {
            await professeursApi.delete(id);
            success = 'Professeur supprimé.';
            await loadProfesseurs();
        } catch(e) {
            error = e.message;
        }
    }
</script>

<svelte:head><title>Professeurs</title></svelte:head>

<div class="max-w-7xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-4">
        <h2 class="text-xl font-bold text-indigo-900">👨‍🏫 Gestion des Professeurs</h2>
        <a href="/admin/professeurs/new"
           class="bg-indigo-900 hover:bg-indigo-800 text-white text-sm font-semibold
                  px-4 py-2 rounded-xl transition">
            + Ajouter
        </a>
    </div>

    <!-- Barre Excel -->
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 px-5 py-4 mb-5">
        <ExcelToolbar entity="professeurs" onImported={loadProfesseurs} />
    </div>

    <!-- Alertes -->
    {#if success}
        <div class="bg-green-50 border border-green-300 text-green-800 rounded-xl px-4 py-3 mb-4 text-sm flex justify-between">
            ✅ {success} <button on:click={() => success = ''}>✕</button>
        </div>
    {/if}
    {#if error}
        <div class="bg-red-50 border border-red-300 text-red-800 rounded-xl px-4 py-3 mb-4 text-sm flex justify-between">
            ❌ {error} <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    <!-- Tableau -->
    <DataTable {columns} items={professeurs} {loading} emptyMsg="Aucun professeur enregistré.">

        <svelte:fragment slot="cell" let:col let:item>
            {#if col.key === 'specialite'}
                <span class="bg-purple-100 text-purple-800 text-xs font-semibold px-2.5 py-1 rounded-full">
                    {item.specialite}
                </span>
            {:else}
                {item[col.key] ?? '—'}
            {/if}
        </svelte:fragment>

        <svelte:fragment slot="actions" let:item>
            <div class="flex gap-2">
                <a href="/admin/professeurs/{item.id}"
                   class="bg-amber-400 hover:bg-amber-500 text-white text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                    ✏️
                </a>
                <button on:click={() => deleteProf(item.id)}
                        class="bg-red-500 hover:bg-red-600 text-white text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                    🗑️
                </button>
            </div>
        </svelte:fragment>

    </DataTable>
</div>
