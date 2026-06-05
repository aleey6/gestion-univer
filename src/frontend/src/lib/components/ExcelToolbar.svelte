<script>
    export let entity     = '';
    export let onImported = () => {};

    let importing = false;
    let exporting = false;
    let result    = null;
    let error     = '';
    let fileInput;

    async function handleExport() {
        exporting = true; error = '';
        try {
            const res = await fetch(`/api/excel/${entity}/export`, { credentials: 'include' });
            if (!res.ok) throw new Error('Erreur export');
            const blob = await res.blob();
            const url  = URL.createObjectURL(blob);
            const a    = document.createElement('a');
            a.href = url; a.download = `${entity}.xlsx`; a.click();
            URL.revokeObjectURL(url);
        } catch(e) {
            error = e.message;
        } finally {
            exporting = false;
        }
    }

    async function handleTemplate() {
        const res = await fetch(`/api/excel/${entity}/template`, { credentials: 'include' });
        if (!res.ok) { error = 'Erreur téléchargement template'; return; }
        const blob = await res.blob();
        const url  = URL.createObjectURL(blob);
        const a    = document.createElement('a');
        a.href = url; a.download = `template_${entity}.xlsx`; a.click();
        URL.revokeObjectURL(url);
    }

    function triggerFileInput() { fileInput.click(); }

    async function handleFileSelected(event) {
        const file = event.target.files[0];
        if (!file) return;
        importing = true; result = null; error = '';

        const formData = new FormData();
        formData.append('file', file);

        try {
            const res  = await fetch(`/api/excel/${entity}/import`, {
                method: 'POST', credentials: 'include', body: formData
            });
            const data = await res.json();
            if (!res.ok) { error = data.error || 'Erreur import'; }
            else         { result = data; onImported(); }
        } catch(e) {
            error = e.message;
        } finally {
            importing = false;
            event.target.value = '';
        }
    }

    // Séparer les messages : créations auto vs erreurs
    $: autoMessages = result?.messages?.filter(m => m.startsWith('Filière créée') || m.startsWith('Année créée')) ?? [];
    $: errorMessages = result?.messages?.filter(m => !m.startsWith('Filière créée') && !m.startsWith('Année créée')) ?? [];
</script>

<!-- Boutons -->
<div class="flex items-center gap-2 flex-wrap">
    <button on:click={handleExport} disabled={exporting}
            class="flex items-center gap-1.5 bg-emerald-600 hover:bg-emerald-700
                   text-white text-xs font-semibold px-4 py-2 rounded-xl transition disabled:opacity-60">
        {exporting ? '⏳ Export...' : '📥 Exporter Excel'}
    </button>

    <button on:click={triggerFileInput} disabled={importing}
            class="flex items-center gap-1.5 bg-blue-600 hover:bg-blue-700
                   text-white text-xs font-semibold px-4 py-2 rounded-xl transition disabled:opacity-60">
        {importing ? '⏳ Import...' : '📤 Importer Excel'}
    </button>

    <button on:click={handleTemplate}
            class="flex items-center gap-1.5 bg-slate-200 hover:bg-slate-300
                   text-slate-700 text-xs font-semibold px-4 py-2 rounded-xl transition">
        📋 Template Excel
    </button>

    <input type="file" accept=".xlsx" bind:this={fileInput}
           on:change={handleFileSelected} class="hidden"/>
</div>

<!-- Résultat import -->
{#if result}
    <div class="mt-3 space-y-2">

        <!-- Succès principal -->
        <div class="bg-emerald-50 border border-emerald-300 rounded-xl px-4 py-3 text-sm">
            <p class="text-emerald-800 font-semibold">✅ {result.message}</p>
            <div class="flex gap-4 mt-1 text-xs text-slate-500">
                <span>📊 Importés : <strong class="text-emerald-700">{result.created}</strong></span>
                {#if result.skipped > 0}
                    <span>⚠️ Ignorés : <strong class="text-amber-600">{result.skipped}</strong></span>
                {/if}
                {#if result.autoCreated > 0}
                    <span>🆕 Créés auto : <strong class="text-blue-600">{result.autoCreated}</strong></span>
                {/if}
            </div>
        </div>

        <!-- Créations automatiques (filières/années) -->
        {#if autoMessages.length > 0}
            <div class="bg-blue-50 border border-blue-200 rounded-xl px-4 py-3 text-xs">
                <p class="text-blue-800 font-semibold mb-1">
                    🆕 Entrées créées automatiquement ({autoMessages.length})
                </p>
                <ul class="space-y-0.5">
                    {#each autoMessages as msg}
                        <li class="text-blue-700">• {msg}</li>
                    {/each}
                </ul>
            </div>
        {/if}

        <!-- Erreurs / lignes ignorées -->
        {#if errorMessages.length > 0}
            <div class="bg-amber-50 border border-amber-200 rounded-xl px-4 py-3 text-xs">
                <details>
                    <summary class="text-amber-700 font-semibold cursor-pointer">
                        ⚠️ Lignes ignorées ({errorMessages.length})
                    </summary>
                    <ul class="mt-2 space-y-1">
                        {#each errorMessages as msg}
                            <li class="text-red-600">• {msg}</li>
                        {/each}
                    </ul>
                </details>
            </div>
        {/if}

        <button class="text-xs text-slate-400 hover:text-slate-600 transition"
                on:click={() => result = null}>Fermer ✕</button>
    </div>
{/if}

<!-- Erreur globale -->
{#if error}
    <div class="mt-3 bg-red-50 border border-red-300 text-red-700 rounded-xl px-4 py-3 text-sm flex justify-between">
        ❌ {error}
        <button on:click={() => error = ''}>✕</button>
    </div>
{/if}
