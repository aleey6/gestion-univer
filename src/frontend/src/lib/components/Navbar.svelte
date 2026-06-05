<script>
    import { user, userRole } from '$lib/stores/auth.js';
    import { page } from '$app/stores';

    function isActive(href) {
        return $page.url.pathname.startsWith(href);
    }

    const adminLinks = [
        { href: '/admin/users',       label: 'Comptes',   icon: '👥' },
        { href: '/admin/etudiants',   label: 'Etudiants', icon: '👨‍🎓' },
        { href: '/admin/professeurs', label: 'Profs',     icon: '👨‍🏫' },
        { href: '/admin/filieres',    label: 'Filieres',  icon: '🏫' },
        { href: '/admin/modules',     label: 'Modules',   icon: '📚' },
        { href: '/admin/cours',       label: 'Cours',     icon: '📖' },
        { href: '/admin/types',       label: 'Types',     icon: '🏷️' },
        { href: '/admin/seances',     label: 'Seances',   icon: '📅' },
        { href: '/admin/absences',    label: 'Absences',  icon: '📋', readonly: true },
        { href: '/admin/annees',      label: 'Annees',    icon: '🗓️' },
    ];

    const profLinks = [
        { href: '/professeur/dashboard', label: 'Dashboard', icon: '🏠' },
        { href: '/professeur/modules',   label: 'Modules',   icon: '📚' },
        { href: '/professeur/cours',     label: 'Cours',     icon: '📖' },
        { href: '/professeur/seances',   label: 'Seances',   icon: '📅' },
        { href: '/professeur/absences',  label: 'Absences',  icon: '📋' },
        { href: '/professeur/notes',     label: 'Notes',     icon: '📝' },
    ];

    const etudiantLinks = [
        { href: '/etudiant/dashboard', label: 'Dashboard',  icon: '🏠' },
        { href: '/etudiant/notes',     label: 'Mes Notes',  icon: '📝' },
        { href: '/etudiant/absences',  label: 'Absences',   icon: '📋' },
    ];
</script>

{#if $userRole === 'ADMIN'}
<nav class="bg-indigo-950 text-white shadow-lg border-b border-indigo-800/50">
    <div class="max-w-screen-2xl mx-auto px-6 flex items-center justify-between h-14">

        <!-- Logo -->
        <a href="/admin/dashboard"
           class="flex items-center gap-2.5 font-bold text-white hover:text-indigo-200 transition shrink-0">
            <!-- Logo SVG université -->
            <div class="w-8 h-8 rounded-lg bg-white/15 flex items-center justify-center shrink-0">
                <svg class="w-5 h-5 text-white" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/>
                </svg>
            </div>
            <span class="hidden md:block text-sm font-bold tracking-wide">Université</span>
        </a>

        <!-- Liens -->
        <div class="flex items-center gap-0.5 text-xs font-medium overflow-x-auto">
            {#each adminLinks as link}
                <a href={link.href}
                   class="flex items-center gap-1.5 px-3 py-2 rounded-lg whitespace-nowrap transition-all
                          {isActive(link.href)
                              ? 'bg-white/15 text-white'
                              : 'text-indigo-300 hover:text-white hover:bg-white/10'}">
                    <span class="text-sm">{link.icon}</span>
                    <span class="hidden lg:block">{link.label}</span>
                    {#if link.readonly}
                        <span class="hidden xl:inline-block text-indigo-400 text-[9px] border border-indigo-700
                                     px-1 rounded leading-tight">vue</span>
                    {/if}
                </a>
            {/each}
        </div>

        <!-- Profil + Déconnexion -->
        <div class="flex items-center gap-2 shrink-0 ml-2">
            <a href="/profil"
               class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs
                      text-indigo-300 hover:text-white hover:bg-white/10 transition
                      {isActive('/profil') ? 'bg-white/15 text-white' : ''}">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                </svg>
                <span class="hidden sm:block font-medium">{$user?.username}</span>
            </a>
            <a href="/logout"
               class="flex items-center gap-1.5 bg-red-500/90 hover:bg-red-500
                      text-white text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                </svg>
                <span class="hidden sm:block">Deconnexion</span>
            </a>
        </div>
    </div>
</nav>

{:else if $userRole === 'PROFESSEUR'}
<nav class="bg-emerald-900 text-white shadow-lg border-b border-emerald-700/50">
    <div class="max-w-screen-2xl mx-auto px-6 flex items-center justify-between h-14">

        <a href="/professeur/dashboard"
           class="flex items-center gap-2.5 font-bold text-white hover:text-emerald-200 transition shrink-0">
            <div class="w-8 h-8 rounded-lg bg-white/15 flex items-center justify-center shrink-0">
                <svg class="w-5 h-5 text-white" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/>
                </svg>
            </div>
            <span class="hidden md:block text-sm font-bold tracking-wide">Université</span>
        </a>

        <div class="flex items-center gap-0.5 text-xs font-medium">
            {#each profLinks as link}
                <a href={link.href}
                   class="flex items-center gap-1.5 px-3 py-2 rounded-lg transition-all
                          {isActive(link.href)
                              ? 'bg-white/15 text-white'
                              : 'text-emerald-300 hover:text-white hover:bg-white/10'}">
                    <span>{link.icon}</span>
                    <span>{link.label}</span>
                </a>
            {/each}
        </div>

        <div class="flex items-center gap-2 shrink-0">
            <a href="/profil"
               class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs
                      text-emerald-300 hover:text-white hover:bg-white/10 transition
                      {isActive('/profil') ? 'bg-white/15 text-white' : ''}">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                </svg>
                <span class="hidden sm:block font-medium">{$user?.username}</span>
            </a>
            <a href="/logout"
               class="flex items-center gap-1.5 bg-red-500/90 hover:bg-red-500
                      text-white text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                </svg>
                <span class="hidden sm:block">Deconnexion</span>
            </a>
        </div>
    </div>
</nav>

{:else if $userRole === 'ETUDIANT'}
<nav class="bg-sky-900 text-white shadow-lg border-b border-sky-700/50">
    <div class="max-w-screen-2xl mx-auto px-6 flex items-center justify-between h-14">

        <a href="/etudiant/dashboard"
           class="flex items-center gap-2.5 font-bold text-white hover:text-sky-200 transition shrink-0">
            <div class="w-8 h-8 rounded-lg bg-white/15 flex items-center justify-center shrink-0">
                <svg class="w-5 h-5 text-white" fill="currentColor" viewBox="0 0 24 24">
                    <path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/>
                </svg>
            </div>
            <span class="hidden md:block text-sm font-bold tracking-wide">Université</span>
        </a>

        <div class="flex items-center gap-0.5 text-xs font-medium">
            {#each etudiantLinks as link}
                <a href={link.href}
                   class="flex items-center gap-1.5 px-3 py-2 rounded-lg transition-all
                          {isActive(link.href)
                              ? 'bg-white/15 text-white'
                              : 'text-sky-300 hover:text-white hover:bg-white/10'}">
                    <span>{link.icon}</span>
                    <span>{link.label}</span>
                </a>
            {/each}
        </div>

        <div class="flex items-center gap-2 shrink-0">
            <a href="/profil"
               class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-xs
                      text-sky-300 hover:text-white hover:bg-white/10 transition
                      {isActive('/profil') ? 'bg-white/15 text-white' : ''}">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z"/>
                </svg>
                <span class="hidden sm:block font-medium">{$user?.username}</span>
            </a>
            <a href="/logout"
               class="flex items-center gap-1.5 bg-red-500/90 hover:bg-red-500
                      text-white text-xs font-semibold px-3 py-1.5 rounded-lg transition">
                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                          d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                </svg>
                <span class="hidden sm:block">Deconnexion</span>
            </a>
        </div>
    </div>
</nav>
{/if}

