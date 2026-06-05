<script>
    import { onMount } from 'svelte';
    import { goto } from '$app/navigation';
    import FormPage from '$lib/components/FormPage.svelte';
    import { modulesApi, filieresApi, professeursApi } from '$lib/api/index.js';

    let fields  = [];
    let ready   = false;
    let error   = '';

    onMount(async () => {
        try {
            const [filieres, profs] = await Promise.all([
                filieresApi.findAll(),
                professeursApi.findAll()
            ]);
            fields = [
                { key: 'nom',          label: 'Nom du module',  type: 'text',   required: true,
                  placeholder: 'ex: Algorithmique' },
                { key: 'filiereId',    label: 'Filière',        type: 'select', required: false,
                  options: filieres.map(f => ({ value: f.id, label: f.nom })) },
                { key: 'professeurId', label: 'Professeur responsable', type: 'select', required: false,
                  options: profs.map(p => ({ value: p.id, label: p.nom + ' ' + p.prenom })) },
            ];
            ready = true;
        } catch(e) {
            error = 'Erreur de chargement des données : ' + e.message;
        }
    });

    async function handleSubmit(data) {
        await modulesApi.create({
            nom:        data.nom,
            filiere:    data.filiereId    ? { id: parseInt(data.filiereId) }    : null,
            professeur: data.professeurId ? { id: parseInt(data.professeurId) } : null,
        });
        goto('/admin/modules');
    }
</script>

{#if error}
    <div class="max-w-2xl mx-auto px-6 py-8">
        <div class="bg-red-50 border border-red-200 text-red-700 rounded-xl px-4 py-3 text-sm">
            ❌ {error}
        </div>
    </div>
{:else if !ready}
    <div class="max-w-2xl mx-auto px-6 py-8">
        <div class="flex items-center gap-3 text-slate-400">
            <svg class="animate-spin w-5 h-5 text-indigo-500" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
            </svg>
            Chargement...
        </div>
    </div>
{:else}
    <FormPage
        title="➕ Ajouter un module"
        backHref="/admin/modules"
        {fields}
        onSubmit={handleSubmit}
    />
{/if}
