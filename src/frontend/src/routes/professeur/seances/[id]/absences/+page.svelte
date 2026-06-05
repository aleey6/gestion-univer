<script>
    import { onMount }   from 'svelte';
    import { page }      from '$app/stores';
    import { goto }      from '$app/navigation';
    import { absencesApi, seancesApi } from '$lib/api/index.js';

    const seanceId = $page.params.id;

    let seance    = null;
    let etudiants = [];       // tous les étudiants du module
    let absents   = new Set(); // IDs des étudiants absents
    let loading   = true;
    let saving    = false;
    let success   = '';
    let error     = '';

    onMount(async () => {
        try {
            const [seanceData, etudiantsData, absencesData] = await Promise.all([
                seancesApi.findById(seanceId),
                absencesApi.profEtudiants(seanceId),
                absencesApi.profBySeance(seanceId),
            ]);
            seance    = seanceData;
            etudiants = etudiantsData;
            // Pré-cocher les étudiants déjà marqués absents
            absents   = new Set(absencesData.map(a => a.etudiant?.id));
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    });

    function toggleAbsent(etudiantId) {
        if (absents.has(etudiantId)) absents.delete(etudiantId);
        else                         absents.add(etudiantId);
        absents = new Set(absents); // trigger réactivité Svelte
    }

    function toggleAll() {
        if (absents.size === etudiants.length) absents = new Set();
        else absents = new Set(etudiants.map(e => e.id));
    }

    async function handleSave() {
        saving = true; error = ''; success = '';
        try {
            const ids = Array.from(absents).map(Number);
            const result = await absencesApi.profMarquer(seanceId, ids);
            success = result.message || 'Absences enregistrées.';
            setTimeout(() => goto('/professeur/seances'), 1500);
        } catch(e) {
            error = e.message;
        } finally {
            saving = false;
        }
    }
</script>

<svelte:head><title>Marquer Absences</title></svelte:head>

<div class="max-w-3xl mx-auto px-6 py-8">

    <!-- Breadcrumb -->
    <div class="flex items-center gap-2 text-sm mb-6">
        <a href="/professeur/seances"
           class="flex items-center gap-1.5 text-emerald-600 hover:text-emerald-800 font-medium transition">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
            </svg>
            Mes Séances
        </a>
        <span class="text-slate-300">/</span>
        <span class="text-slate-500">Marquer absences</span>
    </div>

    <!-- Info séance -->
    {#if seance}
        <div class="bg-gradient-to-r from-emerald-700 to-emerald-600 rounded-2xl p-5 mb-6 text-white">
            <div class="flex items-center gap-3">
                <div class="w-12 h-12 bg-white/20 rounded-xl flex items-center justify-center text-2xl">
                    📅
                </div>
                <div>
                    <h2 class="font-bold text-lg">{seance.dateSeance}</h2>
                    <div class="flex items-center gap-2 text-emerald-200 text-sm mt-0.5">
                        {#if seance.cours?.module?.nom}
                            <span>📚 {seance.cours.module.nom}</span>
                        {/if}
                        {#if seance.type?.nom}
                            <span class="bg-white/20 px-2 py-0.5 rounded-full text-xs font-bold">
                                {seance.type.nom}
                            </span>
                        {/if}
                    </div>
                </div>
            </div>
        </div>
    {/if}

    <!-- Alertes -->
    {#if success}
        <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200
                    text-emerald-800 rounded-xl px-4 py-3 mb-5 text-sm">
            <svg class="w-5 h-5 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
            {success} — Redirection en cours...
        </div>
    {/if}
    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                    rounded-xl px-4 py-3 mb-5 text-sm justify-between">
            <span>❌ {error}</span>
            <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    {#if loading}
        <div class="text-center py-16 text-slate-400">Chargement...</div>

    {:else if etudiants.length === 0}
        <div class="bg-white rounded-2xl border border-slate-200 p-12 text-center text-slate-400">
            <div class="text-5xl mb-3">👨‍🎓</div>
            <p>Aucun étudiant trouvé pour cette séance.</p>
            <p class="text-xs mt-1">Vérifiez que le cours a un module avec une filière.</p>
        </div>

    {:else}
        <!-- Liste étudiants -->
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">

            <!-- En-tête avec actions globales -->
            <div class="px-5 py-4 border-b border-slate-100 flex items-center justify-between">
                <div>
                    <h3 class="font-semibold text-slate-800">Liste des étudiants</h3>
                    <p class="text-xs text-slate-400 mt-0.5">
                        {etudiants.length} étudiant{etudiants.length > 1 ? 's' : ''} ·
                        <span class="text-red-600 font-medium">{absents.size} absent{absents.size > 1 ? 's' : ''}</span>
                    </p>
                </div>
                <button on:click={toggleAll}
                        class="text-xs font-semibold px-3 py-1.5 rounded-lg border transition
                               {absents.size === etudiants.length
                                   ? 'bg-slate-100 border-slate-200 text-slate-600 hover:bg-slate-200'
                                   : 'bg-red-50 border-red-200 text-red-600 hover:bg-red-100'}">
                    {absents.size === etudiants.length ? 'Tout présent' : 'Tout absent'}
                </button>
            </div>

            <!-- Étudiants -->
            <div class="divide-y divide-slate-100">
                {#each etudiants as e}
                    {@const isAbsent = absents.has(e.id)}
                    <label class="flex items-center gap-4 px-5 py-3.5 cursor-pointer
                                  hover:bg-slate-50 transition select-none
                                  {isAbsent ? 'bg-red-50/50' : ''}">

                        <!-- Checkbox custom -->
                        <div class="shrink-0">
                            <input type="checkbox"
                                   checked={isAbsent}
                                   on:change={() => toggleAbsent(e.id)}
                                   class="sr-only"/>
                            <div class="w-5 h-5 rounded border-2 flex items-center justify-center transition
                                        {isAbsent
                                            ? 'bg-red-500 border-red-500'
                                            : 'border-slate-300 hover:border-slate-400'}">
                                {#if isAbsent}
                                    <svg class="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7"/>
                                    </svg>
                                {/if}
                            </div>
                        </div>

                        <!-- Infos étudiant -->
                        <div class="flex-1 min-w-0">
                            <div class="flex items-center gap-2">
                                <span class="font-semibold text-slate-800 {isAbsent ? 'text-red-700' : ''}">
                                    {e.nom} {e.prenom}
                                </span>
                                {#if isAbsent}
                                    <span class="bg-red-100 text-red-700 text-xs font-bold px-2 py-0.5 rounded-full">
                                        Absent
                                    </span>
                                {:else}
                                    <span class="bg-emerald-100 text-emerald-700 text-xs font-semibold px-2 py-0.5 rounded-full">
                                        Présent
                                    </span>
                                {/if}
                            </div>
                            <p class="text-xs text-slate-400 font-mono mt-0.5">{e.cne}</p>
                        </div>

                        <!-- Filière -->
                        {#if e.filiere?.nom}
                            <span class="text-xs text-slate-400 shrink-0">{e.filiere.nom}</span>
                        {/if}
                    </label>
                {/each}
            </div>
        </div>

        <!-- Boutons action -->
        <div class="flex items-center gap-3 mt-5">
            <button
                on:click={handleSave}
                disabled={saving}
                class="inline-flex items-center gap-2 bg-emerald-600 hover:bg-emerald-700
                       text-white font-semibold px-6 py-2.5 rounded-xl shadow-sm
                       transition-all disabled:opacity-60">
                {#if saving}
                    <svg class="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                        <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                        <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                    </svg>
                    Enregistrement...
                {:else}
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                    </svg>
                    Enregistrer les absences ({absents.size})
                {/if}
            </button>
            <a href="/professeur/seances"
               class="inline-flex items-center gap-2 bg-slate-100 hover:bg-slate-200
                      text-slate-600 font-semibold px-6 py-2.5 rounded-xl transition">
                Annuler
            </a>
        </div>
    {/if}
</div>
