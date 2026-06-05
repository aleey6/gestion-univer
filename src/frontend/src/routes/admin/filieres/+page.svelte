<script>
    import { onMount }    from 'svelte';
    import { filieresApi } from '$lib/api/index.js';
    import DataTable       from '$lib/components/DataTable.svelte';

    let filieres = [];
    let loading  = true;
    let success  = '';
    let error    = '';

    const columns = [
        { key: 'id',  label: '#' },
        { key: 'nom', label: 'Filière', sortable: true,
          render: f => `<span class="font-semibold text-slate-800">${f.nom}</span>` },
        { key: 'nbModules',   label: 'Modules', sortable: false,
          render: f => {
              const n = f.nbModules ?? 0;
              return `<span class="bg-blue-100 text-blue-800 text-xs font-bold px-2.5 py-1 rounded-full">
                          ${n} module${n > 1 ? 's' : ''}
                      </span>`;
          }},
        { key: 'nbEtudiants', label: 'Étudiants', sortable: false,
          render: f => {
              const n = f.nbEtudiants ?? 0;
              return n > 0
                  ? `<span class="bg-emerald-100 text-emerald-800 text-xs font-bold px-2.5 py-1 rounded-full">
                         ${n} étudiant${n > 1 ? 's' : ''}
                     </span>`
                  : `<span class="text-slate-400 text-xs italic">Aucun étudiant</span>`;
          }},
    ];

    onMount(load);

    async function load() {
        loading = true;
        try { filieres = await filieresApi.findAll(); }
        catch(e) { error = e.message; }
        finally { loading = false; }
    }

    async function deleteFiliere(id) {
        if (!confirm('Supprimer cette filière ?')) return;
        try {
            await filieresApi.delete(id);
            success = 'Filière supprimée.';
            setTimeout(() => success = '', 3000);
            await load();
        } catch(e) {
            error = e.message;
        }
    }
</script>

<svelte:head><title>Filières — Admin</title></svelte:head>

<div class="max-w-7xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">🏫</span> Gestion des Filières
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {filieres.length} filière{filieres.length > 1 ? 's' : ''} au total
            </p>
        </div>
        <a href="/admin/filieres/new"
           class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                  text-white text-sm font-semibold px-5 py-2.5 rounded-xl
                  shadow-sm shadow-indigo-200 transition-all hover:-translate-y-0.5">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
            </svg>
            Ajouter
        </a>
    </div>

    <!-- Alertes -->
    {#if success}
        <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200 text-emerald-800
                    rounded-xl px-4 py-3 mb-4 text-sm">
            <svg class="w-4 h-4 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
            {success}
        </div>
    {/if}
    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                    rounded-xl px-4 py-3 mb-4 text-sm justify-between">
            <span>❌ {error}</span>
            <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    <!-- Tableau -->
    <DataTable {columns} items={filieres} {loading} emptyMsg="Aucune filière enregistrée.">

        <svelte:fragment slot="cell" let:col let:item>
            {#if col.render}
                {@html col.render(item)}
            {:else}
                {item[col.key] ?? '—'}
            {/if}
        </svelte:fragment>

        <svelte:fragment slot="actions" let:item>
            <div class="flex items-center gap-2">
                <!-- Bouton Gérer → page détail avec onglets -->
                <a href="/admin/filieres/{item.id}"
                   class="inline-flex items-center gap-1.5
                          bg-indigo-50 hover:bg-indigo-100 border border-indigo-200
                          text-indigo-700 text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                              d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"/><circle cx="12" cy="12" r="3"/>
                    </svg>
                    Gérer
                </a>
                <button
                    on:click={() => deleteFiliere(item.id)}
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
