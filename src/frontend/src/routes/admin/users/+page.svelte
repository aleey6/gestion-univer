<script>
    import CrudPage from '$lib/components/CrudPage.svelte';
    import { usersApi } from '$lib/api/index.js';
    import { goto } from '$app/navigation';

    const roleColors = {
        ADMIN:      'bg-indigo-100 text-indigo-800',
        PROFESSEUR: 'bg-emerald-100 text-emerald-800',
        ETUDIANT:   'bg-sky-100 text-sky-800'
    };
    const roleIcons = { ADMIN: '🔑', PROFESSEUR: '👨‍🏫', ETUDIANT: '👨‍🎓' };

    const columns = [
        { key: 'id',       label: '#' },
        { key: 'username', label: 'Username', sortable: true },
        { key: 'email',    label: 'Email',    sortable: true },
        { key: '_role', label: 'Rôle', sortable: true,
          render: u => {
              const name = u.role?.name ?? '—';
              const cls  = roleColors[name] ?? 'bg-slate-100 text-slate-700';
              const icon = roleIcons[name]  ?? '';
              return `<span class="${cls} text-xs font-bold px-2.5 py-1 rounded-full">${icon} ${name}</span>`;
          }},
        { key: '_profil', label: 'Profil lié', sortable: false,
          render: u => {
              if (u.professeur) return `<span class="bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs px-2 py-0.5 rounded">👨‍🏫 ${u.professeur.nom}</span>`;
              if (u.etudiant)   return `<span class="bg-sky-50 border border-sky-200 text-sky-700 text-xs px-2 py-0.5 rounded">👨‍🎓 ${u.etudiant.nom}</span>`;
              return '<span class="text-slate-400 italic text-xs">— Non lié</span>';
          }},
    ];
</script>

<CrudPage
    title="Gestion des Comptes"
    icon="👥"
    {columns}
    loadFn={usersApi.findAll}
    deleteFn={(id) => usersApi.delete(id)}
    newHref="/admin/users/new"
    editHref={(u) => `/admin/users/${u.id}`}
/>
