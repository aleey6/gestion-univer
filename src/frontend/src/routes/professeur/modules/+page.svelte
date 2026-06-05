<script>
    import { onMount } from 'svelte';
    import { user }    from '$lib/stores/auth.js';
    import { modulesApi, notesApi } from '$lib/api/index.js';

    let modules = [];
    let loading = true;
    let error   = '';
    let search  = '';

    onMount(async () => {
        try {
            const all   = await modulesApi.findAll();
            const profId = $user?.professeur?.id;
            modules = profId
                ? all.filter(m => m.professeur?.id === profId)
                : all;

            // Charger le nb de notes par module
            for (const m of modules) {
                try {
                    const notes = await notesApi.profByModule(m.id);
                    m._nbNotes = notes.length;
                    // Calculer moyenne
                    if (notes.length > 0) {
                        m._moyenne = (notes.reduce((s, n) => s + n.valeur, 0) / notes.length).toFixed(2);
                    } else {
                        m._moyenne = null;
                    }
                } catch { m._nbNotes = 0; m._moyenne = null; }
            }
            modules = [...modules]; // trigger réactivité
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    });

    $: filtered = modules.filter(m =>
        (m.nom + ' ' + (m.filiere?.nom ?? '')).toLowerCase().includes(search.toLowerCase())
    );
</script>

<svelte:head><title>Mes Modules</title></svelte:head>

<div class="max-w-5xl mx-auto px-6 py-8">

    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">📚</span> Mes Modules
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {modules.length} module{modules.length > 1 ? 's' : ''} assigné{modules.length > 1 ? 's' : ''}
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
               placeholder="Rechercher un module..."
               class="w-full pl-10 pr-4 py-2.5 bg-white border border-slate-200 rounded-xl
                      text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500 shadow-sm transition"/>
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
            <div class="text-5xl mb-3">📚</div>
            <p>{search ? `Aucun résultat pour "${search}"` : 'Aucun module assigné.'}</p>
        </div>

    {:else}
        <div class="grid gap-4">
            {#each filtered as m}
                <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden
                            hover:shadow-md hover:-translate-y-0.5 transition-all duration-200">
                    <div class="flex items-center gap-5 p-5">

                        <!-- Icône -->
                        <div class="w-12 h-12 rounded-xl bg-emerald-100 flex items-center
                                    justify-center text-xl shrink-0">
                            📚
                        </div>

                        <!-- Infos module -->
                        <div class="flex-1 min-w-0">
                            <h3 class="font-bold text-slate-800 text-base">{m.nom}</h3>
                            <div class="flex items-center gap-3 mt-1 flex-wrap">
                                {#if m.filiere?.nom}
                                    <span class="bg-blue-100 text-blue-800 text-xs font-semibold
                                                 px-2.5 py-1 rounded-full">
                                        🏫 {m.filiere.nom}
                                    </span>
                                {/if}
                            </div>
                        </div>

                        <!-- Stats -->
                        <div class="flex items-center gap-4 shrink-0">
                            <div class="text-center">
                                <div class="text-xl font-black text-emerald-700">{m._nbNotes ?? 0}</div>
                                <div class="text-xs text-slate-400">note{(m._nbNotes ?? 0) > 1 ? 's' : ''}</div>
                            </div>
                            {#if m._moyenne !== null}
                                <div class="text-center">
                                    <div class="text-xl font-black
                                                {parseFloat(m._moyenne) >= 10 ? 'text-emerald-600' : 'text-red-500'}">
                                        {m._moyenne}
                                    </div>
                                    <div class="text-xs text-slate-400">moyenne</div>
                                </div>
                            {/if}

                            <!-- Lien vers les notes du module -->
                            <a href="/professeur/notes"
                               class="inline-flex items-center gap-1.5 bg-emerald-50 hover:bg-emerald-100
                                      border border-emerald-200 text-emerald-700 text-xs font-semibold
                                      px-3 py-1.5 rounded-lg transition">
                                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                          d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2"/>
                                </svg>
                                Notes
                            </a>
                        </div>
                    </div>
                </div>
            {/each}
        </div>
    {/if}
</div>
