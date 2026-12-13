@import com.katkar.devconf.organizer.OrganizerDashboard
@param OrganizerDashboard dashboard
@param String decided = null
@param com.katkar.devconf.github.SyncResult sync = null
@template.layout.page(title = "Dashboard · " + dashboard.conference().name(), active = "organizer", content = @`
<main class="wrap dashboard">
    <div class="form-intro">
        <span class="pill pill-${dashboard.cfp().style()}">${dashboard.cfp().text()}</span>
        <h1>Dashboard</h1>
        <p class="lede">${dashboard.conference().name()} · the call for papers at a glance, and the talks that need your decision.</p>
    </div>

    @if(decided != null)
        <div class="success" role="status">${decided}</div>
    @endif

    <div class="stats">
        @for(var count : dashboard.counts())
            <div class="stat stat-${count.status().css()}">
                <span class="stat-number">${count.count()}</span>
                <span class="stat-label">${count.label()}</span>
            </div>
        @endfor
    </div>

    <section aria-labelledby="to-decide">
        <div class="section-head">
            <h2 id="to-decide">Needs a decision</h2>
        </div>
        @if(dashboard.toDecide().isEmpty())
            <p class="empty-state">Nothing to review. Every talk has a decision.</p>
        @else
            <div class="talks">
                @for(var item : dashboard.toDecide())
                    !{var s = item.submission();}
                    <article class="talk review track-${s.track().css()}">
                        <div class="talk-meta">
                            <span class="dot"></span>${s.track().label()}
                            <span class="format-tag">${s.format().label()}</span>
                            <span>${s.level().label()}</span>
                            <span class="status status-${s.status().css()}">${s.status().label()}</span>
                        </div>
                        <h3>${s.title()}</h3>
                        <p class="review-by">${item.speaker().name()} · ${item.speaker().headline()} · submitted ${item.submittedOn()}</p>
                        <p>${s.description()}</p>
                        <div class="review-actions">
                            <form method="post" action="/organizer/submissions/${s.id()}/accept">
                                @template.tags.csrf()
                                <button class="btn btn-dark btn-small" type="submit">Accept</button>
                            </form>
                            <form method="post" action="/organizer/submissions/${s.id()}/reject">
                                @template.tags.csrf()
                                <button class="btn btn-small" type="submit">Reject</button>
                            </form>
                        </div>
                    </article>
                @endfor
            </div>
        @endif
    </section>

    <section aria-labelledby="github-sync" class="sync">
        <div class="section-head">
            <h2 id="github-sync">Refresh speakers from GitHub</h2>
        </div>
        <p class="sync-intro">Pull each speaker's name, company, bio, and avatar from GitHub.</p>
        <div class="review-actions">
            <form method="post" action="/organizer/github/refresh">
                @template.tags.csrf()
                <input type="hidden" name="mode" value="ONE_AT_A_TIME">
                <button class="btn btn-small" type="submit">Refresh one at a time</button>
            </form>
            <form method="post" action="/organizer/github/refresh">
                @template.tags.csrf()
                <input type="hidden" name="mode" value="VIRTUAL_THREADS">
                <button class="btn btn-dark btn-small" type="submit">Refresh with virtual threads</button>
            </form>
        </div>
        @if(sync != null)
            <dl class="sync-result" role="status">
                <div><dt>Mode</dt><dd>${sync.mode().label()}</dd></div>
                <div><dt>Took</dt><dd>${sync.tookLabel()}</dd></div>
                <div><dt>Speakers</dt><dd>${sync.speakers()}</dd></div>
                <div><dt>Updated</dt><dd>${sync.updated()}</dd></div>
                <div><dt>Retries</dt><dd>${sync.retried()}</dd></div>
                <div><dt>Failed</dt><dd>${sync.failed()}</dd></div>
                <div><dt>Most at once</dt><dd>${sync.peak()}</dd></div>
            </dl>
        @endif
    </section>
</main>
`)
