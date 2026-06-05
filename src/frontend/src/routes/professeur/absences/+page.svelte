<script>
    import { onMount } from 'svelte';
    import { user }    from '$lib/stores/auth.js';
    import { seancesApi, absencesApi } from '$lib/api/index.js';

    let seances  = [];
    let loading  = true;
    let error    = '';
    let search   = '';
    let filterModule = '';

    // Toutes les absences groupées par séance
    let absencesParSeance = {};

    onMount(async () => {
        try {
            seances = await seancesApi.findByProfesseur();
            // Charger les absences de chaque séance
            for (const s of seances) {
                const abs = await absencesApi.profBySeance(s.id);
                absencesParSeance[s.id] = abs;
            }
            absencesParSeance = { ...absencesParSeance };
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    });

    // Modules distincts pour le filtre
    $: modules = [...new Set(
        seances
            .map(s => s.cours?.module?.nom)
            .filter(Boolean)
    )];

    // Séances filtrées
    $: filtered = seances.filter(s => {
        const modNom = s.cours?.module?.nom ?? '';
        const matchSearch = !search || (
            s.dateSeance?.includes(search) ||
            modNom.toLowerCase().includes(search.toLowerCase())
        );
        const matchModule = !filterModule || modNom === filterModule;
        return matchSearch && matchModule;
    });

    // Total absences pour les séances filtrées
    $: totalAbsences = filtered.reduce((sum, s) =>
        sum + (absencesParSeance[s.id]?.length ?? 0), 0);

    // Stats header = absences de toutes les séances via nbAbsences du DTO
    $: totalAbsencesHeader = seances.reduce((sum, s) => sum + (s.nbAbsences ?? 0), 0);

    async function supprimerAbsence(seanceId, absenceId) {
        if (!confirm('Retirer cette absence ?')) return;
        try {
            await absencesApi.profDelete(absenceId);
            absencesParSeance[seanceId] = absencesParSeance[seanceId]
                .filter(a => a.id !== absenceId);
            absencesParSeance = { ...absencesParSeance };
        } catch(e) {
            error = e.message;
        }
    }
</script>

<svelte:head><title>Absences — Professeur</title></svelte:head>

<div class="max-w-5xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">📋</span> Gestion des Absences
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {seances.length} séance{seances.length > 1 ? 's' : ''} ·
                <span class="text-red-600 font-medium">{totalAbsencesHeader} absence{totalAbsencesHeader > 1 ? 's' : ''}</span>
            </p>
        </div>
        <a href="/professeur/seances"
           class="inline-flex items-center gap-2 bg-emerald-600 hover:bg-emerald-700
                  text-white text-sm font-semibold px-4 py-2.5 rounded-xl transition">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M12 4v16m8-8H4"/>
            </svg>
            Marquer absences
        </a>
    </div>

    {#if error}
        <div class="bg-red-50 border border-red-200 text-red-700 rounded-xl px-4 py-3 mb-5 text-sm
                    flex justify-between">
            <span>❌ {error}</span>
            <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    <!-- Filtres -->
    <div class="flex gap-3 mb-5 flex-wrap">
        <div class="relative flex-1 min-w-48">
            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/>
                </svg>
            </div>
            <input type="text" bind:value={search}
                   placeholder="Rechercher par date, module..."
                   class="w-full pl-9 pr-4 py-2.5 bg-white border border-slate-200 rounded-xl
                          text-sm focus:outline-none focus:ring-2 focus:ring-emerald-500 shadow-sm transition"/>
        </div>
        {#if modules.length > 1}
            <select bind:value={filterModule}
                    class="px-4 py-2.5 bg-white border border-slate-200 rounded-xl text-sm
                           focus:outline-none focus:ring-2 focus:ring-emerald-500 shadow-sm">
                <option value="">Tous les modules</option>
                {#each modules as m}
                    <option value={m}>{m}</option>
                {/each}
            </select>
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
            <div class="text-5xl mb-3">📋</div>
            <p>Aucune séance trouvée.</p>
        </div>

    {:else}
        <div class="space-y-4">
            {#each filtered as seance}
                {@const absSeance = absencesParSeance[seance.id] ?? []}
                <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">

                    <!-- En-tête séance -->
                    <div class="flex items-center justify-between px-5 py-3.5 border-b border-slate-100">
                        <div class="flex items-center gap-3">
                            <span class="text-lg">📅</span>
                            <div>
                                <span class="font-semibold text-slate-800">{seance.dateSeance}</span>
                                {#if seance.type?.nom}
                                    <span class="ml-2 bg-slate-100 text-slate-600 text-xs font-bold
                                                 px-2 py-0.5 rounded-full">{seance.type.nom}</span>
                                {/if}
                                {#if seance.cours?.module?.nom}
                                    <span class="ml-2 bg-blue-100 text-blue-700 text-xs font-semibold
                                                 px-2 py-0.5 rounded-full">📚 {seance.cours.module.nom}</span>
                                {/if}
                            </div>
                        </div>
                        <div class="flex items-center gap-3">
                            <span class="{absSeance.length > 0
                                            ? 'bg-red-100 text-red-700'
                                            : 'bg-emerald-100 text-emerald-700'}
                                         text-xs font-bold px-2.5 py-1 rounded-full">
                                {absSeance.length} absent{absSeance.length > 1 ? 's' : ''}
                            </span>
                            <a href="/professeur/seances/{seance.id}/absences"
                               class="inline-flex items-center gap-1.5 bg-emerald-50 hover:bg-emerald-100
                                      border border-emerald-200 text-emerald-700 text-xs font-semibold
                                      px-3 py-1.5 rounded-lg transition">
                                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                          d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                                </svg>
                                Modifier
                            </a>
                        </div>
                    </div>

                    <!-- Liste des absents -->
                    {#if absSeance.length === 0}
                        <div class="px-5 py-3 text-slate-400 text-sm italic">
                            Tous les étudiants étaient présents.
                        </div>
                    {:else}
                        <div class="divide-y divide-slate-50">
                            {#each absSeance as absence}
                                <div class="flex items-center justify-between px-5 py-2.5
                                            hover:bg-slate-50 transition">
                                    <div class="flex items-center gap-3">
                                        <div class="w-7 h-7 rounded-full bg-red-100 flex items-center
                                                    justify-center text-xs text-red-600 font-bold shrink-0">
                                            {absence.etudiant?.nom?.[0] ?? '?'}
                                        </div>
                                        <div>
                                            <span class="text-sm font-medium text-slate-800">
                                                {absence.etudiant?.nom ?? '—'} {absence.etudiant?.prenom ?? ''}
                                            </span>
                                            <span class="text-xs text-slate-400 font-mono ml-2">
                                                {absence.etudiant?.cne ?? ''}
                                            </span>
                                        </div>
                                    </div>
                                    <button
                                        on:click={() => supprimerAbsence(seance.id, absence.id)}
                                        class="inline-flex items-center gap-1 text-slate-400
                                               hover:text-red-600 hover:bg-red-50 text-xs font-medium
                                               px-2.5 py-1 rounded-lg transition">
                                        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                  d="M6 18L18 6M6 6l12 12"/>
                                        </svg>
                                        Retirer
                                    </button>
                                </div>
                            {/each}
                        </div>
                    {/if}
                </div>
            {/each}
        </div>
    {/if}
</div>
