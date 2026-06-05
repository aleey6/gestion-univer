<script>
    import { onMount } from 'svelte';
    import { page }    from '$app/stores';
    import { goto }    from '$app/navigation';
    import FormPage    from '$lib/components/FormPage.svelte';
    import { typesApi } from '$lib/api/index.js';

    let initial = {};
    let loading = true;

    const fields = [
        { key: 'nom',         label: 'Nom du type',  type: 'text', required: true },
        { key: 'description', label: 'Description',  type: 'text', required: false,
          placeholder: 'ex: Cours Magistral — enseignement théorique' },
    ];

    onMount(async () => {
        const t = await typesApi.findById($page.params.id);
        initial = { nom: t.nom, description: t.description ?? '' };
        loading = false;
    });

    async function handleSubmit(data) {
        await typesApi.update($page.params.id, data);
        goto('/admin/types');
    }
</script>

{#if !loading}
<FormPage
    title="✏️ Modifier le type"
    backHref="/admin/types"
    {fields}
    {initial}
    onSubmit={handleSubmit}
/>
{/if}
