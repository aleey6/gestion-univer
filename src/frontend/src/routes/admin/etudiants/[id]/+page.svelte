<script>
    import { onMount } from 'svelte';
    import { page } from '$app/stores';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { etudiantsApi, filieresApi, anneesApi } from '$lib/api/index.js';

    let fields   = [];
    let initial  = {};
    let loading  = true;

    onMount(async () => {
        const id = $page.params.id;
        const [etudiant, filieres, annees] = await Promise.all([
            etudiantsApi.findById(id),
            filieresApi.findAll(),
            anneesApi.findAll()
        ]);
        initial = {
            nom:       etudiant.nom,
            prenom:    etudiant.prenom,
            cne:       etudiant.cne,
            filiereId: etudiant.filiere?.id ?? '',
            anneeId:   etudiant.anneeUniv?.id ?? '',
        };
        fields = [
            { key: 'nom',       label: 'Nom',         type: 'text',   required: true },
            { key: 'prenom',    label: 'Prénom',       type: 'text',   required: true },
            { key: 'cne',       label: 'CNE',          type: 'text',   required: true },
            { key: 'filiereId', label: 'Filière',      type: 'select', required: false,
              options: filieres.map(f => ({ value: f.id, label: f.nom })) },
            { key: 'anneeId',   label: 'Année Univ.',  type: 'select', required: false,
              options: annees.map(a => ({ value: a.id, label: a.annee })) },
        ];
        loading = false;
    });

    async function handleSubmit(data) {
        const id = $page.params.id;
        await etudiantsApi.update(id, {
            nom:       data.nom,
            prenom:    data.prenom,
            cne:       data.cne,
            filiere:   data.filiereId ? { id: data.filiereId } : null,
            anneeUniv: data.anneeId   ? { id: data.anneeId }   : null,
        });
        goto('/admin/etudiants');
    }
</script>

{#if !loading}
<FormPage
    title="✏️ Modifier l'étudiant"
    backHref="/admin/etudiants"
    {fields}
    {initial}
    onSubmit={handleSubmit}
/>
{:else}
<div class="flex items-center justify-center min-h-screen">
    <p class="text-slate-400">Chargement...</p>
</div>
{/if}
