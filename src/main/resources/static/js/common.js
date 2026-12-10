
document.addEventListener('DOMContentLoaded', () => {

    const modal = document.getElementById('multimediaUploadModal');
    
    const closeButtons = document.querySelectorAll('.closeMultimediaModal');
    closeButtons.forEach(button => {
        button.addEventListener('click', () => {
            modal.classList.add('hidden');
        });
    });

    const closeButton = document.getElementById('openUploadModalBtn');
    if(modal && closeButton) {
        closeButton.addEventListener('click', () => {
            modal.classList.remove('hidden');
        });
    }


    // ================
    // subir archivos
    const input = document.getElementById('multimediaInput');
    const dropzone = document.getElementById('multimediaDropzone');
    const browseButton = document.getElementById('browseMultimedia');

    const fileList = document.getElementById('multimediaFileList');
    const fileItems = document.getElementById('multimediaFileItems');

    const fileCount = document.getElementById('fileCount');
    const totalSize = document.getElementById('totalSize');
    const error = document.getElementById('multimediaError');

    if(!input || !dropzone || !browseButton) return;

    const MAX_SIZE = 50 * 1024 * 1024;

    const allowedTypes = [
        'image/jpeg',
        'image/png',
        'image/webp',
        'video/mp4'
    ];

    let selectedFiles = [];

    // Abrir selector de archivos
    dropzone.addEventListener('click', () => {
        input.click();
    });

    browseButton.addEventListener('click', (event) => {
        event.stopPropagation();
        input.click();
    });

    // Selección de archivos
    input.addEventListener('change', () => {
        addFiles(input.files);
    });

    // Arrastrar archivos
    dropzone.addEventListener('dragover', (event) => {
        event.preventDefault();
        dropzone.classList.add('border-primary');
    });

    dropzone.addEventListener('dragleave', () => {
        dropzone.classList.remove('border-primary');
    });

    dropzone.addEventListener('drop', (event) => {
        event.preventDefault();
        dropzone.classList.remove('border-primary');

        addFiles(event.dataTransfer.files);
    });

    // Agregar archivos
    function addFiles(files) {

        error.classList.add('hidden');
        error.textContent = '';

        Array.from(files).forEach(file => {

            if(!allowedTypes.includes(file.type)) {
                showError(`Formato no permitido: ${file.name}`);
                return;
            }

            if(file.size > MAX_SIZE) {
                showError(`${file.name} supera el límite de 50 MB.`);
                return;
            }

            selectedFiles.push(file);
        });

        actualizarInputMultimedia();

        renderFiles();
    }

    // Mostrar archivos
    function renderFiles() {

        fileItems.replaceChildren();

        let total = 0;

        selectedFiles.forEach((file, index) => {

            total += file.size;

            const isVideo = file.type === 'video/mp4';

            const row = document.createElement('div');
            row.className = 'flex items-center justify-between p-space-xs pl-space-sm bg-surface-container-low border border-outline-variant/30 rounded-xl';

            const info = document.createElement('div');
            info.className = 'flex items-center gap-space-sm min-w-0';

            const iconContainer = document.createElement('div');
            iconContainer.className = `w-10 h-10 rounded-lg ${isVideo ? 'bg-secondary-fixed/50 text-secondary' : 'bg-primary-fixed/50 text-primary'} flex items-center justify-center shrink-0`;

            const icon = document.createElement('span');
            icon.className = 'material-symbols-outlined text-[20px]';
            icon.textContent = isVideo ? 'movie' : 'photo_camera';

            iconContainer.appendChild(icon);

            const details = document.createElement('div');
            details.className = 'min-w-0';

            const name = document.createElement('div');
            name.className = 'font-label-md text-label-md text-on-surface truncate font-semibold';
            name.textContent = file.name;

            const metadata = document.createElement('div');
            metadata.className = 'flex items-center gap-space-xs text-body-sm text-outline';

            const size = document.createElement('span');
            size.className = 'font-label-sm text-label-sm';
            size.textContent = formatSize(file.size);

            const status = document.createElement('span');
            status.className = 'text-tertiary font-label-sm text-label-sm font-semibold flex items-center gap-0.5';
            status.textContent = 'Listo';
            
            const statusIcon = document.createElement('span');
            statusIcon.className = 'material-symbols-outlined text-[18px] text-tertiary';
            statusIcon.textContent = 'check_circle';

            metadata.append(size, statusIcon, status);
            details.append(name, metadata);
            info.append(iconContainer, details);

            const removeButton = document.createElement('button');
            removeButton.type = 'button';
            removeButton.title = 'Eliminar';
            removeButton.setAttribute('aria-label', `Eliminar ${file.name}`);
            removeButton.className = 'w-8 h-8 rounded-lg hover:bg-surface-container text-outline hover:text-error flex items-center justify-center transition-colors mr-1';
            
                
            const deleteIcon = document.createElement('span');
            deleteIcon.className = 'material-symbols-outlined text-[18px]';
            deleteIcon.textContent = 'delete';

            removeButton.appendChild(deleteIcon);
            removeButton.addEventListener('click', () => {
                selectedFiles.splice(index, 1);
                actualizarInputMultimedia();
                renderFiles();
            });

            row.append(info, removeButton);
            fileItems.appendChild(row);
        });

        fileCount.textContent = selectedFiles.length;
        totalSize.textContent = formatSize(total);

        fileList.classList.toggle('hidden', selectedFiles.length === 0);
    }

    function actualizarInputMultimedia() {
        const input = document.getElementById('multimediaInput');
        const dataTransfer = new DataTransfer();

        selectedFiles.forEach(archivo => {
            dataTransfer.items.add(archivo);
        });

        input.files = dataTransfer.files;
    }

    function formatSize(bytes) {
        if(bytes < 1024 * 1024) {
            return (bytes / 1024).toFixed(1) + ' KB';
        }
        return (bytes / (1024 * 1024)).toFixed(1) + ' MB';
    }

    function showError(message) {
        error.textContent = message;
        error.classList.remove('hidden');
    }



    document.getElementById('multimediaUploadModal')
        .querySelector('form')
        .addEventListener('submit', () => {

            const input = document.getElementById('multimediaInput');

            console.log('Archivos reales del input:', input.files.length);

            for (const archivo of input.files) {
                console.log(archivo.name, archivo.size, archivo.type);
            }
        });

});


