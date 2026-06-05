<script>
    export let items    = [];
    export let columns  = [];
    export let loading  = false;
    export let emptyMsg = 'Aucune donnée.';

    let search  = '';
    let sortKey = null;
    let sortAsc = true;

    $: filtered = items.filter(item =>
        !search || columns.some(col =>
            String(item[col.key] ?? '').toLowerCase().includes(search.toLowerCase())
        )
    );

    $: sorted = sortKey
        ? [...filtered].sort((a, b) => {
            const va = String(a[sortKey] ?? '');
            const vb = String(b[sortKey] ?? '');
            return sortAsc ? va.localeCompare(vb, 'fr') : vb.localeCompare(va, 'fr');
          })
        : filtered;

    function toggleSort(key) {
        if (sortKey === key) sortAsc = !sortAsc;
        else { sortKey = key; sortAsc = true; }
    }
</script>

<!-- Barre de recherche -->
<div class="relative mb-5">
    <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none">
        <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/>
        </svg>
    </div>
    <input
        type="text"
        bind:value={search}
        placeholder="Rechercher dans le tableau..."
        class="w-full pl-10 pr-10 py-2.5 bg-white border border-slate-200 rounded-xl text-sm
               text-slate-700 placeholder-slate-400
               focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent
               shadow-sm transition"
    />
    {#if search}
        <button
            on:click={() => search = ''}
            class="absolute inset-y-0 right-0 pr-3.5 flex items-center text-slate-400
                   hover:text-slate-600 transition">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
        </button>
    {/if}
</div>

<!-- Info résultats -->
<div class="flex items-center justify-between mb-3">
    <p class="text-xs text-slate-400">
        {#if search}
            <span class="text-indigo-600 font-medium">{sorted.length}</span>
            résultat{sorted.length > 1 ? 's' : ''} pour
            "<span class="text-slate-600 font-medium">{search}</span>"
        {:else}
            <span class="font-medium text-slate-600">{sorted.length}</span>
            entrée{sorted.length > 1 ? 's' : ''}
        {/if}
    </p>
</div>

<!-- Table -->
<div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
    {#if loading}
        <div class="py-20 text-center">
            <div class="inline-flex items-center gap-3 text-slate-400">
                <svg class="animate-spin w-5 h-5 text-indigo-500" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                </svg>
                <span class="text-sm">Chargement en cours...</span>
            </div>
        </div>
    {:else}
        <table class="w-full text-sm">
            <thead>
                <tr class="bg-gradient-to-r from-indigo-900 to-indigo-700 text-white">
                    {#each columns as col}
                        <th
                            class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide
                                   {col.sortable ? 'cursor-pointer select-none hover:bg-white/10 transition' : ''}"
                            on:click={() => col.sortable && toggleSort(col.key)}
                        >
                            <div class="flex items-center gap-1.5">
                                {col.label}
                                {#if col.sortable}
                                    <span class="opacity-50 text-xs">
                                        {sortKey === col.key ? (sortAsc ? '▲' : '▼') : '⇅'}
                                    </span>
                                {/if}
                            </div>
                        </th>
                    {/each}
                    <!-- En-tête colonne Actions -->
                    <th class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide">
                        Actions
                    </th>
                </tr>
            </thead>
            <tbody class="divide-y divide-slate-100">
                {#if sorted.length === 0}
                    <tr>
                        <td colspan={columns.length + 1} class="px-5 py-16 text-center">
                            <div class="flex flex-col items-center gap-2 text-slate-400">
                                <svg class="w-10 h-10 opacity-40" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                                          d="M9.172 16.172a4 4 0 015.656 0M9 10h.01M15 10h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                                </svg>
                                <span class="text-sm">
                                    {search ? `Aucun résultat pour "${search}"` : emptyMsg}
                                </span>
                            </div>
                        </td>
                    </tr>
                {:else}
                    {#each sorted as item, idx}
                        <tr class="hover:bg-indigo-50/40 transition-colors duration-150
                                   {idx % 2 === 0 ? 'bg-white' : 'bg-slate-50/50'}">
                            {#each columns as col}
                                <td class="px-5 py-3.5 text-slate-700">
                                    <slot name="cell" {col} {item}>
                                        {item[col.key] ?? '—'}
                                    </slot>
                                </td>
                            {/each}
                            <!-- Cellule Actions -->
                            <td class="px-5 py-3.5">
                                <slot name="actions" {item} />
                            </td>
                        </tr>
                    {/each}
                {/if}
            </tbody>
        </table>

        <!-- Footer avec compteur -->
        {#if sorted.length > 0}
            <div class="px-5 py-3 bg-slate-50 border-t border-slate-100 flex items-center justify-between">
                <span class="text-xs text-slate-400">
                    Total : <strong class="text-slate-600">{sorted.length}</strong>
                    {sorted.length !== items.length ? ` / ${items.length}` : ''} entrée{sorted.length > 1 ? 's' : ''}
                </span>
                {#if search}
                    <button on:click={() => search = ''}
                            class="text-xs text-indigo-500 hover:text-indigo-700 transition font-medium">
                        Effacer le filtre ×
                    </button>
                {/if}
            </div>
        {/if}
    {/if}
</div>
