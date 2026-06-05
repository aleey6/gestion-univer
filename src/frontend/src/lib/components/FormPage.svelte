<script>
    export let title    = '';
    export let backHref = '';
    export let onSubmit = async () => {};
    export let fields   = [];
    export let initial  = {};

    let formData = { ...initial };
    let loading  = false;
    let error    = '';

    $: formData = { ...initial };

    async function handleSubmit() {
        loading = true; error = '';
        try   { await onSubmit(formData); }
        catch (e) { error = e.message || 'Erreur lors de la sauvegarde'; }
        finally   { loading = false; }
    }
</script>

<div class="max-w-2xl mx-auto px-6 py-8">

    <!-- Breadcrumb -->
    {#if backHref}
        <div class="flex items-center gap-2 text-sm mb-6">
            <a href={backHref}
               class="flex items-center gap-1.5 text-indigo-600 hover:text-indigo-800
                      font-medium transition-colors">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
                </svg>
                Retour
            </a>
            <span class="text-slate-300">/</span>
            <span class="text-slate-500">{title}</span>
        </div>
    {/if}

    <!-- Titre -->
    <h2 class="text-2xl font-bold text-slate-800 mb-6">{title}</h2>

    <!-- Erreur -->
    {#if error}
        <div class="flex items-center gap-3 bg-red-50 border border-red-200
                    text-red-700 rounded-xl px-4 py-3 mb-5 text-sm shadow-sm">
            <svg class="w-5 h-5 text-red-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
            <span class="flex-1">{error}</span>
            <button on:click={() => error = ''}
                    class="text-red-400 hover:text-red-600 transition">
                <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                </svg>
            </button>
        </div>
    {/if}

    <!-- Formulaire -->
    <div class="bg-white rounded-2xl shadow-sm border border-slate-200 overflow-hidden">

        <div class="p-7">
            <form on:submit|preventDefault={handleSubmit} class="space-y-5">

                {#each fields as field}
                    <div>
                        <label class="block text-xs font-semibold text-slate-500
                                      uppercase tracking-wide mb-2">
                            {field.label}
                            {#if field.required}
                                <span class="text-red-500 ml-0.5">*</span>
                            {:else}
                                <span class="text-slate-300 font-normal normal-case tracking-normal ml-1">
                                    (optionnel)
                                </span>
                            {/if}
                        </label>

                        {#if field.type === 'select'}
                            <select bind:value={formData[field.key]}
                                    class="w-full px-4 py-3 bg-slate-50 border border-slate-200
                                           rounded-xl text-sm text-slate-800
                                           focus:outline-none focus:ring-2 focus:ring-indigo-500
                                           focus:border-transparent focus:bg-white
                                           transition cursor-pointer">
                                <option value="">— Sélectionner —</option>
                                {#each (field.options || []) as opt}
                                    <option value={opt.value}>{opt.label}</option>
                                {/each}
                            </select>

                        {:else if field.type === 'date'}
                            <input type="date"
                                   bind:value={formData[field.key]}
                                   required={field.required}
                                   class="w-full px-4 py-3 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm text-slate-800
                                          focus:outline-none focus:ring-2 focus:ring-indigo-500
                                          focus:border-transparent focus:bg-white transition"/>

                        {:else if field.type === 'number'}
                            <input type="number"
                                   bind:value={formData[field.key]}
                                   required={field.required}
                                   min={field.min ?? 0}
                                   max={field.max ?? 20}
                                   step={field.step ?? 0.25}
                                   class="w-full px-4 py-3 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm text-slate-800 text-center font-bold
                                          focus:outline-none focus:ring-2 focus:ring-indigo-500
                                          focus:border-transparent focus:bg-white transition"/>

                        {:else if field.type === 'password'}
                            <input type="password"
                                   bind:value={formData[field.key]}
                                   required={field.required}
                                   placeholder={field.placeholder || ''}
                                   class="w-full px-4 py-3 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm text-slate-800
                                          focus:outline-none focus:ring-2 focus:ring-indigo-500
                                          focus:border-transparent focus:bg-white transition"/>

                        {:else}
                            <input type={field.type || 'text'}
                                   bind:value={formData[field.key]}
                                   required={field.required}
                                   placeholder={field.placeholder || ''}
                                   class="w-full px-4 py-3 bg-slate-50 border border-slate-200
                                          rounded-xl text-sm text-slate-800
                                          focus:outline-none focus:ring-2 focus:ring-indigo-500
                                          focus:border-transparent focus:bg-white transition"/>
                        {/if}
                    </div>
                {/each}

                <!-- Boutons -->
                <div class="flex gap-3 pt-3 border-t border-slate-100">
                    <button type="submit" disabled={loading}
                            class="inline-flex items-center gap-2 bg-indigo-600 hover:bg-indigo-700
                                   text-white font-semibold px-6 py-2.5 rounded-xl text-sm
                                   shadow-sm shadow-indigo-200 hover:shadow-indigo-300
                                   transition-all duration-200 disabled:opacity-60
                                   disabled:cursor-not-allowed">
                        {#if loading}
                            <svg class="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                                <circle class="opacity-25" cx="12" cy="12" r="10"
                                        stroke="currentColor" stroke-width="4"/>
                                <path class="opacity-75" fill="currentColor"
                                      d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z"/>
                            </svg>
                            Enregistrement...
                        {:else}
                            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                                      d="M5 13l4 4L19 7"/>
                            </svg>
                            Enregistrer
                        {/if}
                    </button>
                    {#if backHref}
                        <a href={backHref}
                           class="inline-flex items-center gap-2 bg-slate-100 hover:bg-slate-200
                                  text-slate-600 font-semibold px-6 py-2.5 rounded-xl text-sm
                                  transition-all duration-200">
                            Annuler
                        </a>
                    {/if}
                </div>
            </form>
        </div>
    </div>
</div>
