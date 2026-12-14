// Ask VegaCon: the chat in the lower right of every page (markup in tags/ask.jte).
// Questions go to POST /ask with the page's CSRF token. The conversation is kept in
// sessionStorage, so it survives clicking a link to a talk.
(() => {
    const root = document.querySelector('[data-ask]');
    if (!root) return;
    const toggle = root.querySelector('.ask-toggle');
    const panel = root.querySelector('.ask-panel');
    const log = root.querySelector('.ask-log');
    const suggest = root.querySelector('.ask-suggest');
    const form = root.querySelector('.ask-form');
    const input = form.querySelector('input');
    const send = form.querySelector('button');
    const size = root.querySelector('.ask-size');
    const csrf = {
        header: document.querySelector('meta[name=_csrf_header]')?.content,
        token: document.querySelector('meta[name=_csrf]')?.content,
    };
    const KEY = 'ask-vegacon';
    const SORRY = "I can't answer right now. Please try again in a minute.";
    // Paths the assistant links to: /talks/12, /speakers/4, /schedule, /schedule?day=2027-06-09
    const LINK = /(\/(?:talks|speakers)\/\d+|\/schedule(?:\?day=\d{4}-\d{2}-\d{2})?)/;

    let state = { open: false, messages: [] };
    try { state = JSON.parse(sessionStorage.getItem(KEY)) || state; } catch { /* private window */ }
    const save = () => { try { sessionStorage.setItem(KEY, JSON.stringify(state)); } catch { /* ignore */ } };

    // Plain text from the model becomes paragraphs, "- " lists, and links. No innerHTML.
    function format(text) {
        const out = document.createDocumentFragment();
        let list = null;
        for (const line of text.split('\n')) {
            if (!line.trim()) { list = null; continue; }
            const item = line.match(/^\s*[-*•]\s+(.*)$/);
            let el;
            if (item) {
                if (!list) { list = document.createElement('ul'); out.append(list); }
                el = document.createElement('li');
                list.append(el);
            } else {
                list = null;
                el = document.createElement('p');
                out.append(el);
            }
            for (const [i, part] of (item ? item[1] : line).split(LINK).entries()) {
                if (i % 2) {
                    const a = document.createElement('a');
                    a.href = part;
                    a.textContent = part.startsWith('/talks') ? 'See the talk' : part.startsWith('/speakers') ? 'See the speaker' : 'See the schedule';
                    el.append(a);
                } else {
                    el.append(part.replace(/\(\s*\)/g, ''));
                }
            }
        }
        return out;
    }

    function add(from, text, remember = true) {
        const li = document.createElement('li');
        li.className = `ask-msg ask-${from}`;
        li.append(format(text));
        log.append(li);
        log.scrollTop = log.scrollHeight;
        if (remember) { state.messages.push({ from, text }); save(); }
        suggest.hidden = state.messages.length > 0;
        return li;
    }

    function setOpen(open, focus = true) {
        panel.hidden = !open;
        toggle.setAttribute('aria-expanded', String(open));
        root.classList.toggle('is-open', open);
        state.open = open;
        save();
        if (open) {
            log.scrollTop = log.scrollHeight;
            if (focus) input.focus();
        }
    }

    let busy = false;

    // The expand button: a bigger panel for longer answers. Remembered like the conversation.
    function setWide(wide) {
        root.classList.toggle('is-wide', wide);
        size.setAttribute('aria-pressed', String(wide));
        size.setAttribute('aria-label', wide ? 'Make Ask VegaCon smaller' : 'Make Ask VegaCon bigger');
        size.title = wide ? 'Make smaller' : 'Make bigger';
        state.wide = wide;
        save();
        log.scrollTop = log.scrollHeight;
    }

    function headers() {
        const h = { 'Content-Type': 'application/json', Accept: 'application/json' };
        if (csrf.header && csrf.token) h[csrf.header] = csrf.token;
        return h;
    }

    // Forget the conversation here and on the server, and show the welcome message again
    function newChat() {
        if (busy) return;
        state.messages = [];
        save();
        log.querySelectorAll('.ask-msg').forEach((m, i) => { if (i > 0) m.remove(); });
        suggest.hidden = false;
        fetch('/ask', { method: 'DELETE', headers: headers() }).catch(() => { /* the next question starts fresh anyway */ });
        input.focus();
    }

    async function ask(question) {
        question = question.trim();
        if (!question || busy) return;
        add('you', question);
        input.value = '';
        // Keep the input usable, so a visitor can type the next question while this one runs
        busy = send.disabled = true;
        const typing = add('bot', 'Looking that up…', false);
        typing.classList.add('ask-typing');
        let answer = SORRY;
        try {
            const res = await fetch('/ask', { method: 'POST', headers: headers(), body: JSON.stringify({ question }) });
            if (res.status === 403) {
                answer = 'Your session expired. Reload the page and ask again.';
            } else {
                const data = await res.json().catch(() => null);
                if (data?.text) answer = data.text;
            }
        } catch { /* network error: keep the apology */ }
        typing.remove();
        add('bot', answer);
        busy = send.disabled = false;
    }

    state.messages.forEach(m => add(m.from, m.text, false));
    if (state.wide) setWide(true);
    // Reopen after following a link, but not on a phone, where the panel covers the page
    if (state.open && matchMedia('(min-width: 768px)').matches) setOpen(true, false);

    toggle.addEventListener('click', () => setOpen(panel.hidden));
    root.querySelector('.ask-new').addEventListener('click', newChat);
    size.addEventListener('click', () => setWide(!state.wide));
    root.querySelector('.ask-close').addEventListener('click', () => { setOpen(false); toggle.focus(); });
    panel.addEventListener('keydown', e => { if (e.key === 'Escape') { setOpen(false); toggle.focus(); } });
    suggest.addEventListener('click', e => { if (e.target.closest('button')) ask(e.target.closest('button').textContent); });
    // Any link with data-ask-open opens the chat, like "Open the chat" on the features page
    document.addEventListener('click', e => {
        if (e.target.closest('[data-ask-open]')) { e.preventDefault(); setOpen(true); }
    });
    form.addEventListener('submit', e => { e.preventDefault(); ask(input.value); });
})();
