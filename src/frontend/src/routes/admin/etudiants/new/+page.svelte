<script>
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { etudiantsApi, filieresApi, anneesApi } from '$lib/api/index.js';

    let fields = [];

    onMount(async () => {
        const [filieres, annees] = await Promise.all([
            filieresApi.findAll(),
            anneesApi.findAll()
        ]);
        fields = [
            { key: 'nom',       label: 'Nom',      type: 'text',   required: true },
            { key: 'prenom',    label: 'Prénom',    type: 'text',   required: true },
            { key: 'cne',       label: 'CNE',       type: 'text',   required: true, placeholder: 'ex: G140001234' },
            { key: 'filiereId', label: 'Filière',   type: 'select', required: false,
              options: filieres.map(f => ({ value: f.id, label: f.nom })) },
            { key: 'anneeId',   label: 'Année Univ.', type: 'select', required: false,
              options: annees.map(a => ({ value: a.id, label: a.annee })) },
        ];
    });

    async function handleSubmit(data) {
        await etudiantsApi.create({
            nom:       data.nom,
            prenom:    data.prenom,
            cne:       data.cne,
            filiere:   data.filiereId ? { id: data.filiereId } : null,
            anneeUniv: data.anneeId   ? { id: data.anneeId }   : null,
        });
        goto('/admin/etudiants');
    }
</script>

<FormPage
    title="➕ Ajouter un étudiant"
    backHref="/admin/etudiants"
    {fields}
    onSubmit={handleSubmit}
/>
