<script>
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { seancesApi, professeursApi, coursApi, typesApi } from '$lib/api/index.js';

    let fields = [];

    onMount(async () => {
        const [profs, cours, types] = await Promise.all([
            professeursApi.findAll(),
            coursApi.findAll(),
            typesApi.findAll()
        ]);
        fields = [
            { key: 'dateSeance',   label: 'Date',       type: 'date',   required: true },
            { key: 'professeurId', label: 'Professeur', type: 'select', required: false,
              options: profs.map(p => ({ value: p.id, label: p.nom + ' ' + p.prenom })) },
            { key: 'coursId',      label: 'Cours',      type: 'select', required: false,
              options: cours.map(c => ({ value: c.id, label: c.titre + (c.module ? ' (' + c.module.nom + ')' : '') })) },
            { key: 'typeId',       label: 'Type',       type: 'select', required: false,
              options: types.map(t => ({ value: t.id, label: t.nom })) },
        ];
    });

    async function handleSubmit(data) {
        await seancesApi.create({
            dateSeance: data.dateSeance,
            professeur: data.professeurId ? { id: data.professeurId } : null,
            cours:      data.coursId      ? { id: data.coursId }      : null,
            type:       data.typeId       ? { id: data.typeId }       : null,
        });
        goto('/admin/seances');
    }
</script>

<FormPage title="➕ Ajouter une séance" backHref="/admin/seances" {fields} onSubmit={handleSubmit} />
