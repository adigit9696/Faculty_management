/**
 * Faculty Workload Management System — Shared Client Behavior (Minimal Vanilla JS)
 * Handles: Light/Dark Theme Toggle, Confirmation Modal, Accessible Toasts,
 * Validation Summary Focus, and Double-Submit Protection.
 */
(function () {
    'use strict';

    var THEME_STORAGE_KEY = 'fwms-theme';

    function getCurrentTheme() {
        return document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
    }

    function applyTheme(theme, persist) {
        var resolved = theme === 'dark' ? 'dark' : 'light';
        document.documentElement.setAttribute('data-theme', resolved);
        document.documentElement.setAttribute('data-bs-theme', resolved);

        if (persist) {
            try {
                localStorage.setItem(THEME_STORAGE_KEY, resolved);
            } catch (err) {
                // Ignore storage errors in restricted browsing modes
            }
        }

        document.querySelectorAll('[data-theme-toggle]').forEach(function (btn) {
            var isDark = resolved === 'dark';
            btn.setAttribute('aria-pressed', String(isDark));
            btn.setAttribute('aria-label', isDark ? 'Switch to light mode' : 'Switch to dark mode');

            var labelEl = btn.querySelector('[data-theme-label]');
            if (labelEl) {
                labelEl.textContent = isDark ? 'Dark' : 'Light';
            }

            var sunIcon = btn.querySelector('[data-theme-icon="sun"]');
            var moonIcon = btn.querySelector('[data-theme-icon="moon"]');
            if (sunIcon && moonIcon) {
                sunIcon.classList.toggle('d-none', isDark);
                moonIcon.classList.toggle('d-none', !isDark);
            }
        });

        window.dispatchEvent(new CustomEvent('fwms:themechange', { detail: { theme: resolved } }));
    }

    function initThemeToggle() {
        applyTheme(getCurrentTheme(), false);
        document.querySelectorAll('[data-theme-toggle]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var next = getCurrentTheme() === 'dark' ? 'light' : 'dark';
                applyTheme(next, true);
            });
        });
    }

    function initConfirmModal() {
        var modalEl = document.getElementById('fwmsConfirmModal');
        if (!modalEl || typeof bootstrap === 'undefined') {
            return;
        }

        var modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        var titleEl = modalEl.querySelector('[data-confirm-title]');
        var messageEl = modalEl.querySelector('[data-confirm-message]');
        var warningBoxEl = modalEl.querySelector('[data-confirm-warning-box]');
        var warningTextEl = modalEl.querySelector('[data-confirm-warning]');
        var submitBtn = modalEl.querySelector('[data-confirm-submit]');
        var formEl = modalEl.querySelector('[data-confirm-form]');
        var lastTrigger = null;

        document.addEventListener('click', function (evt) {
            var trigger = evt.target.closest('[data-confirm-trigger]');
            if (!trigger) {
                return;
            }
            evt.preventDefault();
            lastTrigger = trigger;

            if (titleEl) {
                titleEl.textContent = trigger.getAttribute('data-confirm-title') || 'Confirm Action';
            }
            if (messageEl) {
                messageEl.textContent = trigger.getAttribute('data-confirm-message')
                    || 'Are you sure you want to proceed with this action?';
            }

            var warning = trigger.getAttribute('data-confirm-warning') || '';
            if (warningBoxEl && warningTextEl) {
                if (warning.trim().length > 0) {
                    warningTextEl.textContent = warning;
                    warningBoxEl.classList.remove('d-none');
                } else {
                    warningBoxEl.classList.add('d-none');
                }
            }

            if (submitBtn) {
                submitBtn.textContent = trigger.getAttribute('data-confirm-btn-text') || 'Confirm Delete';
                var variant = trigger.getAttribute('data-confirm-variant') || 'danger';
                submitBtn.className = variant === 'primary'
                    ? 'btn btn-fwms-primary'
                    : 'btn btn-fwms-danger';
            }
            if (formEl) {
                formEl.setAttribute('action', trigger.getAttribute('data-confirm-action') || '#');
            }

            modal.show();
        });

        modalEl.addEventListener('hidden.bs.modal', function () {
            if (lastTrigger && typeof lastTrigger.focus === 'function') {
                lastTrigger.focus();
            }
            lastTrigger = null;
        });
    }

    function initToasts() {
        if (typeof bootstrap === 'undefined') {
            return;
        }
        document.querySelectorAll('.toast[data-fwms-toast]').forEach(function (toastEl) {
            var toast = bootstrap.Toast.getOrCreateInstance(toastEl, { delay: 5000 });
            toast.show();
        });
    }

    function initErrorSummaryFocus() {
        var summary = document.querySelector('[data-error-summary]');
        if (summary && typeof summary.focus === 'function') {
            summary.focus();
        }
    }

    function initDoubleSubmitGuard() {
        document.querySelectorAll('form[data-prevent-double-submit]').forEach(function (form) {
            form.addEventListener('submit', function () {
                if (typeof form.checkValidity === 'function' && !form.checkValidity()) {
                    return;
                }
                var submitButtons = form.querySelectorAll('button[type="submit"], input[type="submit"]');
                submitButtons.forEach(function (btn) {
                    if (btn.disabled) {
                        return;
                    }
                    btn.disabled = true;
                    var pendingText = btn.getAttribute('data-loading-text') || 'Saving...';
                    if (btn.tagName === 'BUTTON') {
                        btn.dataset.originalText = btn.innerHTML;
                        btn.textContent = pendingText;
                    } else {
                        btn.value = pendingText;
                    }
                });
            });
        });
    }

    function initFocusTriggers() {
        document.addEventListener('click', function (evt) {
            var trigger = evt.target.closest('[data-focus-target]');
            if (!trigger) {
                return;
            }
            var target = document.querySelector(trigger.getAttribute('data-focus-target'));
            if (target && typeof target.focus === 'function') {
                evt.preventDefault();
                target.scrollIntoView({ behavior: 'smooth', block: 'center' });
                target.focus();
            }
        });
    }

    function initErrorClearingOnInput() {
        document.querySelectorAll('.is-invalid').forEach(function (field) {
            var clearInvalid = function () {
                field.classList.remove('is-invalid');
            };
            field.addEventListener('input', clearInvalid, { once: true });
            field.addEventListener('change', clearInvalid, { once: true });
        });
    }

    function initSubjectHoursCalculator() {
        var form = document.querySelector('[data-subject-hours-form]');
        if (!form) {
            return;
        }
        var lInput = document.getElementById('lectureHours');
        var tInput = document.getElementById('tutorialHours');
        var pInput = document.getElementById('practicalHours');
        var creditsInput = document.getElementById('credits');
        if (!lInput || !tInput || !pInput) {
            return;
        }

        var totalEl = document.querySelector('[data-total-hours-display]');
        var ltpEl = document.querySelector('[data-ltp-ratio]');
        var lCountEl = document.querySelector('[data-l-count]');
        var tCountEl = document.querySelector('[data-t-count]');
        var pCountEl = document.querySelector('[data-p-count]');
        var lSeg = document.querySelector('[data-l-segment]');
        var tSeg = document.querySelector('[data-t-segment]');
        var pSeg = document.querySelector('[data-p-segment]');
        var creditRatioEl = document.querySelector('[data-credit-ratio]');
        var statusBannerEl = document.querySelector('[data-hours-validity-badge]');
        var statusTextEl = document.querySelector('[data-hours-validity-text]');
        var validIconEl = document.querySelector('[data-hours-valid-icon]');
        var invalidIconEl = document.querySelector('[data-hours-invalid-icon]');

        var parseHours = function (el) {
            if (!el) {
                return 0;
            }
            var n = parseInt(el.value, 10);
            return isNaN(n) || n < 0 ? 0 : n;
        };

        var updateSummary = function () {
            var l = parseHours(lInput);
            var t = parseHours(tInput);
            var p = parseHours(pInput);
            var credits = parseHours(creditsInput);
            var total = l + t + p;

            if (totalEl) {
                totalEl.textContent = total + ' hrs / week';
            }
            if (ltpEl) {
                ltpEl.textContent = l + ' - ' + t + ' - ' + p;
            }
            if (lCountEl) {
                lCountEl.textContent = 'L (' + l + 'h)';
            }
            if (tCountEl) {
                tCountEl.textContent = 'T (' + t + 'h)';
            }
            if (pCountEl) {
                pCountEl.textContent = 'P (' + p + 'h)';
            }
            if (lSeg && tSeg && pSeg) {
                if (total > 0) {
                    lSeg.style.width = ((l / total) * 100).toFixed(2) + '%';
                    tSeg.style.width = ((t / total) * 100).toFixed(2) + '%';
                    pSeg.style.width = ((p / total) * 100).toFixed(2) + '%';
                } else {
                    lSeg.style.width = '0%';
                    tSeg.style.width = '0%';
                    pSeg.style.width = '0%';
                }
            }
            if (creditRatioEl) {
                creditRatioEl.textContent = credits > 0
                    ? '1 : ' + (total / credits).toFixed(2)
                    : '—';
            }
            if (statusBannerEl) {
                var isValid = total > 0;
                statusBannerEl.className = isValid
                    ? 'fwms-badge fwms-badge-optimal w-100 justify-content-center py-2'
                    : 'fwms-badge fwms-badge-over w-100 justify-content-center py-2';
                if (validIconEl && invalidIconEl) {
                    validIconEl.classList.toggle('d-none', !isValid);
                    invalidIconEl.classList.toggle('d-none', isValid);
                }
                if (statusTextEl) {
                    statusTextEl.textContent = isValid
                        ? 'Valid L-T-P Total > 0'
                        : 'Total weekly hours must be > 0';
                }
            }
        };

        [lInput, tInput, pInput, creditsInput].forEach(function (el) {
            if (el) {
                el.addEventListener('input', updateSummary);
                el.addEventListener('change', updateSummary);
            }
        });
        updateSummary();
    }

    document.addEventListener('DOMContentLoaded', function () {
        initThemeToggle();
        initConfirmModal();
        initToasts();
        initErrorSummaryFocus();
        initDoubleSubmitGuard();
        initFocusTriggers();
        initErrorClearingOnInput();
        initSubjectHoursCalculator();
        initGuidedAllocationImpact();
        initReassignModal();
        initAutoSubmitControls();
        initPrintButtons();
        initWorkloadDistributionChart();
        initPasswordVisibilityToggle();
        initHistoryBackButtons();
        initMoveDeptModal();
        initDepartmentModal();
        initLiveFilter();
    });

    function initHistoryBackButtons() {
        document.querySelectorAll('[data-history-back]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                window.history.back();
            });
        });
    }

    function initPasswordVisibilityToggle() {
        document.querySelectorAll('[data-password-toggle]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                var targetId = btn.getAttribute('data-target-input');
                var input = targetId ? document.getElementById(targetId) : null;
                if (!input) {
                    return;
                }
                var show = input.type === 'password';
                input.type = show ? 'text' : 'password';
                btn.setAttribute('aria-pressed', String(show));
                btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
                var eyeShow = btn.querySelector('[data-eye-icon="show"]');
                var eyeHide = btn.querySelector('[data-eye-icon="hide"]');
                if (eyeShow && eyeHide) {
                    eyeShow.classList.toggle('d-none', show);
                    eyeHide.classList.toggle('d-none', !show);
                }
            });
        });
    }

    function initPrintButtons() {
        document.querySelectorAll('[data-print-trigger]').forEach(function (btn) {
            btn.addEventListener('click', function () {
                window.print();
            });
        });
    }

    function initWorkloadDistributionChart() {
        var canvas = document.getElementById('fwmsWorkloadChart');
        if (!canvas || typeof Chart === 'undefined') {
            return;
        }
        var dataRows = Array.from(document.querySelectorAll('[data-chart-row]'));
        if (dataRows.length === 0) {
            return;
        }

        var labels = dataRows.map(function (row) { return row.getAttribute('data-dept') || ''; });
        var underCounts = dataRows.map(function (row) { return parseInt(row.getAttribute('data-under') || '0', 10); });
        var optCounts = dataRows.map(function (row) { return parseInt(row.getAttribute('data-optimal') || '0', 10); });
        var overCounts = dataRows.map(function (row) { return parseInt(row.getAttribute('data-over') || '0', 10); });

        var readChartTokens = function () {
            var styles = getComputedStyle(document.documentElement);
            var get = function (name, fallback) {
                var val = styles.getPropertyValue(name);
                return val ? val.trim() : fallback;
            };
            return {
                underColor: get('--status-under-text', '#0369A1'),
                optColor: get('--status-optimal-text', '#15803D'),
                overColor: get('--status-over-text', '#B91C1C'),
                textColor: get('--color-text', '#0F172A'),
                mutedText: get('--color-text-muted', '#475569'),
                gridColor: get('--color-border-subtle', '#E2E8F0'),
                surfaceColor: get('--color-surface', '#FFFFFF')
            };
        };

        var prefersReducedMotion = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
        var t = readChartTokens();

        var chart = new Chart(canvas.getContext('2d'), {
            type: 'bar',
            data: {
                labels: labels,
                datasets: [
                    {
                        label: 'Under-loaded (<70%)',
                        data: underCounts,
                        backgroundColor: t.underColor,
                        borderRadius: 4,
                        maxBarThickness: 28
                    },
                    {
                        label: 'Optimal (70–100%)',
                        data: optCounts,
                        backgroundColor: t.optColor,
                        borderRadius: 4,
                        maxBarThickness: 28
                    },
                    {
                        label: 'Overloaded (>100%)',
                        data: overCounts,
                        backgroundColor: t.overColor,
                        borderRadius: 4,
                        maxBarThickness: 28
                    }
                ]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                animation: prefersReducedMotion ? false : { duration: 250 },
                plugins: {
                    legend: {
                        position: 'top',
                        align: 'start',
                        labels: {
                            color: t.textColor,
                            boxWidth: 12,
                            boxHeight: 12,
                            usePointStyle: true,
                            pointStyle: 'rectRounded',
                            padding: 16
                        }
                    },
                    tooltip: {
                        backgroundColor: t.surfaceColor,
                        titleColor: t.textColor,
                        bodyColor: t.textColor,
                        borderColor: t.gridColor,
                        borderWidth: 1
                    }
                },
                scales: {
                    x: {
                        grid: { display: false },
                        ticks: { color: t.mutedText, font: { weight: '600' } }
                    },
                    y: {
                        beginAtZero: true,
                        ticks: {
                            stepSize: 1,
                            precision: 0,
                            color: t.mutedText
                        },
                        grid: { color: t.gridColor }
                    }
                }
            }
        });

        window.addEventListener('fwms:themechange', function () {
            var next = readChartTokens();
            chart.data.datasets[0].backgroundColor = next.underColor;
            chart.data.datasets[1].backgroundColor = next.optColor;
            chart.data.datasets[2].backgroundColor = next.overColor;
            chart.options.plugins.legend.labels.color = next.textColor;
            chart.options.plugins.tooltip.backgroundColor = next.surfaceColor;
            chart.options.plugins.tooltip.titleColor = next.textColor;
            chart.options.plugins.tooltip.bodyColor = next.textColor;
            chart.options.plugins.tooltip.borderColor = next.gridColor;
            chart.options.scales.x.ticks.color = next.mutedText;
            chart.options.scales.y.ticks.color = next.mutedText;
            chart.options.scales.y.grid.color = next.gridColor;
            chart.update('none');
        });
    }

    function initAutoSubmitControls() {
        document.querySelectorAll('select[data-auto-submit-form]').forEach(function (selectEl) {
            selectEl.addEventListener('change', function () {
                var targetForm = selectEl.form || document.querySelector(selectEl.getAttribute('data-auto-submit-form'));
                if (targetForm) {
                    targetForm.submit();
                }
            });
        });
    }

    function initGuidedAllocationImpact() {
        var panel = document.querySelector('[data-allocation-impact-panel]');
        if (!panel) {
            return;
        }
        var currentHours = parseInt(panel.getAttribute('data-current-hours') || '0', 10);
        var maxHours = parseInt(panel.getAttribute('data-max-hours') || '0', 10);
        var underThresh = parseFloat(panel.getAttribute('data-under-threshold') || '70');
        var optimalThresh = parseFloat(panel.getAttribute('data-optimal-threshold') || '100');
        var blockOver = panel.getAttribute('data-block-over') === 'true';

        var deltaBox = panel.querySelector('[data-impact-delta-box]');
        var deltaText = panel.querySelector('[data-impact-delta-text]');
        var projLabel = panel.querySelector('[data-impact-projected-text]');
        var projBar = panel.querySelector('[data-impact-projected-bar]');
        var guardBox = panel.querySelector('[data-impact-guard-box]');
        var guardText = panel.querySelector('[data-impact-guard-text]');

        var evaluateStatus = function (pct) {
            if (pct < underThresh) {
                return { key: 'under', label: 'Under-loaded' };
            }
            if (pct <= optimalThresh) {
                return { key: 'optimal', label: 'Optimal' };
            }
            return { key: 'over', label: 'Overloaded' };
        };

        var renderSelection = function (radio) {
            var addedHours = radio ? parseInt(radio.getAttribute('data-subject-hours') || '0', 10) : 0;
            var subjCode = radio ? (radio.getAttribute('data-subject-code') || '') : '';
            var subjName = radio ? (radio.getAttribute('data-subject-name') || '') : '';

            var projected = currentHours + addedHours;
            var pct = maxHours > 0 ? Math.round((projected * 1000) / maxHours) / 10 : 0;
            var barPct = Math.min(100, Math.max(0, pct));
            var status = evaluateStatus(pct);
            var exceeds = maxHours > 0 && projected > maxHours;

            if (deltaBox && deltaText) {
                if (radio && subjCode) {
                    deltaBox.classList.remove('d-none');
                    deltaText.textContent = '+' + addedHours + ' hrs (' + subjCode + ' — ' + subjName + ')';
                } else {
                    deltaBox.classList.add('d-none');
                }
            }
            if (projLabel) {
                projLabel.textContent = projected + ' / ' + maxHours + ' hrs (' + pct.toFixed(1) + '% ' + status.label + ')';
            }
            if (projBar) {
                projBar.style.width = barPct + '%';
                projBar.className = 'fwms-progress-fill ' + status.key;
            }
            if (guardBox && guardText) {
                if (exceeds) {
                    var excess = projected - maxHours;
                    guardBox.className = 'fwms-badge fwms-badge-over w-100 justify-content-start py-2 px-3 text-wrap';
                    guardText.textContent = blockOver
                        ? 'Policy Guard: Exceeds ' + maxHours + ' hrs limit by ' + excess + ' hr(s). Submission will be blocked.'
                        : 'Warning: Exceeds ' + maxHours + ' hrs limit by ' + excess + ' hr(s).';
                } else {
                    guardBox.className = 'fwms-badge fwms-badge-optimal w-100 justify-content-start py-2 px-3 text-wrap';
                    guardText.textContent = radio
                        ? 'Within capacity: ' + (maxHours - projected) + ' hr(s) headroom remaining after allocation.'
                        : 'Policy Guard: Allocations exceeding 100% capacity are blocked automatically.';
                }
            }
        };

        var radios = document.querySelectorAll('input[name="subjectId"][data-subject-hours]');
        var checked = null;
        radios.forEach(function (r) {
            if (r.checked) {
                checked = r;
            }
            r.addEventListener('change', function () {
                if (r.checked) {
                    renderSelection(r);
                }
            });
        });
        renderSelection(checked);
    }

    function initReassignModal() {
        var modalEl = document.getElementById('fwmsReassignModal');
        if (!modalEl || typeof bootstrap === 'undefined') {
            return;
        }
        var modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        var subjectLabelEl = modalEl.querySelector('[data-reassign-subject]');
        var holderLabelEl = modalEl.querySelector('[data-reassign-current-holder]');
        var formEl = modalEl.querySelector('[data-reassign-form]');
        var selectEl = modalEl.querySelector('[data-reassign-select]');
        var redirectToInput = modalEl.querySelector('[data-reassign-redirect-to]');
        var sourceFacultyInput = modalEl.querySelector('[data-reassign-source-faculty]');
        var deptIdInput = modalEl.querySelector('[data-reassign-department-id]');
        var yearInput = modalEl.querySelector('[data-reassign-academic-year]');
        var sectionInput = modalEl.querySelector('[data-reassign-section]');
        var lastTrigger = null;

        document.addEventListener('click', function (evt) {
            var trigger = evt.target.closest('[data-reassign-trigger]');
            if (!trigger) {
                return;
            }
            evt.preventDefault();
            lastTrigger = trigger;

            if (subjectLabelEl) {
                subjectLabelEl.textContent = trigger.getAttribute('data-reassign-subject') || '';
            }
            if (holderLabelEl) {
                holderLabelEl.textContent = trigger.getAttribute('data-reassign-holder') || '';
            }
            if (formEl) {
                formEl.setAttribute('action', trigger.getAttribute('data-reassign-action') || '#');
            }
            if (redirectToInput) {
                redirectToInput.value = trigger.getAttribute('data-reassign-redirect') || 'list';
            }
            if (sourceFacultyInput) {
                sourceFacultyInput.value = trigger.getAttribute('data-reassign-source-faculty') || '';
            }
            if (deptIdInput) {
                deptIdInput.value = trigger.getAttribute('data-reassign-department-id') || '';
            }
            if (yearInput) {
                yearInput.value = trigger.getAttribute('data-reassign-academic-year') || '';
            }
            if (sectionInput) {
                sectionInput.value = trigger.getAttribute('data-reassign-section') || '';
            }
            var currentFacultyId = trigger.getAttribute('data-reassign-current-faculty-id');
            if (selectEl) {
                Array.from(selectEl.options).forEach(function (opt) {
                    opt.disabled = Boolean(currentFacultyId && opt.value === currentFacultyId);
                    if (opt.disabled && opt.selected) {
                        opt.selected = false;
                    }
                });
                selectEl.value = '';
            }

            modal.show();
        });

        modalEl.addEventListener('hidden.bs.modal', function () {
            if (lastTrigger && typeof lastTrigger.focus === 'function') {
                lastTrigger.focus();
            }
            lastTrigger = null;
        });
    }

    function initMoveDeptModal() {
        var modalEl = document.getElementById('fwmsMoveDeptModal');
        if (!modalEl || typeof bootstrap === 'undefined') {
            return;
        }
        var modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        var formEl = modalEl.querySelector('[data-move-dept-form]');
        var teacherEl = modalEl.querySelector('[data-move-dept-teacher]');
        var selectEl = modalEl.querySelector('[data-move-dept-select]');
        var redirectInput = modalEl.querySelector('[data-move-dept-redirect-to]');
        var sourceInput = modalEl.querySelector('[data-move-dept-source]');
        var lastTrigger = null;

        document.addEventListener('click', function (evt) {
            var trigger = evt.target.closest('[data-move-dept-trigger]');
            if (!trigger) {
                return;
            }
            evt.preventDefault();
            lastTrigger = trigger;

            if (formEl) {
                formEl.setAttribute('action', trigger.getAttribute('data-move-dept-action') || '#');
            }
            if (teacherEl) {
                teacherEl.textContent = trigger.getAttribute('data-move-dept-teacher') || '';
            }
            if (selectEl) {
                selectEl.value = trigger.getAttribute('data-move-dept-current') || '';
            }
            if (redirectInput) {
                redirectInput.value = trigger.getAttribute('data-move-dept-redirect') || 'list';
            }
            if (sourceInput) {
                sourceInput.value = trigger.getAttribute('data-move-dept-source') || '';
            }
            modal.show();
        });

        modalEl.addEventListener('hidden.bs.modal', function () {
            if (lastTrigger && typeof lastTrigger.focus === 'function') {
                lastTrigger.focus();
            }
            lastTrigger = null;
        });
    }

    function initDepartmentModal() {
        var modalEl = document.getElementById('fwmsDeptModal');
        if (!modalEl || typeof bootstrap === 'undefined') {
            return;
        }
        var modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        var titleEl = modalEl.querySelector('[data-dept-modal-title]');
        var formEl = modalEl.querySelector('[data-dept-modal-form]');
        var codeInput = modalEl.querySelector('#modalDeptCode');
        var nameInput = modalEl.querySelector('#modalDeptName');
        var hodInput = modalEl.querySelector('#modalDeptHod');
        var submitBtn = modalEl.querySelector('[data-dept-modal-submit]');
        var lastTrigger = null;

        document.addEventListener('click', function (evt) {
            var trigger = evt.target.closest('[data-dept-modal-trigger]');
            if (!trigger) {
                return;
            }
            evt.preventDefault();
            lastTrigger = trigger;

            var isEdit = trigger.getAttribute('data-dept-mode') === 'edit';
            if (titleEl) {
                titleEl.textContent = isEdit ? 'Edit Department' : 'Add Department';
            }
            if (submitBtn) {
                submitBtn.textContent = isEdit ? 'Save Changes' : 'Add Department';
            }
            if (formEl) {
                formEl.setAttribute('action', trigger.getAttribute('data-dept-action') || '#');
            }
            if (codeInput) {
                codeInput.value = trigger.getAttribute('data-dept-code') || '';
            }
            if (nameInput) {
                nameInput.value = trigger.getAttribute('data-dept-name') || '';
            }
            if (hodInput) {
                hodInput.value = trigger.getAttribute('data-dept-hod') || '';
            }
            modal.show();
        });

        modalEl.addEventListener('shown.bs.modal', function () {
            if (codeInput && typeof codeInput.focus === 'function') {
                codeInput.focus();
            }
        });

        modalEl.addEventListener('hidden.bs.modal', function () {
            if (lastTrigger && typeof lastTrigger.focus === 'function') {
                lastTrigger.focus();
            }
            lastTrigger = null;
        });
    }

    function initLiveFilter() {
        document.querySelectorAll('[data-live-filter-input]').forEach(function (input) {
            var targetSelector = input.getAttribute('data-live-filter-target');
            var emptyEl = document.querySelector('[data-live-filter-empty]');
            if (!targetSelector) {
                return;
            }
            var items = Array.from(document.querySelectorAll(targetSelector));
            var applyFilter = function () {
                var query = (input.value || '').trim().toLowerCase();
                var visibleCount = 0;
                items.forEach(function (item) {
                    var hay = (item.getAttribute('data-filter-text') || item.textContent || '').toLowerCase();
                    var matches = query.length === 0 || hay.indexOf(query) !== -1;
                    item.classList.toggle('d-none', !matches);
                    if (matches) {
                        visibleCount += 1;
                    }
                });
                if (emptyEl) {
                    emptyEl.classList.toggle('d-none', visibleCount > 0);
                }
            };
            input.addEventListener('input', applyFilter);
            input.addEventListener('search', applyFilter);
        });
    }
})();
