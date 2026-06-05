<script>
    import { onMount } from 'svelte';
    import { user } from '$lib/stores/auth.js';
    import { notesApi, absencesApi } from '$lib/api/index.js';

    let notes    = [];
    let absences = [];
    let loading  = true;
    let moyenne  = 0;

    onMount(async () => {
        try {
            [notes, absences] = await Promise.all([
                notesApi.findMesNotes(),
                absencesApi.findMesAbsences(),
            ]);
            if (notes.length) {
                moyenne = notes.reduce((s, n) => s + n.valeur, 0) / notes.length;
            }
        } finally { loading = false; }
    });

    function getMention(v) {
        if (v >= 16) return { label: '🏆 Très Bien',    cls: 'text-emerald-600' };
        if (v >= 14) return { label: '⭐ Bien',           cls: 'text-blue-600'    };
        if (v >= 12) return { label: '✅ Assez Bien',    cls: 'text-sky-600'     };
        if (v >= 10) return { label: '🟡 Passable',      cls: 'text-yellow-600'  };
        return            { label: '❌ Insuffisant',   cls: 'text-red-600'     };
    }
</script>

<svelte:head><title>Dashboard Étudiant</title></svelte:head>
<div class="max-w-6xl mx-auto px-6 py-8">

    <!-- Bienvenue -->
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 px-6 py-5 mb-8 flex items-center gap-4">
        <div class="w-14 h-14 rounded-full bg-sky-100 flex items-center justify-center text-2xl">👨‍🎓</div>
        <div>
            <h2 class="text-xl font-bold text-sky-900">Bonjour, {$user?.username} 👋</h2>
            <p class="text-slate-500 text-sm">Espace Étudiant</p>
        </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 text-center col-span-2 md:col-span-1">
            <div class="text-4xl font-bold {moyenne >= 10 ? 'text-emerald-600' : 'text-red-500'}">
                {loading ? '...' : moyenne.toFixed(2)}
            </div>
            <div class="text-xs text-slate-500 mt-1">Moyenne / 20</div>
        </div>
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 text-center">
            <div class="text-4xl font-bold text-sky-700">{loading ? '...' : notes.length}</div>
            <div class="text-xs text-slate-500 mt-1">Notes</div>
        </div>
        <div class="bg-white rounded-2xl shadow-sm border border-slate-200 p-6 text-center col-span-2 md:col-span-1">
            <div class="text-4xl font-bold {absences.length > 3 ? 'text-red-500' : 'text-sky-700'}">{loading ? '...' : absences.length}</div>
            <div class="text-xs text-slate-500 mt-1">Absences</div>
        </div>
    </div>

    <!-- Actions -->
    <div class="grid grid-cols-2 gap-4">
        <a href="/etudiant/notes" class="bg-white rounded-2xl border border-slate-200 p-6 flex items-center gap-4 hover:shadow-md hover:-translate-y-1 transition-all group">
            <div class="w-12 h-12 rounded-xl bg-blue-100 flex items-center justify-center text-2xl">📝</div>
            <div><h4 class="font-semibold text-blue-900">Mes Notes</h4><p class="text-sm text-slate-400">Voir toutes mes notes</p></div>
        </a>
        <a href="/etudiant/absences" class="bg-white rounded-2xl border border-slate-200 p-6 flex items-center gap-4 hover:shadow-md hover:-translate-y-1 transition-all group">
            <div class="w-12 h-12 rounded-xl bg-red-100 flex items-center justify-center text-2xl">📋</div>
            <div><h4 class="font-semibold text-red-900">Mes Absences</h4><p class="text-sm text-slate-400">Historique des absences</p></div>
        </a>
    </div>
</div>
