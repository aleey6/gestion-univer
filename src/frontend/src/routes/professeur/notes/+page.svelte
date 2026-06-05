<script>
    import { onMount } from 'svelte';
    import { user }    from '$lib/stores/auth.js';
    import { notesApi, modulesApi } from '$lib/api/index.js';

    let modules  = [];
    let notes    = {};      // { moduleId: [Note] }
    let etudiants = {};     // { moduleId: [Etudiant] }
    let newNote  = {};      // { moduleId: { etudiantId, valeur } }
    let loading  = true;
    let saving   = {};
    let success  = '';
    let error    = '';

    onMount(async () => {
        try {
            const allModules = await modulesApi.findAll();
            const profId = $user?.professeur?.id;
            modules = profId
                ? allModules.filter(m => m.professeur?.id === profId)
                : allModules;

            for (const mod of modules) {
                const [modNotes, modEtudiants] = await Promise.all([
                    notesApi.profByModule(mod.id),
                    notesApi.etudiantsDuModule(mod.id),
                ]);
                notes[mod.id]     = modNotes;
                etudiants[mod.id] = modEtudiants;
                newNote[mod.id]   = { etudiantId: '', valeur: '' };
            }
        } catch(e) {
            error = e.message;
        } finally {
            loading = false;
        }
    });

    async function addNote(moduleId) {
        const n = newNote[moduleId];
        if (!n.etudiantId || n.valeur === '') {
            error = 'Sélectionnez un étudiant et entrez une note.';
            return;
        }
        const valeur = parseFloat(n.valeur);
        if (valeur < 0 || valeur > 20) { error = 'La note doit être entre 0 et 20.'; return; }

        saving[moduleId] = true; error = ''; success = '';
        try {
            await notesApi.profSave({
                valeur,
                etudiant: { id: parseInt(n.etudiantId) },
                module:   { id: moduleId }
            });
            success = 'Note enregistrée avec succès.';
            setTimeout(() => success = '', 3000);
            notes[moduleId] = await notesApi.profByModule(moduleId);
            newNote[moduleId] = { etudiantId: '', valeur: '' };
        } catch(e) {
            error = e.message;
        } finally {
            saving[moduleId] = false;
        }
    }

    async function updateNote(moduleId, note, newValeur) {
        const valeur = parseFloat(newValeur);
        if (isNaN(valeur) || valeur < 0 || valeur > 20) return;
        saving[note.id] = true;
        try {
            await notesApi.profUpdate(note.id, {
                valeur,
                etudiant: { id: note.etudiant.id },
                module:   { id: moduleId }
            });
            notes[moduleId] = await notesApi.profByModule(moduleId);
            success = 'Note modifiée.';
            setTimeout(() => success = '', 2000);
        } catch(e) {
            error = e.message;
        } finally {
            saving[note.id] = false;
        }
    }

    async function deleteNote(moduleId, noteId) {
        if (!confirm('Supprimer cette note ?')) return;
        try {
            await notesApi.profDelete(noteId);
            notes[moduleId] = await notesApi.profByModule(moduleId);
            success = 'Note supprimée.';
            setTimeout(() => success = '', 2000);
        } catch(e) {
            error = e.message;
        }
    }

    // Étudiant déjà noté dans ce module ?
    function dejaNoteId(moduleId, etudiantId) {
        return notes[moduleId]?.find(n => n.etudiant?.id === parseInt(etudiantId))?.id ?? null;
    }

    // Étudiants non encore notés
    function etudiantsSansNote(moduleId) {
        const notes_ = notes[moduleId] ?? [];
        const ids = new Set(notes_.map(n => n.etudiant?.id));
        return (etudiants[moduleId] ?? []).filter(e => !ids.has(e.id));
    }

    function getMention(v) {
        if (v >= 16) return { label: 'Très Bien', cls: 'bg-emerald-100 text-emerald-700' };
        if (v >= 14) return { label: 'Bien',      cls: 'bg-blue-100 text-blue-700' };
        if (v >= 12) return { label: 'Assez Bien',cls: 'bg-sky-100 text-sky-700' };
        if (v >= 10) return { label: 'Passable',  cls: 'bg-yellow-100 text-yellow-700' };
        return              { label: 'Insuff.',   cls: 'bg-red-100 text-red-700' };
    }
</script>

<svelte:head><title>Gestion des Notes</title></svelte:head>

<div class="max-w-6xl mx-auto px-6 py-8">

    <h2 class="text-2xl font-bold text-slate-800 mb-6 flex items-center gap-2">
        <span class="text-3xl">📝</span> Gestion des Notes
    </h2>

    <!-- Alertes -->
    {#if success}
        <div class="flex items-center gap-3 bg-emerald-50 border border-emerald-200 text-emerald-800
                    rounded-xl px-4 py-3 mb-5 text-sm">
            <svg class="w-5 h-5 text-emerald-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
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
        <div class="text-center py-16 text-slate-400">Chargement...</div>

    {:else if modules.length === 0}
        <div class="bg-white rounded-2xl border border-slate-200 p-12 text-center text-slate-400">
            <div class="text-5xl mb-3">📚</div>
            <p>Aucun module assigné.</p>
        </div>

    {:else}
        {#each modules as mod}
            <div class="bg-white rounded-2xl shadow-sm border border-slate-200 mb-6 overflow-hidden">

                <!-- En-tête module -->
                <div class="bg-gradient-to-r from-emerald-800 to-emerald-700 text-white px-6 py-4
                            flex items-center justify-between">
                    <div class="flex items-center gap-3">
                        <span class="text-xl">📚</span>
                        <div>
                            <h3 class="font-bold text-base">{mod.nom}</h3>
                            <p class="text-emerald-200 text-xs">{mod.filiere?.nom ?? 'Filière non définie'}</p>
                        </div>
                    </div>
                    <div class="flex items-center gap-3 text-xs text-emerald-200">
                        <span>{notes[mod.id]?.length ?? 0} note(s)</span>
                        <span>|</span>
                        <span>{etudiants[mod.id]?.length ?? 0} étudiant(s)</span>
                    </div>
                </div>

                <div class="p-5">

                    <!-- Formulaire ajout note -->
                    {#if etudiantsSansNote(mod.id).length > 0}
                        <div class="bg-indigo-50 border border-indigo-100 rounded-xl p-4 mb-5">
                            <h4 class="text-xs font-semibold text-indigo-700 uppercase tracking-wide mb-3">
                                ➕ Ajouter une note
                            </h4>
                            <div class="flex items-end gap-3">
                                <div class="flex-1">
                                    <label class="block text-xs text-slate-500 mb-1">Étudiant</label>
                                    <select bind:value={newNote[mod.id].etudiantId}
                                            class="w-full px-3 py-2.5 bg-white border border-slate-200
                                                   rounded-lg text-sm focus:outline-none focus:ring-2
                                                   focus:ring-indigo-500 transition">
                                        <option value="">— Sélectionner un étudiant —</option>
                                        {#each etudiantsSansNote(mod.id) as e}
                                            <option value={e.id}>
                                                {e.nom} {e.prenom} — {e.cne}
                                            </option>
                                        {/each}
                                    </select>
                                </div>
                                <div class="w-28">
                                    <label class="block text-xs text-slate-500 mb-1">Note / 20</label>
                                    <input type="number"
                                           bind:value={newNote[mod.id].valeur}
                                           min="0" max="20" step="0.25"
                                           placeholder="ex: 14.5"
                                           class="w-full px-3 py-2.5 bg-white border border-slate-200
                                                  rounded-lg text-sm text-center font-bold
                                                  focus:outline-none focus:ring-2 focus:ring-indigo-500"/>
                                </div>
                                <button
                                    on:click={() => addNote(mod.id)}
                                    disabled={saving[mod.id]}
                                    class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                                           text-white text-sm font-semibold px-4 py-2.5 rounded-lg
                                           transition disabled:opacity-60 whitespace-nowrap">
                                    {saving[mod.id] ? '⏳' : '✅'} Enregistrer
                                </button>
                            </div>
                        </div>
                    {:else if (etudiants[mod.id]?.length ?? 0) > 0}
                        <div class="bg-emerald-50 border border-emerald-200 rounded-xl px-4 py-2 mb-4 text-xs text-emerald-700">
                            ✅ Tous les étudiants de ce module ont une note.
                        </div>
                    {/if}

                    <!-- Tableau des notes -->
                    {#if !notes[mod.id] || notes[mod.id].length === 0}
                        <p class="text-slate-400 text-sm text-center py-4">
                            Aucune note enregistrée pour ce module.
                        </p>
                    {:else}
                        <table class="w-full text-sm">
                            <thead>
                                <tr class="text-left border-b-2 border-slate-100">
                                    <th class="pb-3 text-xs font-semibold text-slate-500 uppercase tracking-wide">Étudiant</th>
                                    <th class="pb-3 text-xs font-semibold text-slate-500 uppercase tracking-wide">CNE</th>
                                    <th class="pb-3 text-xs font-semibold text-slate-500 uppercase tracking-wide text-center">Note / 20</th>
                                    <th class="pb-3 text-xs font-semibold text-slate-500 uppercase tracking-wide text-center">Mention</th>
                                    <th class="pb-3 text-xs font-semibold text-slate-500 uppercase tracking-wide text-center">Actions</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-slate-100">
                                {#each notes[mod.id] as note}
                                    {@const mention = getMention(note.valeur)}
                                    <tr class="hover:bg-slate-50 transition">
                                        <td class="py-3 font-medium text-slate-800">
                                            {note.etudiant?.nom ?? '—'} {note.etudiant?.prenom ?? ''}
                                        </td>
                                        <td class="py-3 text-slate-500 text-xs font-mono">
                                            {note.etudiant?.cne ?? '—'}
                                        </td>
                                        <!-- Note éditable inline -->
                                        <td class="py-3 text-center">
                                            <input
                                                type="number"
                                                value={note.valeur}
                                                min="0" max="20" step="0.25"
                                                on:change={(e) => updateNote(mod.id, note, e.target.value)}
                                                class="w-16 text-center font-bold text-base px-2 py-1
                                                       border rounded-lg transition
                                                       focus:outline-none focus:ring-2 focus:ring-indigo-400
                                                       {note.valeur >= 10
                                                           ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
                                                           : 'bg-red-50 border-red-200 text-red-700'}"/>
                                        </td>
                                        <td class="py-3 text-center">
                                            <span class="{mention.cls} text-xs font-semibold px-2.5 py-1 rounded-full">
                                                {mention.label}
                                            </span>
                                        </td>
                                        <td class="py-3 text-center">
                                            <button
                                                on:click={() => deleteNote(mod.id, note.id)}
                                                class="inline-flex items-center gap-1.5
                                                       bg-red-50 hover:bg-red-100 border border-red-200
                                                       text-red-600 text-xs font-semibold px-2.5 py-1.5
                                                       rounded-lg transition">
                                                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                                          d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                                                </svg>
                                                Supprimer
                                            </button>
                                        </td>
                                    </tr>
                                {/each}
                            </tbody>
                        </table>

                        <!-- Moyenne du module -->
                        {#if notes[mod.id]?.length > 0}
                            {@const moy = notes[mod.id].reduce((s, n) => s + n.valeur, 0) / notes[mod.id].length}
                            <div class="mt-4 pt-3 border-t border-slate-100 flex items-center justify-end gap-2">
                                <span class="text-xs text-slate-500">Moyenne du module :</span>
                                <span class="{moy >= 10 ? 'bg-emerald-100 text-emerald-800' : 'bg-red-100 text-red-800'}
                                             font-bold text-sm px-3 py-1 rounded-full">
                                    {moy.toFixed(2)} / 20
                                </span>
                            </div>
                        {/if}
                    {/if}
                </div>
            </div>
        {/each}
    {/if}
</div>
