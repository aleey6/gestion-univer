<script>
    import '../app.css';
    import Navbar from '$lib/components/Navbar.svelte';
    import { isLoggedIn, user } from '$lib/stores/auth.js';
    import { page } from '$app/stores';
    import { goto } from '$app/navigation';
    import { onMount } from 'svelte';
    import { authApi } from '$lib/api/index.js';

    const PUBLIC_ROUTES = ['/login', '/logout'];

    // La navbar ne s'affiche PAS sur les routes publiques
    $: isPublicRoute = PUBLIC_ROUTES.some(r => $page.url.pathname.startsWith(r));
    $: showNavbar    = $isLoggedIn && !isPublicRoute;

    onMount(async () => {
        const path = $page.url.pathname;

        // Vérifier que la session serveur est toujours valide
        if ($isLoggedIn) {
            try {
                const me = await authApi.me();
                if (!me) {
                    // Session expirée côté serveur → vider le store
                    user.set(null);
                    if (!PUBLIC_ROUTES.includes(path)) goto('/login');
                }
            } catch (e) {
                // 401 → session invalide
                user.set(null);
                if (!PUBLIC_ROUTES.includes(path)) goto('/login');
            }
        } else {
            // Pas connecté → redirect si route protégée
            if (!PUBLIC_ROUTES.some(r => path.startsWith(r))) {
                goto('/login');
            }
        }
    });
</script>

<!--{#if showNavbar}
    <Navbar />
{/if}-->

<main class="bg-slate-100 min-h-screen">
    <slot />
</main>
