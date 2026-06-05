<script>
    import { onMount } from 'svelte';
    import { user }    from '$lib/stores/auth.js';
    import { seancesApi, modulesApi, absencesApi, notesApi } from '$lib/api/index.js';

    let stats   = { seances: 0, modules: 0, absences: 0, notes: 0 };
    let loading = true;

    onMount(async () => {
        try {
            const [seances, allModules] = await Promise.all([
                seancesApi.findByProfesseur(),
                modulesApi.findAll(),
            ]);
            const profId  = $user?.professeur?.id;
            const modules = profId ? allModules.filter(m => m.professeur?.id === profId) : allModules;
            // nbAbsences vient du DTO SeanceDto — pas de @JsonIgnore
            const totalAbsences = seances.reduce((s, seq) => s + (seq.nbAbsences ?? 0), 0);

            let totalNotes = 0;
            for (const m of modules) {
                try {
                    const notes = await notesApi.profByModule(m.id);
                    totalNotes += notes.length;
                } catch {}
            }

            stats = {
                seances:  seances.length,
                modules:  modules.length,
                absences: totalAbsences,
                notes:    totalNotes,
            };
        } finally {
            loading = false;
        }
    });

    const cards = [
        { href: '/professeur/modules',  icon: '📚', label: 'Mes Modules',  key: 'modules',
          color: 'blue',    desc: 'Consulter vos modules' },
        { href: '/professeur/seances',  icon: '📅', label: 'Mes Seances',  key: 'seances',
          color: 'emerald', desc: 'Voir et gérer les séances' },
        { href: '/professeur/absences', icon: '📋', label: 'Absences',     key: 'absences',
          color: 'red',     desc: 'Gérer les absences' },
        { href: '/professeur/notes',    icon: '📝', label: 'Notes',        key: 'notes',
          color: 'indigo',  desc: 'Saisir et modifier les notes' },
    ];

    const colorMap = {
        blue:    { bg: 'bg-blue-50',    border: 'border-blue-100',    icon: 'bg-blue-100',    num: 'text-blue-700'    },
        emerald: { bg: 'bg-emerald-50', border: 'border-emerald-100', icon: 'bg-emerald-100', num: 'text-emerald-700' },
        red:     { bg: 'bg-red-50',     border: 'border-red-100',     icon: 'bg-red-100',     num: 'text-red-700'     },
        indigo:  { bg: 'bg-indigo-50',  border: 'border-indigo-100',  icon: 'bg-indigo-100',  num: 'text-indigo-700'  },
    };
</script>

<svelte:head><title>Dashboard Professeur</title></svelte:head>

<div class="max-w-5xl mx-auto px-6 py-8">

    <!-- Bienvenue -->
    <div class="bg-gradient-to-r from-emerald-700 to-emerald-600 rounded-2xl px-7 py-6 mb-8 shadow-lg">
        <div class="flex items-center justify-between">
            <div>
                <h2 class="text-2xl font-bold text-white">Bonjour, {$user?.username} 👋</h2>
                <p class="text-emerald-200 text-sm mt-1">Espace Professeur</p>
            </div>
            <div class="text-5xl opacity-40">👨‍🏫</div>
        </div>
    </div>

    <!-- Stats -->
    <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
        {#each cards as card}
            {@const c = colorMap[card.color]}
            <a href={card.href}
               class="{c.bg} {c.border} border rounded-2xl p-5 text-center
                      hover:shadow-md hover:-translate-y-0.5 transition-all duration-200 block">
                <div class="text-2xl mb-2">{card.icon}</div>
                {#if loading}
                    <div class="h-7 bg-white/60 rounded-lg animate-pulse mx-2 mb-1"></div>
                {:else}
                    <div class="text-3xl font-black {c.num}">{stats[card.key]}</div>
                {/if}
                <div class="text-xs font-medium text-slate-500 mt-1">{card.label}</div>
            </a>
        {/each}
    </div>

    <!-- Raccourcis -->
    <div class="grid grid-cols-2 gap-4">
        {#each cards as card}
            {@const c = colorMap[card.color]}
            <a href={card.href}
               class="bg-white border border-slate-200 rounded-2xl p-5 flex items-center gap-4
                      hover:shadow-md hover:-translate-y-0.5 transition-all duration-200 group">
                <div class="{c.icon} w-11 h-11 rounded-xl flex items-center justify-center
                             text-xl group-hover:scale-110 transition-transform">
                    {card.icon}
                </div>
                <div>
                    <h4 class="font-semibold text-slate-800 text-sm">{card.label}</h4>
                    <p class="text-xs text-slate-400">{card.desc}</p>
                </div>
            </a>
        {/each}
    </div>
</div>
