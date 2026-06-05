<script>
    import { onMount }       from 'svelte';
    import { user, userRole } from '$lib/stores/auth.js';
    import { profilApi }     from '$lib/api/index.js';

    let username = '';
    let email    = '';
    let nom      = '';
    let prenom   = '';
    let success  = '';
    let error    = '';

    let ancienMdp  = '';
    let nouveauMdp = '';
    let confirmMdp = '';
    let mdpSuccess = '';
    let mdpError   = '';

    // Pré-remplir depuis le store
    $: {
        username = $user?.username ?? '';
        email    = $user?.email    ?? '';
        // Nom/prénom depuis le profil lié
        const profil = $user?.professeur ?? $user?.etudiant ?? null;
        nom    = profil?.nom    ?? '';
        prenom = profil?.prenom ?? '';
    }

    async function updateProfil() {
        success = ''; error = '';
        try {
            await profilApi.update({ username, email });
            user.update(u => ({ ...u, username, email }));
            success = 'Profil mis à jour avec succès.';
            setTimeout(() => success = '', 4000);
        } catch(e) { error = e.message; }
    }

    async function changePassword() {
        mdpSuccess = ''; mdpError = '';
        if (nouveauMdp !== confirmMdp) { mdpError = 'Les mots de passe ne correspondent pas.'; return; }
        if (nouveauMdp.length < 6)    { mdpError = 'Minimum 6 caractères.'; return; }
        try {
            await profilApi.changePassword({ ancienMdp, nouveauMdp });
            mdpSuccess = 'Mot de passe changé avec succès.';
            setTimeout(() => mdpSuccess = '', 4000);
            ancienMdp = nouveauMdp = confirmMdp = '';
        } catch(e) { mdpError = e.message; }
    }

    const roleIcons  = { ADMIN: '🔑', PROFESSEUR: '👨‍🏫', ETUDIANT: '👨‍🎓' };
    const roleColors = {
        ADMIN:      'bg-indigo-100 text-indigo-700',
        PROFESSEUR: 'bg-emerald-100 text-emerald-700',
        ETUDIANT:   'bg-sky-100 text-sky-700'
    };
    const roleLabels = { ADMIN: 'Administrateur', PROFESSEUR: 'Professeur', ETUDIANT: 'Étudiant' };
</script>

<svelte:head><title>Mon Profil</title></svelte:head>

<div class="max-w-3xl mx-auto px-6 py-8">

    <!-- Avatar + infos résumé -->
    <div class="bg-gradient-to-r
                {$userRole === 'ADMIN'      ? 'from-indigo-700 to-indigo-600'   :
                 $userRole === 'PROFESSEUR' ? 'from-emerald-700 to-emerald-600' :
                                              'from-sky-700 to-sky-600'}
                rounded-2xl px-7 py-6 mb-6 text-white">
        <div class="flex items-center gap-5">
            <div class="w-16 h-16 rounded-2xl bg-white/20 flex items-center
                        justify-center text-4xl shrink-0">
                {roleIcons[$userRole] ?? '👤'}
            </div>
            <div>
                {#if nom || prenom}
                    <h2 class="text-xl font-bold">{nom} {prenom}</h2>
                    <p class="text-white/70 text-sm">@{$user?.username}</p>
                {:else}
                    <h2 class="text-xl font-bold">@{$user?.username}</h2>
                {/if}
                <div class="flex items-center gap-2 mt-1.5">
                    <span class="bg-white/20 text-white text-xs font-semibold
                                 px-2.5 py-1 rounded-full">
                        {roleLabels[$userRole] ?? $userRole}
                    </span>
                    <span class="text-white/60 text-xs">{$user?.email}</span>
                </div>
            </div>
        </div>
    </div>

    <!-- Informations du compte -->
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 mb-5">
        <h3 class="font-semibold text-slate-800 mb-4 flex items-center gap-2">
            <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
            </svg>
            Informations du compte
        </h3>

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

        <!-- Nom/Prénom si profil lié (lecture seule) -->
        {#if nom || prenom}
            <div class="grid grid-cols-2 gap-4 mb-4">
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                        Nom
                    </label>
                    <div class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                text-sm text-slate-700 font-medium">
                        {nom}
                    </div>
                </div>
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                        Prénom
                    </label>
                    <div class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                text-sm text-slate-700 font-medium">
                        {prenom}
                    </div>
                </div>
            </div>
            <p class="text-xs text-slate-400 mb-4 flex items-center gap-1">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                Le nom et prénom sont gérés par l'administrateur.
            </p>
        {/if}

        <form on:submit|preventDefault={updateProfil} class="space-y-4">
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                        Nom d'utilisateur <span class="text-red-500">*</span>
                    </label>
                    <input type="text" bind:value={username} required
                           class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                  text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500
                                  focus:bg-white transition"/>
                </div>
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                        Email <span class="text-red-500">*</span>
                    </label>
                    <input type="email" bind:value={email} required
                           class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                  text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500
                                  focus:bg-white transition"/>
                </div>
            </div>
            <button type="submit"
                    class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                           text-white font-semibold px-6 py-2.5 rounded-xl text-sm transition">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                </svg>
                Mettre à jour
            </button>
        </form>
    </div>

    <!-- Changement mot de passe -->
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6">
        <h3 class="font-semibold text-slate-800 mb-4 flex items-center gap-2">
            <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"/>
            </svg>
            Changer le mot de passe
        </h3>

        {#if mdpSuccess}
            <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200
                        text-emerald-800 rounded-xl px-4 py-3 mb-4 text-sm">
                <svg class="w-4 h-4 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                </svg>
                {mdpSuccess}
            </div>
        {/if}
        {#if mdpError}
            <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                        rounded-xl px-4 py-3 mb-4 text-sm justify-between">
                <span>❌ {mdpError}</span>
                <button on:click={() => mdpError = ''}>✕</button>
            </div>
        {/if}

        <form on:submit|preventDefault={changePassword} class="space-y-4">
            <div>
                <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                    Ancien mot de passe <span class="text-red-500">*</span>
                </label>
                <input type="password" bind:value={ancienMdp} required
                       class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                              text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500
                              focus:bg-white transition"/>
            </div>
            <div class="grid grid-cols-2 gap-4">
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                        Nouveau mot de passe <span class="text-red-500">*</span>
                    </label>
                    <input type="password" bind:value={nouveauMdp} required minlength="6"
                           class="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl
                                  text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500
                                  focus:bg-white transition"/>
                </div>
                <div>
                    <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                        Confirmer <span class="text-red-500">*</span>
                    </label>
                    <input type="password" bind:value={confirmMdp} required
                           class="w-full px-4 py-3 bg-slate-50 rounded-xl text-sm
                                  focus:outline-none focus:ring-2 transition
                                  {confirmMdp && nouveauMdp !== confirmMdp
                                      ? 'border-2 border-red-400 focus:ring-red-400'
                                      : 'border border-slate-200 focus:ring-indigo-500 focus:bg-white'}"/>
                    {#if confirmMdp && nouveauMdp !== confirmMdp}
                        <p class="text-xs text-red-500 mt-1">Ne correspond pas</p>
                    {/if}
                </div>
            </div>
            <button type="submit"
                    class="inline-flex items-center gap-2 bg-slate-700 hover:bg-slate-800
                           text-white font-semibold px-6 py-2.5 rounded-xl text-sm transition">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M15 7a2 2 0 012 2m4 0a6 6 0 01-7.743 5.743L11 17H9v2H7v2H4a1 1 0 01-1-1v-2.586a1 1 0 01.293-.707l5.964-5.964A6 6 0 1121 9z"/>
                </svg>
                Changer le mot de passe
            </button>
        </form>
    </div>
</div>
