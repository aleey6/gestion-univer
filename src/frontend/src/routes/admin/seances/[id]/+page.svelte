<script>
    import { onMount } from 'svelte';
    import { page } from '$app/stores';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { seancesApi, professeursApi, coursApi, typesApi } from '$lib/api/index.js';

    let fields  = [];
    let initial = {};
    let loading = true;

    onMount(async () => {
        const [seance, profs, cours, types] = await Promise.all([
            seancesApi.findById($page.params.id),
            professeursApi.findAll(),
            coursApi.findAll(),
            typesApi.findAll()
        ]);
        initial = {
            dateSeance:   seance.dateSeance,
            professeurId: seance.professeur?.id ?? '',
            coursId:      seance.cours?.id      ?? '',
            typeId:       seance.type?.id       ?? '',
        };
        fields = [
            { key: 'dateSeance',   label: 'Date',       type: 'date',   required: true },
            { key: 'professeurId', label: 'Professeur', type: 'select', required: false,
              options: profs.map(p => ({ value: p.id, label: p.nom + ' ' + p.prenom })) },
            { key: 'coursId',      label: 'Cours',      type: 'select', required: false,
              options: cours.map(c => ({ value: c.id, label: c.titre + (c.module ? ' (' + c.module.nom + ')' : '') })) },
            { key: 'typeId',       label: 'Type',       type: 'select', required: false,
              options: types.map(t => ({ value: t.id, label: t.nom })) },
        ];
        loading = false;
    });

    async function handleSubmit(data) {
        await seancesApi.update($page.params.id, {
            dateSeance: data.dateSeance,
            professeur: data.professeurId ? { id: data.professeurId } : null,
            cours:      data.coursId      ? { id: data.coursId }      : null,
            type:       data.typeId       ? { id: data.typeId }       : null,
        });
        goto('/admin/seances');
    }
</script>

{#if !loading}
<FormPage title="✏️ Modifier la séance" backHref="/admin/seances" {fields} {initial} onSubmit={handleSubmit} />
{/if}
