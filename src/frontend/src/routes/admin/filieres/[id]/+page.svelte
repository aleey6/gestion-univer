<script>
    import { onMount } from 'svelte';
    import { page }    from '$app/stores';
    import { filieresApi, etudiantsApi } from '$lib/api/index.js';

    const filiereId = $page.params.id;

    let onglet       = 'infos';
    let filiere      = null;
    let inscrits     = [];       // liste des étudiants inscrits — rechargée via API dédiée
    let allEtudiants = [];
    let loading      = true;
    let saving       = false;
    let success      = '';
    let error        = '';
    let nom          = '';
    let searchAdd    = '';

    onMount(async () => {
        try {
            [filiere, inscrits, allEtudiants] = await Promise.all([
                filieresApi.findById(filiereId),
                filieresApi.getEtudiants(filiereId),  // endpoint dédié → pas de @JsonIgnore
                etudiantsApi.findAll(),
            ]);
            nom = filiere.nom;
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    });

    // Recharger uniquement la liste des inscrits après chaque action
    async function reloadInscrits() {
        inscrits = await filieresApi.getEtudiants(filiereId);
    }

    // IDs des inscrits pour filtrer les disponibles
    $: inscritsIds = new Set(inscrits.map(e => e.id));

    // Étudiants disponibles (non inscrits + filtre recherche)
    $: disponibles = allEtudiants.filter(e =>
        !inscritsIds.has(e.id) &&
        (e.nom + ' ' + e.prenom + ' ' + e.cne)
            .toLowerCase().includes(searchAdd.toLowerCase())
    );

    async function saveName() {
        if (!nom.trim()) return;
        saving = true; error = ''; success = '';
        try {
            await filieresApi.update(filiereId, { nom });
            filiere.nom = nom;
            success = 'Nom mis à jour.';
            setTimeout(() => success = '', 3000);
        } catch(e) {
            error = e.message;
        } finally {
            saving = false;
        }
    }

    async function addEtudiant(etudiantId) {
        error = '';
        try {
            await filieresApi.addEtudiant(filiereId, etudiantId);
            await reloadInscrits();   // recharge depuis le serveur
            success = 'Étudiant ajouté avec succès.';
            setTimeout(() => success = '', 2000);
        } catch(e) {
            error = e.message;
        }
    }

    async function removeEtudiant(etudiantId) {
        if (!confirm('Retirer cet étudiant de la filière ?')) return;
        error = '';
        try {
            await filieresApi.removeEtudiant(filiereId, etudiantId);
            await reloadInscrits();
            success = 'Étudiant retiré.';
            setTimeout(() => success = '', 2000);
        } catch(e) {
            error = e.message;
        }
    }
</script>

<svelte:head><title>Filière {filiere?.nom ?? ''}</title></svelte:head>

<div class="max-w-4xl mx-auto px-6 py-8">

    <!-- Breadcrumb -->
    <div class="flex items-center gap-2 text-sm mb-6">
        <a href="/admin/filieres"
           class="flex items-center gap-1.5 text-indigo-600 hover:text-indigo-800 font-medium transition">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
            </svg>
            Filières
        </a>
        <span class="text-slate-300">/</span>
        <span class="text-slate-600 font-medium">{filiere?.nom ?? '...'}</span>
    </div>

    {#if loading}
        <div class="flex items-center gap-3 text-slate-400 py-10">
            <svg class="animate-spin w-5 h-5 text-indigo-500" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
            </svg>
            Chargement...
        </div>

    {:else}
        <!-- Header -->
        <div class="bg-gradient-to-r from-indigo-700 to-indigo-600 rounded-2xl p-5 mb-6 text-white">
            <div class="flex items-center gap-3">
                <div class="w-12 h-12 bg-white/20 rounded-xl flex items-center justify-center text-2xl">🏫</div>
                <div>
                    <h2 class="font-bold text-xl">{filiere?.nom}</h2>
                    <div class="flex items-center gap-3 text-indigo-200 text-sm mt-0.5">
                        <span>📚 {filiere?.modules?.length ?? 0} module(s)</span>
                        <span>·</span>
                        <span>👨‍🎓 {inscrits.length} étudiant(s)</span>
                    </div>
                </div>
            </div>
        </div>

        <!-- Alertes -->
        {#if success}
            <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200
                        text-emerald-800 rounded-xl px-4 py-3 mb-4 text-sm">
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

        <!-- Onglets -->
        <div class="flex gap-1 bg-slate-100 p-1 rounded-xl mb-6 w-fit">
            <button on:click={() => onglet = 'infos'}
                    class="px-5 py-2 rounded-lg text-sm font-semibold transition
                           {onglet === 'infos' ? 'bg-white text-indigo-700 shadow-sm' : 'text-slate-500 hover:text-slate-700'}">
                ⚙️ Informations
            </button>
            <button on:click={() => onglet = 'etudiants'}
                    class="px-5 py-2 rounded-lg text-sm font-semibold transition flex items-center gap-2
                           {onglet === 'etudiants' ? 'bg-white text-indigo-700 shadow-sm' : 'text-slate-500 hover:text-slate-700'}">
                👨‍🎓 Étudiants
                <span class="bg-indigo-100 text-indigo-700 text-xs font-bold px-2 py-0.5 rounded-full">
                    {inscrits.length}
                </span>
            </button>
        </div>

        <!-- ONGLET INFOS -->
        {#if onglet === 'infos'}
            <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6">
                <h3 class="font-semibold text-slate-800 mb-4">Modifier le nom de la filière</h3>
                <form on:submit|preventDefault={saveName} class="flex gap-3">
                    <input type="text" bind:value={nom} required
                           class="flex-1 px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                  text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition"/>
                    <button type="submit" disabled={saving}
                            class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                                   text-white font-semibold px-5 py-2.5 rounded-xl text-sm
                                   transition disabled:opacity-60 whitespace-nowrap">
                        {#if saving}
                            <svg class="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                            </svg>
                        {:else}
                            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                            </svg>
                        {/if}
                        Enregistrer
                    </button>
                </form>
            </div>

        <!-- ONGLET ÉTUDIANTS -->
        {:else if onglet === 'etudiants'}
            <div class="grid grid-cols-1 lg:grid-cols-2 gap-5">

                <!-- Inscrits -->
                <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
                    <div class="px-5 py-4 border-b border-slate-100 flex items-center justify-between">
                        <h3 class="font-semibold text-slate-800 text-sm">Étudiants inscrits</h3>
                        <span class="bg-indigo-100 text-indigo-700 text-xs font-bold px-2.5 py-1 rounded-full">
                            {inscrits.length}
                        </span>
                    </div>

                    {#if inscrits.length === 0}
                        <div class="py-10 text-center text-slate-400 text-sm">
                            <div class="text-3xl mb-2">👨‍🎓</div>
                            Aucun étudiant inscrit
                        </div>
                    {:else}
                        <div class="divide-y divide-slate-100 max-h-96 overflow-y-auto">
                            {#each inscrits as e}
                                <div class="flex items-center justify-between px-4 py-3 hover:bg-slate-50 transition">
                                    <div>
                                        <div class="font-medium text-slate-800 text-sm">{e.nom} {e.prenom}</div>
                                        <div class="text-xs text-slate-400 font-mono">{e.cne}</div>
                                    </div>
                                    <button on:click={() => removeEtudiant(e.id)}
                                            class="inline-flex items-center gap-1 bg-red-50 hover:bg-red-100
                                                   border border-red-200 text-red-600 text-xs font-semibold
                                                   px-2.5 py-1.5 rounded-lg transition shrink-0">
                                        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                                        </svg>
                                        Retirer
                                    </button>
                                </div>
                            {/each}
                        </div>
                    {/if}
                </div>

                <!-- Disponibles à ajouter -->
                <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
                    <div class="px-5 py-4 border-b border-slate-100">
                        <h3 class="font-semibold text-slate-800 text-sm mb-3">Ajouter des étudiants</h3>
                        <div class="relative">
                            <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                          d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"/>
                                </svg>
                            </div>
                            <input type="text" bind:value={searchAdd}
                                   placeholder="Nom, prénom, CNE..."
                                   class="w-full pl-9 pr-4 py-2 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm focus:outline-none focus:ring-2
                                          focus:ring-indigo-500 focus:bg-white transition"/>
                            {#if searchAdd}
                                <button on:click={() => searchAdd = ''}
                                        class="absolute inset-y-0 right-0 pr-3 flex items-center
                                               text-slate-400 hover:text-slate-600">✕</button>
                            {/if}
                        </div>
                    </div>

                    {#if disponibles.length === 0}
                        <div class="py-10 text-center text-slate-400 text-sm">
                            {searchAdd ? `Aucun résultat pour "${searchAdd}"` : 'Tous les étudiants sont inscrits.'}
                        </div>
                    {:else}
                        <div class="divide-y divide-slate-100 max-h-96 overflow-y-auto">
                            {#each disponibles as e}
                                <div class="flex items-center justify-between px-4 py-3 hover:bg-emerald-50/40 transition">
                                    <div>
                                        <div class="font-medium text-slate-800 text-sm">{e.nom} {e.prenom}</div>
                                        <div class="flex items-center gap-2 mt-0.5">
                                            <span class="text-xs text-slate-400 font-mono">{e.cne}</span>
                                            {#if e.anneeUniv?.annee}
                                                <span class="text-xs text-slate-400">· {e.anneeUniv.annee}</span>
                                            {/if}
                                        </div>
                                    </div>
                                    <button on:click={() => addEtudiant(e.id)}
                                            class="inline-flex items-center gap-1 bg-emerald-50 hover:bg-emerald-100
                                                   border border-emerald-200 text-emerald-700 text-xs font-semibold
                                                   px-2.5 py-1.5 rounded-lg transition shrink-0">
                                        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4"/>
                                        </svg>
                                        Ajouter
                                    </button>
                                </div>
                            {/each}
                        </div>
                        <div class="px-5 py-3 bg-slate-50 border-t border-slate-100">
                            <p class="text-xs text-slate-400">
                                {disponibles.length} disponible{disponibles.length > 1 ? 's' : ''}
                            </p>
                        </div>
                    {/if}
                </div>
            </div>
        {/if}
    {/if}
</div>
