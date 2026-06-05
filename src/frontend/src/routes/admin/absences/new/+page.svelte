<script>
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { absencesApi, etudiantsApi, seancesApi } from '$lib/api/index.js';

    let fields = [];

    onMount(async () => {
        const [etudiants, seances] = await Promise.all([
            etudiantsApi.findAll(),
            seancesApi.findAll()
        ]);
        fields = [
            { key: 'date',       label: 'Date',      type: 'date',   required: true },
            { key: 'etudiantId', label: 'Étudiant',  type: 'select', required: true,
              options: etudiants.map(e => ({ value: e.id, label: e.nom + ' ' + e.prenom + ' (' + e.cne + ')' })) },
            { key: 'seanceId',   label: 'Séance',    type: 'select', required: true,
              options: seances.map(s => ({ value: s.id, label: s.dateSeance + (s.cours?.module ? ' — ' + s.cours.module.nom : '') })) },
        ];
    });

    async function handleSubmit(data) {
        await absencesApi.create({
            date:     data.date,
            etudiant: { id: data.etudiantId },
            seance:   { id: data.seanceId },
        });
        goto('/admin/absences');
    }
</script>

<FormPage title="➕ Ajouter une absence" backHref="/admin/absences" {fields} onSubmit={handleSubmit} />
