<script>
    import { onMount } from 'svelte';
    import { seancesApi } from '$lib/api/index.js';

    let seances = [];
    let loading = true;
    let error   = '';
    let search  = '';

    const typeColors = {
        CM: 'bg-blue-100 text-blue-800',
        TD: 'bg-emerald-100 text-emerald-800',
        TP: 'bg-orange-100 text-orange-800'
    };

    onMount(async () => {
        try { seances = await seancesApi.findByProfesseur(); }
        catch(e) { error = e.message; }
        finally { loading = false; }
    });

    $: filtered = seances.filter(s =>
        !search ||
        (s.dateSeance ?? '').includes(search) ||
        (s.cours?.module?.nom ?? '').toLowerCase().includes(search.toLowerCase())
    );

    // nbAbsences vient du DTO — plus de @JsonIgnore
    $: totalAbsences = seances.reduce((sum, s) => sum + (s.nbAbsences ?? 0), 0);
</script>

<svelte:head><title>Mes Seances</title></svelte:head>

<div class="max-w-5xl mx-auto px-6 py-8">

    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">📅</span> Mes Seances
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {seances.length} seance{seances.length > 1 ? 's' : ''} ·
                <span class="text-red-500 font-medium">
                    {totalAbsences} absence{totalAbsences > 1 ? 's' : ''} au total
                </span>
            </p>
        </div>
    </div>

    {#if error}
        <div class="bg-red-50 border border-red-200 text-red-700 rounded-xl px-4 py-3 mb-5 text-sm">
            ❌ {error}
        </div>
    {/if}

    <!-- Recherche -->
    <div class="relative mb-5">
        <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none">
            <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/>
            </svg>
        </div>
        <input type="text" bind:value={search}
               placeholder="Rechercher par date, module..."
               class="w-full pl-10 pr-4 py-2.5 bg-white border border-slate-200 rounded-xl
                      text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500 shadow-sm transition"/>
        {#if search}
            <button on:click={() => search = ''}
                    class="absolute inset-y-0 right-0 pr-3.5 flex items-center
                           text-slate-400 hover:text-slate-600">✕</button>
        {/if}
    </div>

    {#if loading}
        <div class="flex items-center gap-3 text-slate-400 py-10">
            <svg class="animate-spin w-5 h-5 text-emerald-500" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
            </svg>
            Chargement...
        </div>

    {:else if filtered.length === 0}
        <div class="bg-white rounded-2xl border border-slate-200 p-12 text-center text-slate-400">
            <div class="text-5xl mb-3">📅</div>
            <p>{search ? 'Aucun résultat' : 'Aucune séance assignée.'}</p>
        </div>

    {:else}
        <div class="space-y-3">
            {#each filtered as s}
                {@const nb = s.nbAbsences ?? 0}
                <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-5
                            hover:shadow-md transition-all duration-150">
                    <div class="flex items-center justify-between gap-4">

                        <!-- Infos séance -->
                        <div class="flex items-center gap-4 flex-1 min-w-0">
                            <div class="w-11 h-11 rounded-xl bg-emerald-100 flex items-center
                                        justify-center text-lg shrink-0">📅</div>
                            <div class="min-w-0">
                                <div class="flex items-center gap-2 flex-wrap">
                                    <span class="font-bold text-slate-800">{s.dateSeance}</span>
                                    {#if s.type?.nom}
                                        <span class="{typeColors[s.type.nom] ?? 'bg-slate-100 text-slate-600'}
                                                     text-xs font-bold px-2 py-0.5 rounded-full">
                                            {s.type.nom}
                                        </span>
                                    {/if}
                                </div>
                                <div class="flex items-center gap-2 mt-1 flex-wrap">
                                    {#if s.cours?.module?.nom}
                                        <span class="bg-blue-100 text-blue-700 text-xs font-semibold
                                                     px-2 py-0.5 rounded-full">
                                            📚 {s.cours.module.nom}
                                        </span>
                                    {/if}
                                    {#if s.cours?.module?.filiere?.nom}
                                        <span class="text-slate-400 text-xs">
                                            🏫 {s.cours.module.filiere.nom}
                                        </span>
                                    {/if}
                                </div>
                            </div>
                        </div>

                        <!-- Badge absents — nb vient du DTO -->
                        <div class="{nb > 0
                                        ? 'bg-red-100 text-red-700 border-red-200'
                                        : 'bg-emerald-50 text-emerald-600 border-emerald-200'}
                                     border rounded-xl px-3 py-2 text-center shrink-0 min-w-16">
                            <div class="text-lg font-black">{nb}</div>
                            <div class="text-xs">absent{nb > 1 ? 's' : ''}</div>
                        </div>

                        <!-- Bouton -->
                        <a href="/professeur/seances/{s.id}/absences"
                           class="inline-flex items-center gap-2 bg-emerald-600 hover:bg-emerald-700
                                  text-white text-sm font-semibold px-4 py-2.5 rounded-xl
                                  shadow-sm transition-all hover:-translate-y-0.5 shrink-0">
                            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                      d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4"/>
                            </svg>
                            Absences
                        </a>
                    </div>
                </div>
            {/each}
        </div>
    {/if}
</div>
