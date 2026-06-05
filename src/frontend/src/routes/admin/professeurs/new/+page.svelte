<script>
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { professeursApi } from '$lib/api/index.js';

    const fields = [
        { key: 'nom',       label: 'Nom',        type: 'text', required: true },
        { key: 'prenom',    label: 'Prénom',      type: 'text', required: true },
        { key: 'specialite',label: 'Spécialité',  type: 'text', required: true, placeholder: 'ex: Informatique' },
    ];

    async function handleSubmit(data) {
        await professeursApi.create(data);
        goto('/admin/professeurs');
    }
</script>

<FormPage title="➕ Ajouter un professeur" backHref="/admin/professeurs" {fields} onSubmit={handleSubmit} />
