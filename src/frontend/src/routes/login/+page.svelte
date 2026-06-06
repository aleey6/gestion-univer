<script>
    import { authApi } from '$lib/api/index.js';
    import { user } from '$lib/stores/auth.js';
    import { goto } from '$app/navigation';
    import { base } from '$app/paths';

    let username = '';
    let password = '';
    let error = '';
    let loading = false;
    let loginForm; // Hna ghadi n7fdo l-formulaire

    async function handleLogin() {
        error = ''; loading = true;
        try {
            const result = await authApi.login(username, password);
            user.set(result);
            const role = result.role?.name;
            if (role === 'ADMIN') goto(`${base}/admin/dashboard`);
            else if (role === 'PROFESSEUR') goto(`${base}/professeur/dashboard`);
            else if (role === 'ETUDIANT') goto(`${base}/etudiant/dashboard`);
        } catch (e) {
            error = 'Identifiants incorrects. Veuillez réessayer.';
        } finally {
            loading = false;
        }
    }

    // Daba hadi kathezzek l formulaire w kat3mr l-user
    function scrollToLogin(role, user) {
        username = user; // Kay3mr lik username nichan
        password = ''; // Password khawi bach t3mrih nti
        
        // Scroll smooth l formulaire
        loginForm.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
</script>

<svelte:head><title>Connexion — Gestion Université</title></svelte:head>

<div class="min-h-screen bg-gray-50">
    <!-- Hero Section -->
    <div class="bg-gradient-to-br from-teal-600 via-blue-700 to-blue-900 text-white relative overflow-hidden">
        <div class="absolute top-10 right-10 w-64 h-64 bg-purple-500/20 rounded-full blur-3xl"></div>
        <div class="absolute bottom-10 left-10 w-80 h-80 bg-cyan-400/20 rounded-full blur-3xl"></div>
        
        <div class="relative max-w-6xl mx-auto px-6 py-16">
            <p class="text-teal-200 text-sm font-semibold mb-4">GESTION UNIVERSITÉ EN CHIFFRES</p>
            <h1 class="text-4xl md:text-5xl font-bold mb-6">Plateforme de gestion<br/>académique moderne</h1>
            
            <div class="flex flex-wrap gap-6">
                <div class="w-32 h-32 bg-purple-500 rounded-full flex-col items-center justify-center shadow-2xl">
                    <span class="text-4xl font-black">17</span><span class="text-sm">Modules</span>
                </div>
                <div class="w-32 h-32 bg-emerald-500 rounded-full flex-col items-center justify-center shadow-2xl">
                    <span class="text-4xl font-black">3000+</span><span class="text-sm">Étudiants</span>
                </div>
            </div>
        </div>
    </div>

    <!-- Cards -->
    <div class="max-w-6xl mx-auto px-6 -mt-12 relative z-10">
        <h2 class="text-2xl font-bold text-gray-800 mb-8">Choisissez votre espace</h2>

        {#if error}
            <div class="flex items-center gap-3 bg-red-50 border-red-200 text-red-700 rounded-xl px-4 py-3 mb-6">
                <svg class="w-5 h-5 text-red-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                {error}
            </div>
        {/if}

        <div class="grid md:grid-cols-3 gap-6 mb-12">
            <!-- Admin Card -->
            <div class="bg-white rounded-2xl p-6 shadow-lg border-2 border-gray-100 hover:border-blue-500 hover:shadow-xl transition cursor-pointer"
                 on:click={() => scrollToLogin('ADMIN', 'admin')}>
                <div class="w-12 h-12 bg-blue-100 rounded-xl flex items-center justify-center mb-4">
                    <svg class="w-6 h-6 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z"/>
                    </svg>
                </div>
                <h3 class="font-bold text-gray-800 mb-2">Espace Administrateur</h3>
                <p class="text-sm text-gray-600 mb-4">Gestion complète de la plateforme</p>
                <div class="w-full bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2.5 rounded-lg text-center">
                    Se connecter
                </div>
            </div>

            <!-- Prof Card -->
            <div class="bg-white rounded-2xl p-6 shadow-lg border-2 border-gray-100 hover:border-emerald-500 hover:shadow-xl transition cursor-pointer"
                 on:click={() => scrollToLogin('PROFESSEUR', 'prof1')}>
                <div class="w-12 h-12 bg-emerald-100 rounded-xl flex items-center justify-center mb-4">
                    <svg class="w-6 h-6 text-emerald-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.746 0 3.332.477 4.5 1.253v13C19.832 18.477 18.246 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
                    </svg>
                </div>
                <h3 class="font-bold text-gray-800 mb-2">Espace Professeur</h3>
                <p class="text-sm text-gray-600 mb-4">Saisie des notes et gestion des cours</p>
                <div class="w-full bg-emerald-600 hover:bg-emerald-700 text-white font-semibold py-2.5 rounded-lg text-center">
                    Se connecter
                </div>
            </div>

            <!-- Etudiant Card -->
            <div class="bg-white rounded-2xl p-6 shadow-lg border-2 border-gray-100 hover:border-purple-500 hover:shadow-xl transition cursor-pointer"
                 on:click={() => scrollToLogin('ETUDIANT', 'etudiant1')}>
                <div class="w-12 h-12 bg-purple-100 rounded-xl flex items-center justify-center mb-4">
                    <svg class="w-6 h-6 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                    </svg>
                </div>
                <h3 class="font-bold text-gray-800 mb-2">Espace Étudiant</h3>
                <p class="text-sm text-gray-600 mb-4">Consultation des notes et emploi du temps</p>
                <div class="w-full bg-purple-600 hover:bg-purple-700 text-white font-semibold py-2.5 rounded-lg text-center">
                    Se connecter
                </div>
            </div>
        </div>

        <!-- Formulaire - Zdt bind:this bach n9dro nscrolli lih -->
        <div bind:this={loginForm} class="bg-white rounded-2xl p-8 shadow-xl max-w-md mx-auto mb-16 scroll-mt-8">
            <h3 class="text-xl font-bold text-gray-800 mb-6 text-center">Connexion</h3>
            
            <form on:submit|preventDefault={handleLogin} class="space-y-4">
                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Nom d'utilisateur</label>
                    <input type="text" bind:value={username} required autofocus
                           class="w-full px-4 py-3 border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500"/>
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-2">Mot de passe</label>
                    <input type="password" bind:value={password} required
                           class="w-full px-4 py-3 border-gray-300 rounded-xl focus:ring-2 focus:ring-blue-500"/>
                </div>

                <button type="submit" disabled={loading}
                        class="w-full bg-gradient-to-r from-blue-600 to-teal-600 hover:from-blue-700 hover:to-teal-700 text-white font-bold py-3.5 rounded-xl shadow-lg transition disabled:opacity-50">
                    {#if loading} Connexion... {:else} Accéder à mon espace {/if}
                </button>
            </form>
        </div>
    </div>

    <footer class="text-center text-gray-400 text-sm py-6">Gestion Université © 2025</footer>
</div>