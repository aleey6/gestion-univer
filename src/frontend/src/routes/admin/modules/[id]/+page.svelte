<script>
    import { onMount } from 'svelte';
    import { page }    from '$app/stores';
    import { goto }    from '$app/navigation';
    import FormPage    from '$lib/components/FormPage.svelte';
    import { modulesApi, filieresApi, professeursApi } from '$lib/api/index.js';

    let fields  = [];
    let initial = {};
    let ready   = false;
    let error   = '';

    onMount(async () => {
        try {
            const [mod, filieres, profs] = await Promise.all([
                modulesApi.findById($page.params.id),
                filieresApi.findAll(),
                professeursApi.findAll()
            ]);
            initial = {
                nom:          mod.nom,
                filiereId:    mod.filiere?.id    ?? '',
                professeurId: mod.professeur?.id ?? '',
            };
            fields = [
                { key: 'nom',          label: 'Nom du module',           type: 'text',   required: true },
                { key: 'filiereId',    label: 'Filière',                 type: 'select', required: false,
                  options: filieres.map(f => ({ value: f.id, label: f.nom })) },
                { key: 'professeurId', label: 'Professeur responsable',  type: 'select', required: false,
                  options: profs.map(p => ({ value: p.id, label: p.nom + ' ' + p.prenom })) },
            ];
            ready = true;
        } catch(e) {
            error = 'Erreur de chargement : ' + e.message;
        }
    });

    async function handleSubmit(data) {
        await modulesApi.update($page.params.id, {
            nom:        data.nom,
            filiere:    data.filiereId    ? { id: parseInt(data.filiereId) }    : null,
            professeur: data.professeurId ? { id: parseInt(data.professeurId) } : null,
        });
        goto('/admin/modules');
    }
</script>

{#if error}
    <div class="max-w-2xl mx-auto px-6 py-8">
        <div class="bg-red-50 border border-red-200 text-red-700 rounded-xl px-4 py-3 text-sm">❌ {error}</div>
    </div>
{:else if !ready}
    <div class="max-w-2xl mx-auto px-6 py-8 text-slate-400">Chargement...</div>
{:else}
    <FormPage
        title="✏️ Modifier le module"
        backHref="/admin/modules"
        {fields}
        {initial}
        onSubmit={handleSubmit}
    />
{/if}
