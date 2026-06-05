<script>
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { anneesApi } from '$lib/api/index.js';

    const fields = [
        { key: 'annee', label: 'Année universitaire', type: 'text',
          required: true, placeholder: 'ex: 2024-2025' }
    ];

    async function handleSubmit(data) {
        await anneesApi.create(data);
        goto('/admin/annees');
    }
</script>

<FormPage
    title="➕ Ajouter une année universitaire"
    backHref="/admin/annees"
    {fields}
    onSubmit={handleSubmit}
/>
