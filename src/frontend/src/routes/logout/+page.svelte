<script>
    import { onMount } from 'svelte';
    import { user } from '$lib/stores/auth.js';
    import { authApi } from '$lib/api/index.js';
    import { goto } from '$app/navigation';

    onMount(async () => {
        try { await authApi.logout(); } catch(e) {}
        user.set(null);
        goto('/login');
    });
</script>

<div class="min-h-screen bg-slate-100 flex items-center justify-center">
    <p class="text-slate-500">Déconnexion en cours...</p>
</div>
