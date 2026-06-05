<script>
    import { onMount } from 'svelte';
    import { page } from '$app/stores';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { anneesApi } from '$lib/api/index.js';

    let initial = {};
    let loading = true;

    const fields = [
        { key: 'annee', label: 'Année universitaire', type: 'text',
          required: true, placeholder: 'ex: 2024-2025' }
    ];

    onMount(async () => {
        const a = await anneesApi.findById($page.params.id);
        initial = { annee: a.annee };
        loading = false;
    });

    async function handleSubmit(data) {
        await anneesApi.update($page.params.id, data);
        goto('/admin/annees');
    }
</script>

{#if !loading}
<FormPage
    title="✏️ Modifier l'année universitaire"
    backHref="/admin/annees"
    {fields}
    {initial}
    onSubmit={handleSubmit}
/>
{/if}
