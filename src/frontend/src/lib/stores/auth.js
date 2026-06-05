import { writable, derived } from 'svelte/store';
import { browser } from '$app/environment';

// ── Store utilisateur connecté ─────────────────────────────
const stored = browser ? localStorage.getItem('user') : null;

export const user = writable(stored ? JSON.parse(stored) : null);

// Persist dans localStorage
if (browser) {
    user.subscribe(val => {
        if (val) localStorage.setItem('user', JSON.stringify(val));
        else     localStorage.removeItem('user');
    });
}

// ── Dérivés ────────────────────────────────────────────────
export const isLoggedIn = derived(user, $u => $u !== null);
export const userRole   = derived(user, $u => $u?.role?.name ?? null);
export const isAdmin    = derived(user, $u => $u?.role?.name === 'ADMIN');
export const isProf     = derived(user, $u => $u?.role?.name === 'PROFESSEUR');
export const isEtudiant = derived(user, $u => $u?.role?.name === 'ETUDIANT');
