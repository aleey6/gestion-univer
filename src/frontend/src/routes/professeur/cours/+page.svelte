<script>
    import { onMount } from 'svelte';
    import { coursApi } from '$lib/api/index.js';

    let cours   = [];
    let loading = true;
    let error   = '';
    let success = '';

    // Édition inline de la description
    let editing    = null;   // id du cours en cours d'édition
    let editValue  = '';
    let saving     = false;

    onMount(async () => {
        try {
            // Endpoint dédié — retourne uniquement les cours du prof connecté
            cours = await coursApi.mesCours();
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    });

    function startEdit(c) {
        editing   = c.id;
        editValue = c.description ?? '';
    }

    function cancelEdit() {
        editing  = null;
        editValue = '';
    }

    async function saveDescription(c) {
        saving = true; error = ''; success = '';
        try {
            // Le prof ne peut modifier QUE la description
            await coursApi.profUpdateDescription(c.id, editValue);
            // Mettre à jour localement
            c.description = editValue;
            cours = [...cours];
            editing  = null;
            editValue = '';
            success = `Description de "${c.titre}" mise à jour.`;
            setTimeout(() => success = '', 3000);
        } catch(e) {
            error = e.message;
        } finally {
            saving = false;
        }
    }
</script>

<svelte:head><title>Mes Cours</title></svelte:head>

<div class="max-w-5xl mx-auto px-6 py-8">

    <!-- Header -->
    <div class="flex items-center justify-between mb-6">
        <div>
            <h2 class="text-2xl font-bold text-slate-800 flex items-center gap-2">
                <span class="text-3xl">📖</span> Mes Cours
            </h2>
            <p class="text-sm text-slate-400 mt-0.5">
                {cours.length} cours assigné{cours.length > 1 ? 's' : ''}
                · vous pouvez modifier les descriptions
            </p>
        </div>
    </div>

    <!-- Alertes -->
    {#if success}
        <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200
                    text-emerald-800 rounded-xl px-4 py-3 mb-5 text-sm">
            <svg class="w-4 h-4 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
            {success}
        </div>
    {/if}
    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200 text-red-700
                    rounded-xl px-4 py-3 mb-5 text-sm justify-between">
            <span>❌ {error}</span>
            <button on:click={() => error = ''}>✕</button>
        </div>
    {/if}

    {#if loading}
        <div class="flex items-center gap-3 text-slate-400 py-10">
            <svg class="animate-spin w-5 h-5 text-emerald-500" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
            </svg>
            Chargement...
        </div>

    {:else if cours.length === 0}
        <div class="bg-white rounded-2xl border border-slate-200 p-12 text-center text-slate-400">
            <div class="text-5xl mb-3">📖</div>
            <p>Aucun cours assigné.</p>
        </div>

    {:else}
        <!-- Tableau -->
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
            <table class="w-full text-sm">
                <thead>
                    <tr class="bg-gradient-to-r from-emerald-800 to-emerald-700 text-white">
                        <th class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide">#</th>
                        <th class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide">Titre</th>
                        <th class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide">Module</th>
                        <th class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide w-64">Description</th>
                        <th class="px-5 py-4 font-semibold text-left text-xs uppercase tracking-wide">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    {#each cours as c, idx}
                        <tr class="{idx % 2 === 0 ? 'bg-white' : 'bg-slate-50/50'}
                                   hover:bg-emerald-50/30 transition-colors">
                            <!-- ID -->
                            <td class="px-5 py-4 text-slate-400 text-xs font-mono">{c.id}</td>

                            <!-- Titre -->
                            <td class="px-5 py-4">
                                <div class="font-semibold text-slate-800">{c.titre}</div>
                            </td>

                            <!-- Module -->
                            <td class="px-5 py-4">
                                {#if c.module?.nom}
                                    <span class="bg-blue-100 text-blue-800 text-xs font-semibold
                                                 px-2.5 py-1 rounded-full">
                                        📚 {c.module.nom}
                                    </span>
                                {:else}
                                    <span class="text-slate-300 text-xs">—</span>
                                {/if}
                            </td>

                            <!-- Description — éditable inline -->
                            <td class="px-5 py-4">
                                {#if editing === c.id}
                                    <textarea
                                        bind:value={editValue}
                                        rows="2"
                                        placeholder="Ajouter une description..."
                                        class="w-full px-3 py-2 bg-white border border-emerald-300 rounded-lg
                                               text-xs focus:outline-none focus:ring-2 focus:ring-emerald-500
                                               resize-none transition"
                                    />
                                {:else if c.description}
                                    <p class="text-slate-600 text-xs line-clamp-2 max-w-xs">
                                        {c.description}
                                    </p>
                                {:else}
                                    <span class="text-slate-300 text-xs italic">Aucune description</span>
                                {/if}
                            </td>

                            <!-- Actions — uniquement description -->
                            <td class="px-5 py-4">
                                {#if editing === c.id}
                                    <div class="flex items-center gap-2">
                                        <button
                                            on:click={() => saveDescription(c)}
                                            disabled={saving}
                                            class="inline-flex items-center gap-1 bg-emerald-600 hover:bg-emerald-700
                                                   text-white text-xs font-semibold px-3 py-1.5 rounded-lg
                                                   transition disabled:opacity-60">
                                            {#if saving}
                                                <svg class="animate-spin w-3 h-3" fill="none" viewBox="0 0 24 24">
                                                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                                                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                                                </svg>
                                            {:else}
                                                <svg class="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
                                                </svg>
                                            {/if}
                                            Sauver
                                        </button>
                                        <button
                                            on:click={cancelEdit}
                                            class="inline-flex items-center gap-1 bg-slate-100 hover:bg-slate-200
                                                   text-slate-600 text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                                            Annuler
                                        </button>
                                    </div>
                                {:else}
                                    <button
                                        on:click={() => startEdit(c)}
                                        class="inline-flex items-center gap-1.5 bg-amber-50 hover:bg-amber-100
                                               border border-amber-200 text-amber-700 text-xs font-semibold
                                               px-3 py-1.5 rounded-lg transition">
                                        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                  d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"/>
                                        </svg>
                                        Description
                                    </button>
                                {/if}
                            </td>
                        </tr>
                    {/each}
                </tbody>
            </table>
        </div>
    {/if}
</div>
