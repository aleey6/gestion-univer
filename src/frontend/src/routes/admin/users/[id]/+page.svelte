<script>
    import { onMount }  from 'svelte';
    import { page }     from '$app/stores';
    import { goto }     from '$app/navigation';
    import { usersApi, etudiantsApi, professeursApi } from '$lib/api/index.js';

    const userId = $page.params.id;

    let username    = '';
    let email       = '';
    let roleName    = '';
    let profilId    = '';
    let loading     = false;
    let loadingData = true;
    let error       = '';

    // Données profil actuellement lié
    let currentProfil = null;

    let etudiants   = [];
    let professeurs = [];

    onMount(async () => {
        try {
            const [u, ets, profs] = await Promise.all([
                usersApi.findById(userId),
                etudiantsApi.findAll(),
                professeursApi.findAll(),
            ]);
            // Pré-remplir les champs
            username  = u.username;
            email     = u.email;
            roleName  = u.role?.name ?? '';
            etudiants   = ets;
            professeurs = profs;

            // Détecter le profil lié actuel
            if (u.etudiant)   { currentProfil = u.etudiant;   profilId = u.etudiant.id;   }
            if (u.professeur) { currentProfil = u.professeur; profilId = u.professeur.id; }
        } catch(e) {
            error = e.message;
        } finally {
            loadingData = false;
        }
    });

    // Options profil selon rôle
    $: profilOptions = roleName === 'ETUDIANT'
        ? etudiants.map(e => ({ value: e.id, label: e.nom + ' ' + e.prenom + ' — ' + e.cne }))
        : roleName === 'PROFESSEUR'
            ? professeurs.map(p => ({ value: p.id, label: p.nom + ' ' + p.prenom + ' — ' + p.specialite }))
            : [];

    $: showProfil = roleName === 'ETUDIANT' || roleName === 'PROFESSEUR';

    async function handleSubmit() {
        if (!username || !email || !roleName) {
            error = 'Tous les champs obligatoires doivent être remplis.';
            return;
        }
        loading = true; error = '';
        try {
            await usersApi.update(userId, {
                username,
                email,
                roleName,
                profilId: profilId ? parseInt(profilId) : null,
            });
            goto('/admin/users');
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    }
</script>

<svelte:head><title>Modifier le compte</title></svelte:head>

<div class="max-w-2xl mx-auto px-6 py-8">

    <!-- Breadcrumb -->
    <div class="flex items-center gap-2 text-sm mb-6">
        <a href="/admin/users"
           class="flex items-center gap-1.5 text-indigo-600 hover:text-indigo-800 font-medium transition">
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
            </svg>
            Retour
        </a>
        <span class="text-slate-300">/</span>
        <span class="text-slate-500">Modifier le compte</span>
    </div>

    <h2 class="text-2xl font-bold text-slate-800 mb-6">✏️ Modifier le compte utilisateur</h2>

    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                    rounded-xl px-4 py-3 mb-5 text-sm justify-between">
            <span>❌ {error}</span>
            <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    {#if loadingData}
        <div class="flex items-center gap-3 text-slate-400 py-8">
            <svg class="animate-spin w-5 h-5 text-indigo-500" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
            </svg>
            Chargement...
        </div>
    {:else}
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-7">
            <form on:submit|preventDefault={handleSubmit} class="space-y-5">

                <!-- Username -->
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2">
                        Nom d'utilisateur <span class="text-red-500">*</span>
                    </label>
                    <input type="text" bind:value={username} required
                           class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                  text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500
                                  focus:bg-white transition"/>
                </div>

                <!-- Email -->
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2">
                        Email <span class="text-red-500">*</span>
                    </label>
                    <input type="email" bind:value={email} required
                           class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                  text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500
                                  focus:bg-white transition"/>
                </div>

                <!-- Rôle -->
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2">
                        Rôle <span class="text-red-500">*</span>
                    </label>
                    <div class="grid grid-cols-3 gap-3">
                        {#each [
                            { value: 'ADMIN',      icon: '🔑', label: 'Admin',      color: 'indigo'  },
                            { value: 'PROFESSEUR', icon: '👨‍🏫', label: 'Professeur', color: 'emerald' },
                            { value: 'ETUDIANT',   icon: '👨‍🎓', label: 'Étudiant',   color: 'sky'     },
                        ] as role}
                            <label class="cursor-pointer">
                                <input type="radio" bind:group={roleName} value={role.value} class="sr-only"/>
                                <div class="border-2 rounded-xl p-3 text-center transition-all duration-150
                                            {roleName === role.value
                                                ? role.color === 'indigo'  ? 'border-indigo-500 bg-indigo-50'
                                                : role.color === 'emerald' ? 'border-emerald-500 bg-emerald-50'
                                                : 'border-sky-500 bg-sky-50'
                                                : 'border-slate-200 hover:border-slate-300'}">
                                    <div class="text-2xl mb-1">{role.icon}</div>
                                    <div class="text-xs font-semibold text-slate-700">{role.label}</div>
                                </div>
                            </label>
                        {/each}
                    </div>
                </div>

                <!-- Lier profil -->
                {#if showProfil}
                    <div class="bg-slate-50 border border-slate-200 rounded-xl p-4">
                        <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-2">
                            Lier au profil {roleName === 'ETUDIANT' ? 'Étudiant' : 'Professeur'}
                            <span class="text-slate-300 font-normal normal-case ml-1">(optionnel)</span>
                        </label>

                        <!-- Profil actuellement lié -->
                        {#if currentProfil}
                            <div class="flex items-center gap-2 mb-3 text-xs text-emerald-700
                                        bg-emerald-50 border border-emerald-200 rounded-lg px-3 py-2">
                                <svg class="w-4 h-4 text-emerald-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                                </svg>
                                Actuellement lié à :
                                <strong>{currentProfil.nom} {currentProfil.prenom}</strong>
                            </div>
                        {/if}

                        {#if profilOptions.length === 0}
                            <p class="text-amber-600 text-xs">
                                ⚠️ Aucun profil disponible pour ce rôle.
                            </p>
                        {:else}
                            <select bind:value={profilId}
                                    class="w-full px-4 py-2.5 bg-white border border-slate-200 rounded-xl
                                           text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 transition">
                                <option value="">— Ne pas lier / Délier —</option>
                                {#each profilOptions as opt}
                                    <option value={opt.value}>{opt.label}</option>
                                {/each}
                            </select>
                        {/if}
                    </div>
                {/if}

                <!-- Reset mot de passe -->
                <div class="bg-amber-50 border border-amber-200 rounded-xl p-4">
                    <p class="text-xs text-amber-700 font-medium mb-1">🔑 Mot de passe</p>
                    <p class="text-xs text-slate-500">
                        Le mot de passe n'est pas modifiable ici.
                        Utilisez la page <strong>Profil</strong> pour le changer.
                    </p>
                </div>

                <!-- Boutons -->
                <div class="flex gap-3 pt-3 border-t border-slate-100">
                    <button type="submit" disabled={loading || !roleName}
                            class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                                   text-white font-semibold px-6 py-2.5 rounded-xl text-sm
                                   shadow-sm transition-all disabled:opacity-60">
                        {#if loading}
                            <svg class="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                            </svg>
                            Enregistrement...
                        {:else}
                            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                            </svg>
                            Enregistrer les modifications
                        {/if}
                    </button>
                    <a href="/admin/users"
                       class="inline-flex items-center gap-2 bg-slate-100 hover:bg-slate-200
                              text-slate-600 font-semibold px-6 py-2.5 rounded-xl text-sm transition">
                        Annuler
                    </a>
                </div>
            </form>
        </div>
    {/if}
</div>
