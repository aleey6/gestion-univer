<script>
    import { onMount } from 'svelte';
    import { notesApi } from '$lib/api/index.js';

    let notes   = [];
    let loading = true;
    let moyenne = 0;

    onMount(async () => {
        try {
            notes = await notesApi.findMesNotes();
            if (notes.length) moyenne = notes.reduce((s,n) => s + n.valeur, 0) / notes.length;
        } finally { loading = false; }
    });

    function getMention(v) {
        if (v >= 16) return { label: '🏆 Très Bien',   cls: 'bg-emerald-100 text-emerald-700' };
        if (v >= 14) return { label: '⭐ Bien',          cls: 'bg-blue-100 text-blue-700'     };
        if (v >= 12) return { label: '✅ Assez Bien',   cls: 'bg-sky-100 text-sky-700'        };
        if (v >= 10) return { label: '🟡 Passable',     cls: 'bg-yellow-100 text-yellow-700'  };
        return           { label: '❌ Insuffisant',  cls: 'bg-red-100 text-red-700'        };
    }
</script>

<svelte:head><title>Mes Notes</title></svelte:head>
<div class="max-w-5xl mx-auto px-6 py-8">
    <div class="flex items-center justify-between mb-6">
        <h2 class="text-xl font-bold text-sky-900">📝 Mes Notes</h2>
        {#if !loading}
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 px-6 py-3 text-center">
            <div class="text-2xl font-bold {moyenne >= 10 ? 'text-emerald-600' : 'text-red-500'}">{moyenne.toFixed(2)} / 20</div>
            <div class="text-xs text-slate-400">Moyenne générale</div>
        </div>
        {/if}
    </div>
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">
        <table class="w-full text-sm">
            <thead><tr class="bg-sky-800 text-white text-left">
                <th class="px-5 py-3.5 font-semibold">Module</th>
                <th class="px-5 py-3.5 font-semibold">Professeur</th>
                <th class="px-5 py-3.5 font-semibold text-center">Note / 20</th>
                <th class="px-5 py-3.5 font-semibold text-center">Mention</th>
            </tr></thead>
            <tbody class="divide-y divide-slate-100">
                {#if loading}
                    <tr><td colspan="4" class="px-5 py-10 text-center text-slate-400">Chargement...</td></tr>
                {:else if notes.length === 0}
                    <tr><td colspan="4" class="px-5 py-10 text-center text-slate-400">Aucune note disponible.</td></tr>
                {:else}
                    {#each notes as note}
                        {@const mention = getMention(note.valeur)}
                        <tr class="hover:bg-slate-50 transition">
                            <td class="px-5 py-3.5 font-semibold">{note.module?.nom ?? '—'}</td>
                            <td class="px-5 py-3.5 text-slate-600">{note.module?.professeur ? note.module.professeur.nom + ' ' + note.module.professeur.prenom : '—'}</td>
                            <td class="px-5 py-3.5 text-center">
                                <span class="{note.valeur >= 10 ? 'bg-emerald-100 text-emerald-800' : 'bg-red-100 text-red-800'} font-bold text-base px-4 py-1 rounded-full">{note.valeur}</span>
                            </td>
                            <td class="px-5 py-3.5 text-center">
                                <span class="{mention.cls} text-xs font-semibold px-2.5 py-1 rounded-full">{mention.label}</span>
                            </td>
                        </tr>
                    {/each}
                {/if}
            </tbody>
        </table>
    </div>
</div>
