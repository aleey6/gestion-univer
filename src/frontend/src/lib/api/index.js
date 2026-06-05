/**
 * Client HTTP — API REST Spring Boot
 */
const BASE = '/api';

async function request(method, path, body = null) {
    const options = {
        method,
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' }
    };
    if (body) options.body = JSON.stringify(body);
    const res = await fetch(`${BASE}${path}`, options);
    if (res.status === 401) { window.location.href = '/login'; return; }
    if (!res.ok) {
        const text = await res.text();
        // Extraire le message lisible depuis le JSON d'erreur
        let message = `Erreur ${res.status}`;
        try {
            const json = JSON.parse(text);
            message = json.error || json.message || json.detail || text;
        } catch {
            message = text || message;
        }
        throw new Error(message);
    }
    if (res.status === 204) return null;
    return res.json();
}

const get  = (path)        => request('GET',    path);
const post = (path, body)  => request('POST',   path, body);
const put  = (path, body)  => request('PUT',    path, body);
const del  = (path)        => request('DELETE', path);

export const api = { get, post, put, delete: del };

export const authApi = {
    login:  (username, password) => post('/auth/login', { username, password }),
    logout: ()                   => post('/auth/logout', {}),
    me:     ()                   => get('/auth/me'),
};

export const etudiantsApi = {
    findAll:  ()         => get('/etudiants'),
    findById: (id)       => get(`/etudiants/${id}`),
    create:   (data)     => post('/etudiants', data),
    update:   (id, data) => put(`/etudiants/${id}`, data),
    delete:   (id)       => del(`/etudiants/${id}`),
};

export const professeursApi = {
    findAll:  ()         => get('/professeurs'),
    findById: (id)       => get(`/professeurs/${id}`),
    create:   (data)     => post('/professeurs', data),
    update:   (id, data) => put(`/professeurs/${id}`, data),
    delete:   (id)       => del(`/professeurs/${id}`),
};

export const filieresApi = {
    findAll:        ()                  => get('/filieres'),
    findById:       (id)                => get(`/filieres/${id}`),
    create:         (data)              => post('/filieres', data),
    update:         (id, data)          => put(`/filieres/${id}`, data),
    delete:         (id)                => del(`/filieres/${id}`),
    getEtudiants:   (filiereId)         => get(`/filieres/${filiereId}/etudiants`),
    addEtudiant:    (filiereId, etudId) => post(`/filieres/${filiereId}/etudiants/${etudId}`),
    removeEtudiant: (filiereId, etudId) => del(`/filieres/${filiereId}/etudiants/${etudId}`),
};

export const modulesApi = {
    findAll:  ()         => get('/modules'),
    findById: (id)       => get(`/modules/${id}`),
    create:   (data)     => post('/modules', data),
    update:   (id, data) => put(`/modules/${id}`, data),
    delete:   (id)       => del(`/modules/${id}`),
};

export const coursApi = {
    findAll:             ()         => get('/cours'),
    findById:            (id)       => get(`/cours/${id}`),
    mesCours:            ()         => get('/professeur/mes-cours'),
    create:              (data)     => post('/cours', data),
    update:              (id, data) => put(`/cours/${id}`, data),
    delete:              (id)       => del(`/cours/${id}`),
    profCreate:          (data)     => post('/professeur/cours', data),
    profUpdate:          (id, data) => put(`/professeur/cours/${id}`, data),
    profDelete:          (id)       => del(`/professeur/cours/${id}`),
    // Modification description uniquement par le prof
    profUpdateDescription: (id, desc) => request('PATCH', `/professeur/cours/${id}/description`, { description: desc }),
};

export const seancesApi = {
    findAll:          ()         => get('/seances'),
    findById:         (id)       => get(`/seances/${id}`),
    findByProfesseur: ()         => get('/seances/mes-seances'),
    create:           (data)     => post('/seances', data),
    update:           (id, data) => put(`/seances/${id}`, data),
    delete:           (id)       => del(`/seances/${id}`),
};

export const absencesApi = {
    findAll:         ()              => get('/absences'),
    findById:        (id)            => get(`/absences/${id}`),
    findMesAbsences: ()              => get('/absences/mes-absences'),
    create:          (data)          => post('/absences', data),
    update:          (id, data)      => put(`/absences/${id}`, data),
    delete:          (id)            => del(`/absences/${id}`),
    profBySeance:    (seanceId)      => get(`/professeur/seances/${seanceId}/absences`),
    profEtudiants:   (seanceId)      => get(`/professeur/seances/${seanceId}/etudiants`),
    profMarquer:     (seanceId, ids) => post(`/professeur/seances/${seanceId}/absences`, ids),
    profDelete:      (id)            => del(`/professeur/absences/${id}`),
};

export const notesApi = {
    findMesNotes:      ()          => get('/notes/mes-notes'),
    findByModule:      (moduleId)  => get(`/notes/module/${moduleId}`),
    save:              (data)      => post('/notes', data),
    delete:            (id)        => del(`/notes/${id}`),
    profByModule:      (moduleId)  => get(`/professeur/notes/module/${moduleId}`),
    profSave:          (data)      => post('/professeur/notes', data),
    profUpdate:        (id, data)  => put(`/professeur/notes/${id}`, data),
    profDelete:        (id)        => del(`/professeur/notes/${id}`),
    etudiantsDuModule: (moduleId)  => get(`/professeur/modules/${moduleId}/etudiants`),
};

export const usersApi = {
    findAll:       ()         => get('/users'),
    findById:      (id)       => get(`/users/${id}`),
    create:        (data)     => post('/users', data),
    update:        (id, data) => put(`/users/${id}`, data),
    delete:        (id)       => del(`/users/${id}`),
    resetPassword: (id, data) => post(`/users/${id}/reset-password`, data),
};

export const profilApi = {
    update:         (data) => put('/profil', data),
    changePassword: (data) => post('/profil/password', data),
};

export const anneesApi = {
    findAll:  ()         => get('/annees'),
    findById: (id)       => get(`/annees/${id}`),
    create:   (data)     => post('/annees', data),
    update:   (id, data) => put(`/annees/${id}`, data),
    delete:   (id)       => del(`/annees/${id}`),
};

export const typesApi = {
    findAll:  ()         => get('/types'),
    findById: (id)       => get(`/types/${id}`),
    create:   (data)     => post('/types', data),
    update:   (id, data) => put(`/types/${id}`, data),
    delete:   (id)       => del(`/types/${id}`),
};
