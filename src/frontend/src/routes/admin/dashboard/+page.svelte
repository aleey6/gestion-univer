<script>
    import { onMount } from 'svelte';
    import { user } from '$lib/stores/auth.js';
    import { etudiantsApi, professeursApi, filieresApi, modulesApi, seancesApi, absencesApi } from '$lib/api/index.js';
    import { base } from '$app/paths';
    import { page } from '$app/stores';

    let stats = { etudiants: 0, professeurs: 0, filieres: 0, modules: 0, seances: 0, absences: 0 };
    let prochainesSeances = [];
    let loading = true;

    const today = new Date();
    today.setHours(0,0,0,0);
    const moisNames = ['JAN', 'FÉV', 'MAR', 'AVR', 'MAI', 'JUI', 'JUIL', 'AOÛ', 'SEP', 'OCT', 'NOV', 'DÉC'];

    // Function bach njbed smit module w salle bla ma n3ref smit l-champ
    const getNom = (obj, defaut = '') => {
        if(!obj) return defaut;
        if(typeof obj === 'string') return obj;
        if(typeof obj === 'object') {
            return obj.nom || obj.nomModule || obj.nomSalle || obj.titre || obj.libelle || obj.code || obj.name || obj.numero || Object.values(obj).find(v => typeof v === 'string' && v.length > 1) || defaut;
        }
        return defaut;
    };

    onMount(async () => {
        try {
            const [et, pr, fi, mo, se, ab] = await Promise.all([
                etudiantsApi.findAll(), professeursApi.findAll(),
                filieresApi.findAll(), modulesApi.findAll(),
                seancesApi.findAll(), absencesApi.findAll(),
            ]);

            stats = {
                etudiants: et.length, professeurs: pr.length, filieres: fi.length,
                modules: mo.length, seances: se.length, absences: ab.length
            };

            // Bach nchof chno kayn 3ndk b dabt
            if(se.length > 0) {
                console.log('DATA KAMEL DYAL SEANCE 1:', JSON.stringify(se[0], null, 2));
            }

            // Daba bla filter dyal date + b getNom
            prochainesSeances = se
            .sort((a, b) => new Date((b.date || b.date_seance) + 'T12:00:00') - new Date((a.date || a.date_seance) + 'T12:00:00'))
            .slice(0, 4)
            .map(s => {
                    let dateStr = s.date || s.date_seance || s.dateDebut || '';
                    let d = new Date(dateStr + 'T12:00:00');
                    if(isNaN(d.getTime())) d = new Date();

                    const debut = (s.heure_debut || s.heureDebut || s.heure_debut_seance || '08:00') + '';
                    const fin = (s.heure_fin || s.heureFin || s.heure_fin_seance || '10:00') + '';
                    const typeColor = s.type === 'CM'? 'bg-blue-500' : s.type === 'TD'? 'bg-emerald-500' : s.type === 'TP'? 'bg-orange-500' : 'bg-gray-500';

                    return {
                        date: d.getUTCDate(),
                        mois: moisNames[d.getUTCMonth()],
                        cours: getNom(s.module, getNom(s.cours, 'Cours')),
                        heure: debut.slice(0,5) + ' - ' + fin.slice(0,5),
                        salle: getNom(s.salle, 'Salle?'),
                        type: s.type || s.type_seance || 'CM',
                        typeColor
                    };
                });

            console.log('Séances li ghadi ybano:', prochainesSeances);

        } catch(e) {
            console.error('Erreur dashboard:', e);
        } finally {
            loading = false;
        }
    });

    const statCards = [
        { key: 'etudiants', label: 'Étudiants', sub: 'Total inscrits', icon: '🎓', iconBg: 'bg-blue-100', text: 'text-blue-600', href: 'etudiants' },
        { key: 'professeurs', label: 'Professeurs', sub: 'Enseignants', icon: '👨‍🏫', iconBg: 'bg-emerald-100', text: 'text-emerald-600', href: 'professeurs' },
        { key: 'filieres', label: 'Filières', sub: 'Filières actives', icon: '🏫', iconBg: 'bg-purple-100', text: 'text-purple-600', href: 'filieres' },
        { key: 'modules', label: 'Modules', sub: 'Modules créés', icon: '📚', iconBg: 'bg-orange-100', text: 'text-orange-600', href: 'modules' },
        { key: 'seances', label: 'Séances', sub: 'Planifiées', icon: '📅', iconBg: 'bg-teal-100', text: 'text-teal-600', href: 'seances' },
        { key: 'absences', label: 'Absences', sub: 'Non justifiées', icon: '📋', iconBg: 'bg-red-100', text: 'text-red-600', href: 'absences' },
    ];

    const navCards = [
        { href: 'etudiants', icon: '👨‍🎓', label: 'Étudiants', desc: 'Gérer les étudiants', iconBg: 'bg-blue-50', text: 'text-blue-600' },
        { href: 'professeurs', icon: '👨‍🏫', label: 'Professeurs', desc: 'Gérer les enseignants', iconBg: 'bg-emerald-50', text: 'text-emerald-600' },
        { href: 'filieres', icon: '🏫', label: 'Filières', desc: 'Filières de formation', iconBg: 'bg-purple-50', text: 'text-purple-600' },
        { href: 'modules', icon: '📚', label: 'Modules', desc: 'Modules pédagogiques', iconBg: 'bg-orange-50', text: 'text-orange-600' },
        { href: 'cours', icon: '📖', label: 'Cours', desc: 'Gestion des cours', iconBg: 'bg-yellow-50', text: 'text-yellow-600' },
        { href: 'seances', icon: '📅', label: 'Séances', desc: 'Planifier les séances', iconBg: 'bg-teal-50', text: 'text-teal-600' },
        { href: 'absences', icon: '📋', label: 'Absences', desc: 'Suivi des absences', iconBg: 'bg-red-50', text: 'text-red-600' },
        { href: 'users', icon: '👥', label: 'Comptes', desc: 'Gestion utilisateurs', iconBg: 'bg-slate-50', text: 'text-slate-600' },
        { href: 'annees', icon: '🗓️', label: 'Années', desc: 'Années universitaires', iconBg: 'bg-gray-50', text: 'text-gray-600' },
        { href: 'types', icon: '🏷️', label: 'Types', desc: 'CM / TD / TP', iconBg: 'bg-pink-50', text: 'text-pink-600' },
    ];

    $: currentPath = $page.url.pathname;

    function generateCalendar(date) {
        const year = date.getFullYear();
        const month = date.getMonth();
        const firstDay = new Date(year, month, 1).getDay();
        const daysInMonth = new Date(year, month + 1, 0).getDate();

        const days = [];
        const startOffset = firstDay === 0? 6 : firstDay - 1;

        for(let i = 0; i < startOffset; i++) days.push(null);
        for(let i = 1; i <= daysInMonth; i++) days.push(i);

        return { days, monthName: moisNames[month], year, currentDay: date.getDate() };
    }

    $: calendar = generateCalendar(today);
</script>

<svelte:head><title>Dashboard - Admin</title></svelte:head>

<div class="flex min-h-screen bg-gray-50">
    <aside class="w-64 bg-slate-900 text-white flex-col fixed h-screen">
        <div class="p-5 border-b border-slate-800">
            <div class="flex items-center gap-3">
                <div class="w-9 h-9 bg-blue-600 rounded-lg flex items-center justify-center text-lg">🎓</div>
                <div>
                    <h1 class="font-bold text-base">Université</h1>
                    <p class="text-xs text-slate-400">Espace Administrateur</p>
                </div>
            </div>
        </div>

        <nav class="flex-1 p-3 space-y-1 overflow-y-auto">
            <a href="{base}/admin"
               class="flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm transition
               {currentPath === base + '/admin'? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-800 hover:text-white'}">
                <span>🏠</span> Tableau de bord
            </a>
            {#each navCards as item}
                <a href="{base}/admin/{item.href}"
                   class="flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm transition
                   {currentPath.includes(item.href)? 'bg-blue-600 text-white' : 'text-slate-300 hover:bg-slate-800 hover:text-white'}">
                    <span>{item.icon}</span> {item.label}
                </a>
            {/each}
        </nav>

        <div class="p-3 border-t border-slate-700 bg-slate-950">
            <div class="flex items-center gap-3 px-3 py-3 rounded-lg bg-slate-800">
                <div class="w-9 h-9 rounded-full bg-blue-600 flex items-center justify-center text-sm font-bold text-white">AD</div>
                <div class="flex-1">
                    <p class="text-sm font-semibold text-white">{$user?.username || 'admin'}</p>
                    <p class="text-xs text-slate-300">Administrateur</p>
                </div>
            </div>
        </div>
    </aside>

    <main class="ml-64 flex-1 p-8">
        <div class="mb-8">
            <h2 class="text-2xl font-bold text-gray-800 mb-1">Bonjour, {$user?.username || 'Admin'} 👋</h2>
            <p class="text-sm text-gray-500">Voici un aperçu de votre plateforme.</p>
        </div>

        <div class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-4 mb-8">
            {#each statCards as card}
                <a href="{base}/admin/{card.href}" class="bg-white rounded-xl p-4 border-gray-200 hover:shadow-md transition">
                    <div class="flex items-start justify-between mb-3">
                        <div class="text-sm text-gray-600">{card.label}</div>
                        <div class="w-8 h-8 {card.iconBg} rounded-lg flex items-center justify-center {card.text} text-lg">{card.icon}</div>
                    </div>
                    {#if loading}
                        <div class="h-8 bg-gray-200 rounded animate-pulse mb-1"></div>
                    {:else}
                        <div class="text-3xl font-bold text-gray-900 mb-1">{stats[card.key]}</div>
                    {/if}
                    <div class="text-xs text-gray-500">{card.sub}</div>
                </a>
            {/each}
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
            <div class="bg-white rounded-xl p-6 border-gray-200">
                <h3 class="font-bold text-gray-800 mb-4">Accès rapide</h3>
                <div class="grid grid-cols-2 gap-3">
                    {#each navCards as card}
                        <a href="{base}/admin/{card.href}" class="flex items-center gap-3 p-3 rounded-lg hover:bg-gray-50 transition group border-gray-100">
                            <div class="w-9 h-9 {card.iconBg} rounded-lg flex items-center justify-center {card.text} text-lg group-hover:scale-110 transition">{card.icon}</div>
                            <div class="flex-1">
                                <div class="text-sm font-semibold text-gray-800">{card.label}</div>
                                <div class="text-xs text-gray-500">{card.desc}</div>
                            </div>
                            <span class="text-gray-400 group-hover:text-gray-600">›</span>
                        </a>
                    {/each}
                </div>
            </div>

            <div class="bg-white rounded-xl p-6 border-gray-200">
                <div class="flex items-center justify-between mb-4">
                    <h3 class="font-bold text-gray-800">Dernières séances</h3>
                    <a href="{base}/admin/seances" class="text-xs text-blue-600 hover:underline">Voir tout</a>
                </div>
                <div class="space-y-4">
                    {#if loading}
                        {#each Array(4) as _}
                            <div class="h-12 bg-gray-100 rounded animate-pulse"></div>
                        {/each}
                    {:else if prochainesSeances.length === 0}
                        <p class="text-sm text-gray-500 text-center py-8">Aucune séance</p>
                    {:else}
                        {#each prochainesSeances as s}
                            <div class="flex items-start gap-4 pb-3 border-b border-gray-100 last:border-0">
                                <div class="text-center min-w-">
                                    <div class="text-2xl font-bold text-gray-900">{s.date}</div>
                                    <div class="text-xs text-gray-500 font-medium">{s.mois}</div>
                                </div>
                                <div class="flex-1">
                                    <div class="text-sm font-semibold text-gray-800">{s.cours}</div>
                                    <div class="text-xs text-gray-500">{s.heure}</div>
                                </div>
                                <div class="text-right">
                                    <div class="text-xs text-gray-500 mb-1">{s.salle}</div>
                                    <div class="flex items-center gap-1 justify-end">
                                        <span class="w-2 h-2 {s.typeColor} rounded-full"></span>
                                        <span class="text-xs font-medium text-gray-700">{s.type}</span>
                                    </div>
                                </div>
                            </div>
                        {/each}
                    {/if}
                    <a href="{base}/admin/seances" class="w-full mt-2 py-2 border-gray-200 rounded-lg text-sm text-gray-700 hover:bg-gray-50 flex items-center justify-center gap-2">
                        📅 Voir toutes les séances
                    </a>
                </div>
            </div>
        </div>

        <div class="bg-white rounded-xl p-6 border-gray-200">
            <div class="flex items-center justify-between mb-6">
                <h3 class="font-bold text-gray-800 text-lg">Calendrier</h3>
                <div class="text-sm text-gray-500">Aujourd'hui : {today.getDate()} {calendar.monthName} {calendar.year}</div>
            </div>
            <div class="max-w-md mx-auto">
                <div class="text-center mb-4">
                    <div class="font-bold text-xl mb-4">{calendar.monthName} {calendar.year}</div>
                    <div class="grid grid-cols-7 gap-2 text-sm text-gray-500 mb-3">
                        <div>Lun</div><div>Mar</div><div>Mer</div><div>Jeu</div><div>Ven</div><div>Sam</div><div>Dim</div>
                    </div>
                    <div class="grid grid-cols-7 gap-2 text-sm">
                        {#each calendar.days as day}
                            <div class="h-10 flex items-center justify-center rounded-lg hover:bg-gray-100 cursor-pointer font-medium
                                {day === calendar.currentDay? 'bg-blue-600 text-white font-bold' : day? 'text-gray-700' : ''}">
                                {day || ''}
                            </div>
                        {/each}
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>