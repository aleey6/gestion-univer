<script>
    import { onMount } from 'svelte';
    import { page }    from '$app/stores';
    import { goto }    from '$app/navigation';
    import FormPage    from '$lib/components/FormPage.svelte';
    import { coursApi, modulesApi, professeursApi } from '$lib/api/index.js';

    let fields  = [];
    let initial = {};
    let ready   = false;

    onMount(async () => {
        const [cours, modules, profs] = await Promise.all([
            coursApi.findById($page.params.id),
            modulesApi.findAll(),
            professeursApi.findAll()
        ]);

        initial = {
            titre:        cours.titre,
            description:  cours.description ?? '',
            moduleId:     cours.module?.id     ?? '',
            professeurId: cours.professeur?.id ?? '',
        };

        fields = [
            { key: 'titre',       label: 'Titre du cours', type: 'text',   required: true },
            { key: 'description', label: 'Description',    type: 'text',   required: false,
              placeholder: 'Description du cours (optionnel)' },
            { key: 'moduleId',    label: 'Module',         type: 'select', required: false,
              options: modules.map(m => ({
                  value: m.id,
                  label: m.nom + (m.filiere ? ' — ' + m.filiere.nom : '')
              })) },
            { key: 'professeurId', label: 'Professeur responsable', type: 'select', required: false,
              options: profs.map(p => ({
                  value: p.id,
                  label: p.nom + ' ' + p.prenom + (p.specialite ? ' (' + p.specialite + ')' : '')
              })) },
        ];
        ready = true;
    });

    async function handleSubmit(data) {
        await coursApi.update($page.params.id, {
            titre:       data.titre,
            description: data.description || null,
            module:      data.moduleId     ? { id: parseInt(data.moduleId) }     : null,
            professeur:  data.professeurId ? { id: parseInt(data.professeurId) } : null,
        });
        goto('/admin/cours');
    }
</script>

{#if !ready}
    <div class="max-w-2xl mx-auto px-6 py-8 text-slate-400">Chargement...</div>
{:else}
    <FormPage
        title="✏️ Modifier le cours"
        backHref="/admin/cours"
        {fields}
        {initial}
        onSubmit={handleSubmit}
    />
{/if}
