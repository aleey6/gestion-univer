<script>
    import { onMount } from 'svelte';
    import DataTable from './DataTable.svelte';

    export let title    = '';
    export let icon     = '';
    export let columns  = [];
    export let loadFn   = async () => [];
    export let deleteFn = async (id) => {};
    export let newHref  = '';
    export let editHref = (item) => `${item.id}`;

    let items   = [];
    let loading = true;
    let success = '';
    let error   = '';

    onMount(load);

    async function load() {
        loading = true; error = '';
        try   { items = await loadFn(); }
        catch (e) { error = e.message || 'Erreur de chargement'; }
        finally   { loading = false; }
    }

    async function handleDelete(item) {
        if (!confirm(`Supprimer cet élément ? Cette action est irréversible.`)) return;
        try {
            await deleteFn(item.id);
            success = 'Élément supprimé avec succès.';
            setTimeout(() => success = '', 4000);
            await load();
        } catch (e) {
            error = e.message || 'Erreur lors de la suppression';
        }
    }
</script>

<div class="max-w-7xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">{icon}</span>
                {title}
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {items.length} entrée{items.length > 1 ? 's' : ''} au total
            </p>
        </div>
        {#if newHref}
            <a href={newHref}
               class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                      text-white text-sm font-semibold px-5 py-2.5 rounded-xl
                      shadow-sm shadow-indigo-200 transition-all duration-200
                      hover:shadow-md hover:shadow-indigo-300 hover:-translate-y-0.5">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                </svg>
                Ajouter
            </a>
        {/if}
    </div>

    <!-- Alertes -->
    {#if success}
        <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200
                    text-emerald-800 rounded-xl px-4 py-3 mb-5 text-sm shadow-sm">
            <svg class="w-5 h-5 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
            <span class="flex-1">{success}</span>
            <button on:click={() => success = ''}
                    class="text-emerald-400 hover:text-emerald-600 transition">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                </svg>
            </button>
        </div>
    {/if}
    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200
                    text-red-700 rounded-xl px-4 py-3 mb-5 text-sm shadow-sm">
            <svg class="w-5 h-5 text-red-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            <span class="flex-1">{error}</span>
            <button on:click={() => error = ''}
                    class="text-red-400 hover:text-red-600 transition">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                </svg>
            </button>
        </div>
    {/if}

    <!-- Table -->
    <DataTable {columns} {items} {loading} emptyMsg="Aucune donnée disponible.">

        <svelte:fragment slot="cell" let:col let:item>
            {#if col.render}
                {@html col.render(item)}
            {:else}
                <span class="text-slate-700">{item[col.key] ?? '—'}</span>
            {/if}
        </svelte:fragment>

        <!-- Actions avec texte + icônes -->
        <svelte:fragment slot="actions" let:item>
            <div class="flex items-center gap-2">
                <a href={editHref(item)}
                   class="inline-flex items-center gap-1.5
                          bg-amber-50 hover:bg-amber-100 border border-amber-200
                          text-amber-700 hover:text-amber-800
                          text-xs font-semibold px-3 py-1.5 rounded-lg transition-all duration-150">
                    <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                              d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                    </svg>
                    Modifier
                </a>
                <button
                    on:click={() => handleDelete(item)}
                    class="inline-flex items-center gap-1.5
                           bg-red-50 hover:bg-red-100 border border-red-200
                           text-red-600 hover:text-red-700
                           text-xs font-semibold px-3 py-1.5 rounded-lg transition-all duration-150">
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
