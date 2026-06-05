<script>
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { typesApi } from '$lib/api/index.js';

    const fields = [
        { key: 'nom',         label: 'Nom du type',   type: 'text', required: true,
          placeholder: 'ex: CM, TD, TP, Examen...' },
        { key: 'description', label: 'Description',   type: 'text', required: false,
          placeholder: 'ex: Cours Magistral — enseignement théorique' },
    ];

    async function handleSubmit(data) {
        await typesApi.create(data);
        goto('/admin/types');
    }
</script>

<FormPage
    title="➕ Ajouter un type de séance"
    backHref="/admin/types"
    {fields}
    onSubmit={handleSubmit}
/>
