<script>
    import { isLoggedIn, userRole } from '$lib/stores/auth.js';
    import { goto } from '$app/navigation';
    import { onMount } from 'svelte';

    onMount(() => {
        if (!$isLoggedIn) { goto('/login'); return; }
        const role = $userRole;
        if      (role === 'ADMIN')      goto('/admin/dashboard');
        else if (role === 'PROFESSEUR') goto('/professeur/dashboard');
        else if (role === 'ETUDIANT')   goto('/etudiant/dashboard');
        else goto('/login');
    });
</script>
