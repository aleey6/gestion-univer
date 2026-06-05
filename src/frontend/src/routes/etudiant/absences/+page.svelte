<script>
    import { onMount } from 'svelte';
    import { absencesApi } from '$lib/api/index.js';

    let absences = [];
    let loading  = true;

    onMount(async () => {
        try { absences = await absencesApi.findMesAbsences(); }
        finally { loading = false; }
    });
</script>

<svelte:head><title>Mes Absences</title></svelte:head>
<div class="max-w-5xl mx-auto px-6 py-8">
    <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-bold text-sky-900">📋 Mes Absences</h2>
        {#if !loading}
        <div class="{absences.length > 3 ? 'bg-red-50 border-red-200' : 'bg-green-50 border-green-200'} border rounded-2xl px-6 py-3 text-center">
            <div class="{absences.length > 3 ? 'text-red-600' : 'text-emerald-600'} text-2xl font-bold">{absences.length}</div>
            <div class="text-xs text-slate-500">Total absences</div>
        </div>
        {/if}
    </div>

    {#if absences.length > 3}
    <div class="bg-red-50 border border-red-300 text-red-800 rounded-xl px-5 py-3.5 mb-6 text-sm">
        ⚠️ Attention : vous avez <strong>{absences.length}</strong> absences enregistrées.
    </div>
    {/if}

    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
        <table class="w-full text-sm">
            <thead><tr class="bg-sky-800 text-white text-left">
                <th class="px-5 py-3.5 font-semibold">Date</th>
                <th class="px-5 py-3.5 font-semibold">Module</th>
                <th class="px-5 py-3.5 font-semibold">Professeur</th>
                <th class="px-5 py-3.5 font-semibold text-center">Statut</th>
            </tr></thead>
            <tbody class="divide-y divide-slate-100">
                {#if loading}
                    <tr><td colspan="4" class="px-5 py-10 text-center text-slate-400">Chargement...</td></tr>
                {:else if absences.length === 0}
                    <tr><td colspan="4" class="px-5 py-10 text-center text-slate-400">✅ Aucune absence enregistrée.</td></tr>
                {:else}
                    {#each absences as a}
                        <tr class="hover:bg-slate-50 transition">
                            <td class="px-5 py-3.5 font-semibold">{a.date}</td>
                            <td class="px-5 py-3.5">
                                {#if a.seance?.cours?.module?.nom}
                                    <span class="bg-sky-100 text-sky-800 text-xs font-semibold px-2.5 py-1 rounded-full">{a.seance.cours.module.nom}</span>
                                {:else}—{/if}
                            </td>
                            <td class="px-5 py-3.5 text-slate-600 text-xs">{a.seance?.professeur ? a.seance.professeur.nom + ' ' + a.seance.professeur.prenom : '—'}</td>
                            <td class="px-5 py-3.5 text-center">
                                <span class="bg-red-100 text-red-700 text-xs font-semibold px-2.5 py-1 rounded-full">Absent</span>
                            </td>
                        </tr>
                    {/each}
                {/if}
            </tbody>
        </table>
    </div>
</div>
