(function () {
    const canvas = document.getElementById('memeCanvas');
    if (!canvas) return;

    const ctx = canvas.getContext('2d');
    const topInput = document.getElementById('topText');
    const bottomInput = document.getElementById('bottomText');
    const templateIdInput = document.getElementById('templateId');
    const submitBtn = document.getElementById('submitBtn');
    const form = document.getElementById('memeForm');
    const fileInput = document.getElementById('memeImage');
    const picker = document.getElementById('templatePicker');

    let templateImage = new Image();
    let isSubmitting = false;

    function drawMeme() {
        ctx.fillStyle = '#111';
        ctx.fillRect(0, 0, canvas.width, canvas.height);
        if (templateImage.complete && templateImage.naturalWidth > 0) {
            const scale = Math.min(
                canvas.width / templateImage.naturalWidth,
                canvas.height / templateImage.naturalHeight
            );
            const w = templateImage.naturalWidth * scale;
            const h = templateImage.naturalHeight * scale;
            const x = (canvas.width - w) / 2;
            const y = (canvas.height - h) / 2;
            ctx.drawImage(templateImage, x, y, w, h);
        }
        drawImpactText(topInput.value.toUpperCase(), canvas.height * 0.12, 'top');
        drawImpactText(bottomInput.value.toUpperCase(), canvas.height * 0.88, 'bottom');
    }

    function drawImpactText(text, y, position) {
        if (!text) return;
        const maxWidth = canvas.width - 40;
        ctx.font = 'bold 42px Impact, Arial Black, sans-serif';
        ctx.textAlign = 'center';
        ctx.lineWidth = 6;
        ctx.strokeStyle = '#000';
        ctx.fillStyle = '#fff';

        const lines = wrapText(ctx, text, maxWidth);
        const lineHeight = 48;
        let startY = y;
        if (position === 'bottom') {
            startY = y - (lines.length - 1) * lineHeight;
        }
        lines.forEach((line, i) => {
            const ly = startY + i * lineHeight;
            ctx.strokeText(line, canvas.width / 2, ly);
            ctx.fillText(line, canvas.width / 2, ly);
        });
    }

    function wrapText(context, text, maxWidth) {
        const words = text.split(' ');
        const lines = [];
        let line = '';
        words.forEach(word => {
            const test = line ? line + ' ' + word : word;
            if (context.measureText(test).width > maxWidth && line) {
                lines.push(line);
                line = word;
            } else {
                line = test;
            }
        });
        if (line) lines.push(line);
        return lines;
    }

    function selectTemplate(thumb) {
        const id = thumb.dataset.id;
        const src = thumb.dataset.src;
        if (!id || !src) return;

        document.querySelectorAll('.template-thumb').forEach(t => t.classList.remove('selected'));
        thumb.classList.add('selected');
        templateIdInput.value = id;
        submitBtn.disabled = false;

        templateImage = new Image();
        templateImage.onload = drawMeme;
        templateImage.onerror = function () {
            console.warn('Template image failed to load:', src);
            drawMeme();
        };
        templateImage.src = src;
    }

    if (picker) {
        picker.addEventListener('click', function (e) {
            const thumb = e.target.closest('.template-thumb');
            if (thumb) selectTemplate(thumb);
        });
    }

    topInput.addEventListener('input', drawMeme);
    bottomInput.addEventListener('input', drawMeme);

    form.addEventListener('submit', function (e) {
        e.preventDefault();
        if (isSubmitting) return;

        if (!templateIdInput.value) {
            alert('Please choose a template first (click an image below).');
            return;
        }

        isSubmitting = true;
        submitBtn.disabled = true;
        submitBtn.textContent = 'Posting...';

        canvas.toBlob(function (blob) {
            if (!blob) {
                isSubmitting = false;
                submitBtn.disabled = false;
                submitBtn.textContent = 'Post meme';
                alert('Could not create meme image. Click the template again and retry.');
                return;
            }

            try {
                const file = new File([blob], 'meme.png', { type: 'image/png' });
                const dt = new DataTransfer();
                dt.items.add(file);
                fileInput.files = dt.files;
                HTMLFormElement.prototype.submit.call(form);
            } catch (err) {
                isSubmitting = false;
                submitBtn.disabled = false;
                submitBtn.textContent = 'Post meme';
                alert('Upload failed in browser: ' + err.message);
            }
        }, 'image/png');
    });
})();
