<script>
    import { onMount } from 'svelte';
    import { goto }    from '$app/navigation';
    import FormPage    from '$lib/components/FormPage.svelte';
    import { coursApi, modulesApi, professeursApi } from '$lib/api/index.js';

    let fields  = [];
    let ready   = false;

    onMount(async () => {
        const [modules, profs] = await Promise.all([
            modulesApi.findAll(),
            professeursApi.findAll()
        ]);
        fields = [
            { key: 'titre',       label: 'Titre du cours', type: 'text',   required: true,
              placeholder: "ex: Introduction à l'algorithmique" },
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
        await coursApi.create({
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
        title="➕ Ajouter un cours"
        backHref="/admin/cours"
        {fields}
        onSubmit={handleSubmit}
    />
{/if}
