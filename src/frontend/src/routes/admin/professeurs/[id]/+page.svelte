<script>
    import { onMount } from 'svelte';
    import { page } from '$app/stores';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { professeursApi } from '$lib/api/index.js';

    let initial = {};
    let loading = true;

    const fields = [
        { key: 'nom',        label: 'Nom',       type: 'text', required: true },
        { key: 'prenom',     label: 'Prénom',     type: 'text', required: true },
        { key: 'specialite', label: 'Spécialité', type: 'text', required: true },
    ];

    onMount(async () => {
        const p = await professeursApi.findById($page.params.id);
        initial = { nom: p.nom, prenom: p.prenom, specialite: p.specialite };
        loading = false;
    });

    async function handleSubmit(data) {
        await professeursApi.update($page.params.id, data);
        goto('/admin/professeurs');
    }
</script>

{#if !loading}
<FormPage title="✏️ Modifier le professeur" backHref="/admin/professeurs" {fields} {initial} onSubmit={handleSubmit} />
{/if}
