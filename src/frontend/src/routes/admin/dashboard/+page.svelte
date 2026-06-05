<script>
    import { onMount } from 'svelte';
    import { user }    from '$lib/stores/auth.js';
    import { etudiantsApi, professeursApi, filieresApi,
             modulesApi, seancesApi, absencesApi } from '$lib/api/index.js';
    import { base } from '$app/paths';

    let stats   = { etudiants: 0, professeurs: 0, filieres: 0, modules: 0, seances: 0, absences: 0 };
    let loading = true;

    onMount(async () => {
        const [et, pr, fi, mo, se, ab] = await Promise.all([
            etudiantsApi.findAll(), professeursApi.findAll(),
            filieresApi.findAll(),  modulesApi.findAll(),
            seancesApi.findAll(),   absencesApi.findAll(),
        ]);
        stats   = { etudiants: et.length, professeurs: pr.length, filieres: fi.length,
                    modules: mo.length, seances: se.length, absences: ab.length };
        loading = false;
    });

    const statCards = [
        { key: 'etudiants',   label: 'Étudiants',   icon: '👨‍🎓', color: 'blue',   href: 'etudiants'   },
        { key: 'professeurs', label: 'Professeurs',  icon: '👨‍🏫', color: 'emerald', href: 'professeurs' },
        { key: 'filieres',    label: 'Filières',     icon: '🏫',  color: 'purple', href: 'filieres'    },
        { key: 'modules',     label: 'Modules',      icon: '📚',  color: 'orange', href: 'modules'     },
        { key: 'seances',     label: 'Séances',      icon: '📅',  color: 'teal',   href: 'seances'     },
        { key: 'absences',    label: 'Absences',     icon: '📋',  color: 'red',    href: 'absences'    },
    ];

    const navCards = [
        { href: 'etudiants',   icon: '👨‍🎓', label: 'Étudiants',    desc: 'Gérer les étudiants',       color: 'blue'    },
        { href: 'professeurs', icon: '👨‍🏫', label: 'Professeurs',   desc: 'Gérer les enseignants',     color: 'emerald' },
        { href: 'filieres',    icon: '🏫',  label: 'Filières',      desc: 'Filières de formation',     color: 'purple'  },
        { href: 'modules',     icon: '📚',  label: 'Modules',       desc: 'Modules pédagogiques',      color: 'orange'  },
        { href: 'cours',       icon: '📖',  label: 'Cours',         desc: 'Gestion des cours',         color: 'yellow'  },
        { href: 'seances',     icon: '📅',  label: 'Séances',       desc: 'Planifier les séances',     color: 'teal'    },
        { href: 'absences',    icon: '📋',  label: 'Absences',      desc: 'Suivi des absences',        color: 'red'     },
        { href: 'users',       icon: '👥',  label: 'Comptes',       desc: 'Gestion utilisateurs',      color: 'indigo'  },
        { href: 'annees',      icon: '🗓️',  label: 'Années',        desc: 'Années universitaires',     color: 'slate'   },
        { href: 'types',       icon: '🏷️',  label: 'Types Séance',  desc: 'CM / TD / TP',              color: 'pink'    },
    ];

    const colorMap = {
        blue:    { bg: 'bg-blue-50',    border: 'border-blue-100',    icon: 'bg-blue-100',    text: 'text-blue-700',    num: 'text-blue-600' },
        emerald: { bg: 'bg-emerald-50', border: 'border-emerald-100', icon: 'bg-emerald-100', text: 'text-emerald-700', num: 'text-emerald-600' },
        purple:  { bg: 'bg-purple-50',  border: 'border-purple-100',  icon: 'bg-purple-100',  text: 'text-purple-700',  num: 'text-purple-600' },
        orange:  { bg: 'bg-orange-50',  border: 'border-orange-100',  icon: 'bg-orange-100',  text: 'text-orange-700',  num: 'text-orange-600' },
        teal:    { bg: 'bg-teal-50',    border: 'border-teal-100',    icon: 'bg-teal-100',    text: 'text-teal-700',    num: 'text-teal-600' },
        red:     { bg: 'bg-red-50',     border: 'border-red-100',     icon: 'bg-red-100',     text: 'text-red-700',     num: 'text-red-600' },
        yellow:  { bg: 'bg-yellow-50',  border: 'border-yellow-100',  icon: 'bg-yellow-100',  text: 'text-yellow-700',  num: 'text-yellow-600' },
        indigo:  { bg: 'bg-indigo-50',  border: 'border-indigo-100',  icon: 'bg-indigo-100',  text: 'text-indigo-700',  num: 'text-indigo-600' },
        slate:   { bg: 'bg-slate-50',   border: 'border-slate-200',   icon: 'bg-slate-100',   text: 'text-slate-700',   num: 'text-slate-600' },
        pink:    { bg: 'bg-pink-50',    border: 'border-pink-100',    icon: 'bg-pink-100',    text: 'text-pink-700',    num: 'text-pink-600' },
    };
</script>

<svelte:head><title>Dashboard — Admin</title></svelte:head>

<div class="max-w-7xl mx-auto px-6 py-8">

    <!-- Bienvenue -->
    <div class="bg-gradient-to-r from-indigo-600 to-indigo-700 rounded-2xl px-7 py-6 mb-8 shadow-lg">
        <div class="flex items-center justify-between">
            <div>
                <h2 class="text-2xl font-bold text-white">
                    Bonjour, {$user?.username} 👋
                </h2>
                <p class="text-indigo-200 text-sm mt-1">
                    Tableau de bord administrateur · Vue d'ensemble
                </p>
            </div>
            <div class="text-5xl opacity-50">🎓</div>
        </div>
    </div>

    <!-- Stats cards -->
    <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4 mb-8">
        {#each statCards as card}
            {@const c = colorMap[card.color]}
            <a href="{base}/admin/{card.href}"
               class="{c.bg} {c.border} border rounded-2xl p-5 text-center
                      hover:shadow-md hover:-translate-y-0.5 transition-all duration-200 block">
                <div class="text-2xl mb-2">{card.icon}</div>
                {#if loading}
                    <div class="h-7 bg-white/60 rounded-lg animate-pulse mx-2 mb-1"></div>
                {:else}
                    <div class="text-3xl font-black {c.num}">{stats[card.key]}</div>
                {/if}
                <div class="text-xs font-medium {c.text} mt-1">{card.label}</div>
            </a>
        {/each}
    </div>

    <!-- Navigation rapide -->
    <div class="mb-4">
        <h3 class="text-sm font-semibold text-slate-500 uppercase tracking-wide mb-4">
            Navigation rapide
        </h3>
        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-5 gap-3">
            {#each navCards as card}
                {@const c = colorMap[card.color]}
                <a href="{base}/admin/{card.href}"
                   class="bg-white border border-slate-200 rounded-2xl p-4
                          hover:border-slate-300 hover:shadow-md hover:-translate-y-0.5
                          transition-all duration-200 group block">
                    <div class="{c.icon} w-10 h-10 rounded-xl flex items-center justify-center
                                text-xl mb-3 group-hover:scale-110 transition-transform duration-200">
                        {card.icon}
                    </div>
                    <h4 class="font-semibold text-slate-800 text-sm group-hover:{c.text} transition-colors">
                        {card.label}
                    </h4>
                    <p class="text-xs text-slate-400 mt-0.5">{card.desc}</p>
                </a>
            {/each}
        </div>
    </div>
</div>
