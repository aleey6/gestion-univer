<script>
    import { authApi } from '$lib/api/index.js';
    import { user }    from '$lib/stores/auth.js';
    import { goto }    from '$app/navigation';
    import { base }    from '$app/paths';

    let username = '';
    let password = '';
    let error    = '';
    let loading  = false;

    async function handleLogin() {
        error = ''; loading = true;
        try {
            const result = await authApi.login(username, password);
            user.set(result);
            const role = result.role?.name;
            if      (role === 'ADMIN')      goto(`${base}/admin/dashboard`);
            else if (role === 'PROFESSEUR') goto(`${base}/professeur/dashboard`);
            else if (role === 'ETUDIANT')   goto(`${base}/etudiant/dashboard`);
        } catch (e) {
            error = 'Identifiants incorrects. Veuillez réessayer.';
        } finally {
            loading = false;
        }
    }
</script>

<svelte:head><title>Connexion — Gestion Université</title></svelte:head>

<div class="min-h-screen bg-gradient-to-br from-indigo-950 via-indigo-900 to-indigo-800
            flex items-center justify-center p-4">

    <!-- Décorations background -->
    <div class="absolute inset-0 overflow-hidden pointer-events-none">
        <div class="absolute -top-40 -right-40 w-96 h-96 bg-indigo-600/20 rounded-full blur-3xl"></div>
        <div class="absolute -bottom-40 -left-40 w-96 h-96 bg-purple-600/20 rounded-full blur-3xl"></div>
    </div>

    <div class="relative w-full max-w-md">

        <!-- Card principale -->
        <div class="bg-white rounded-3xl shadow-2xl overflow-hidden">

            <!-- Header coloré -->
            <div class="bg-gradient-to-r from-indigo-600 to-indigo-700 px-8 py-8 text-center">
                <div class="w-16 h-16 bg-white/20 rounded-2xl flex items-center justify-center
                            text-4xl mx-auto mb-4 backdrop-blur-sm">
                    🎓
                </div>
                <h1 class="text-2xl font-bold text-white">Gestion Université</h1>
                <p class="text-indigo-200 text-sm mt-1">Plateforme de gestion académique</p>
            </div>

            <!-- Formulaire -->
            <div class="px-8 py-7">
                <h2 class="text-lg font-semibold text-slate-800 mb-5">Connexion à votre espace</h2>

                {#if error}
                    <div class="flex items-center gap-3 bg-red-50 border border-red-200
                                text-red-700 rounded-xl px-4 py-3 mb-5 text-sm">
                        <svg class="w-5 h-5 text-red-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                  d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                        </svg>
                        {error}
                    </div>
                {/if}

                <form on:submit|preventDefault={handleLogin} class="space-y-4">

                    <div>
                        <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                            Nom d'utilisateur
                        </label>
                        <div class="relative">
                            <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none">
                                <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                          d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                                </svg>
                            </div>
                            <input type="text" bind:value={username} required autofocus
                                   placeholder="Entrez votre identifiant"
                                   class="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm text-slate-800 placeholder-slate-400
                                          focus:outline-none focus:ring-2 focus:ring-indigo-500
                                          focus:border-transparent focus:bg-white transition"/>
                        </div>
                    </div>

                    <div>
                        <label class="block text-xs font-semibold text-slate-500 uppercase tracking-wide mb-1.5">
                            Mot de passe
                        </label>
                        <div class="relative">
                            <div class="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none">
                                <svg class="w-4 h-4 text-slate-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                          d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"/>
                                </svg>
                            </div>
                            <input type="password" bind:value={password} required
                                   placeholder="Entrez votre mot de passe"
                                   class="w-full pl-10 pr-4 py-3 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm text-slate-800 placeholder-slate-400
                                          focus:outline-none focus:ring-2 focus:ring-indigo-500
                                          focus:border-transparent focus:bg-white transition"/>
                        </div>
                    </div>

                    <button type="submit" disabled={loading}
                            class="w-full flex items-center justify-center gap-2
                                   bg-indigo-600 hover:bg-indigo-700 active:bg-indigo-800
                                   text-white font-semibold py-3 rounded-xl
                                   shadow-lg shadow-indigo-200 hover:shadow-indigo-300
                                   transition-all duration-200 disabled:opacity-60
                                   disabled:cursor-not-allowed mt-2">
                        {#if loading}
                            <svg class="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                            </svg>
                            Connexion en cours...
                        {:else}
                            Se connecter
                            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6"/>
                            </svg>
                        {/if}
                    </button>
                </form>

                <!-- Comptes de test -->
                <div class="mt-6 pt-5 border-t border-slate-100">
                    <p class="text-xs text-slate-400 text-center mb-3">Comptes de démonstration</p>
                    <div class="grid grid-cols-3 gap-2">
                        {#each [
                            { role: 'Admin',      user: 'admin',     pass: 'admin123',    color: 'indigo' },
                            { role: 'Professeur', user: 'prof1',     pass: 'prof123',     color: 'emerald' },
                            { role: 'Étudiant',   user: 'etudiant1', pass: 'etudiant123', color: 'sky' },
                        ] as demo}
                            <button
                                on:click={() => { username = demo.user; password = demo.pass; }}
                                class="text-xs py-2 px-2 rounded-lg border transition text-center
                                       {demo.color === 'indigo'  ? 'border-indigo-200  bg-indigo-50  text-indigo-700  hover:bg-indigo-100'  : ''}
                                       {demo.color === 'emerald' ? 'border-emerald-200 bg-emerald-50 text-emerald-700 hover:bg-emerald-100' : ''}
                                       {demo.color === 'sky'     ? 'border-sky-200     bg-sky-50     text-sky-700     hover:bg-sky-100'     : ''}">
                                <div class="font-semibold">{demo.role}</div>
                                <div class="opacity-60">{demo.user}</div>
                            </button>
                        {/each}
                    </div>
                </div>
            </div>
        </div>

        <p class="text-center text-indigo-300/60 text-xs mt-6">
            Gestion Université © 2025
        </p>
    </div>
</div>
