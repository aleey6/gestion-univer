<script>
    import { onMount } from 'svelte';
    import { page } from '$app/stores';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { absencesApi, etudiantsApi, seancesApi } from '$lib/api/index.js';

    let fields  = [];
    let initial = {};
    let loading = true;

    onMount(async () => {
        const [absence, etudiants, seances] = await Promise.all([
            absencesApi.findById($page.params.id),
            etudiantsApi.findAll(),
            seancesApi.findAll()
        ]);
        initial = {
            date:       absence.date,
            etudiantId: absence.etudiant?.id ?? '',
            seanceId:   absence.seance?.id   ?? '',
        };
        fields = [
            { key: 'date',       label: 'Date',     type: 'date',   required: true },
            { key: 'etudiantId', label: 'Étudiant', type: 'select', required: true,
              options: etudiants.map(e => ({ value: e.id, label: e.nom + ' ' + e.prenom + ' (' + e.cne + ')' })) },
            { key: 'seanceId',   label: 'Séance',   type: 'select', required: true,
              options: seances.map(s => ({ value: s.id, label: s.dateSeance + (s.cours?.module ? ' — ' + s.cours.module.nom : '') })) },
        ];
        loading = false;
    });

    async function handleSubmit(data) {
        await absencesApi.update($page.params.id, {
            date:     data.date,
            etudiant: { id: data.etudiantId },
            seance:   { id: data.seanceId },
        });
        goto('/admin/absences');
    }
</script>

{#if !loading}
<FormPage title="✏️ Modifier l'absence" backHref="/admin/absences" {fields} {initial} onSubmit={handleSubmit} />
{/if}
