<script>
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { filieresApi } from '$lib/api/index.js';

    const fields = [{ key: 'nom', label: 'Nom de la filière', type: 'text', required: true, placeholder: 'ex: Génie Informatique' }];

    async function handleSubmit(data) {
        await filieresApi.create(data);
        goto('/admin/filieres');
    }
</script>
<FormPage title="➕ Ajouter une filière" backHref="/admin/filieres" {fields} onSubmit={handleSubmit} />
