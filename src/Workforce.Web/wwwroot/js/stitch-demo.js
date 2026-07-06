// Demo UI etkileşimleri: modal, şifre göster/gizle
(function () {
    document.querySelectorAll('[data-demo-modal-open]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var id = btn.getAttribute('data-demo-modal-open') || 'demo-confirm-modal';
            var el = document.getElementById(id);
            if (el) el.classList.remove('hidden');
        });
    });

    document.querySelectorAll('[data-demo-modal-close]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var overlay = btn.closest('[data-demo-modal-overlay]');
            if (overlay) overlay.classList.add('hidden');
        });
    });

    document.querySelectorAll('[data-demo-modal-overlay]').forEach(function (overlay) {
        overlay.addEventListener('click', function (e) {
            if (e.target === overlay) overlay.classList.add('hidden');
        });
    });

    document.querySelectorAll('[data-demo-password-toggle]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var input = document.getElementById(btn.getAttribute('data-demo-password-toggle'));
            var icon = btn.querySelector('.material-symbols-outlined');
            if (!input) return;
            var show = input.type === 'password';
            input.type = show ? 'text' : 'password';
            if (icon) icon.textContent = show ? 'visibility' : 'visibility_off';
        });
    });

    document.querySelectorAll('[data-demo-row-link]').forEach(function (row) {
        row.addEventListener('click', function (e) {
            if (e.target.closest('a, button')) return;
            var href = row.getAttribute('data-demo-row-link');
            if (href) window.location.href = href;
        });
        row.style.cursor = 'pointer';
    });

    document.querySelectorAll('[data-demo-dropzone]').forEach(function (dropzone) {
        ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(function (e) {
            dropzone.addEventListener(e, function (ev) { ev.preventDefault(); ev.stopPropagation(); });
        });
        ['dragenter', 'dragover'].forEach(function (e) {
            dropzone.addEventListener(e, function () { dropzone.classList.add('border-primary'); });
        });
        ['dragleave', 'drop'].forEach(function (e) {
            dropzone.addEventListener(e, function () { dropzone.classList.remove('border-primary'); });
        });
    });
})();
