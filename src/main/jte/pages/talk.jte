@import com.katkar.devconf.schedule.Talks.TalkDetail
@param TalkDetail talk
!{var s = talk.submission();}
@template.layout.page(title = s.title() + " · DevCon", active = "schedule", content = @`
<main class="wrap talk-page track-${s.track().css()}">
    <a class="back" href="/schedule?day=${talk.date()}">← ${talk.day()} schedule</a>

    <div class="talk-layout">
        <article class="talk-main">
            <div class="talk-meta">
                <span class="dot"></span>${s.track().label()}
                <span class="format-tag">${s.format().label()}</span>
                <span>${s.level().label()}</span>
            </div>
            <h1 class="talk-title">${s.title()}</h1>
            <p class="talk-description">${s.description()}</p>

            @for(var speaker : talk.speakers())
            <a class="talk-speaker" href="/speakers/${speaker.id()}">
                @template.tags.avatar(speaker = speaker)
                <span class="talk-speaker-copy">
                    <span class="speaker-name">${speaker.name()}</span>
                    <span class="speaker-headline">${speaker.headline()}</span>
                    @if(speaker.bio() != null)
                        <span class="talk-speaker-bio">${speaker.bio()}</span>
                    @endif
                </span>
            </a>
            @endfor
        </article>

        <aside class="aside">
            <div class="when">
                <h2>When and where</h2>
                <p><strong>${talk.day()}</strong><br>${talk.time()}</p>
                <p><strong>${talk.room()}</strong></p>
            </div>

            <pre class="code"><span class="v">GET</span> /talks/${s.id()}
<span class="ok">200 OK</span>
Content-Type: text/html</pre>

            @if(!talk.alsoNow().isEmpty())
                <div class="also">
                    <h2>Also at this time</h2>
                    @for(var other : talk.alsoNow())
                        <a class="also-talk track-${other.track().css()}" href="/talks/${other.id()}">
                            <span class="track-label"><span class="dot"></span>${other.track().label()} · ${other.room()}</span>
                            <strong>${other.title()}</strong>
                            <span>${other.speaker()}</span>
                        </a>
                    @endfor
                </div>
            @endif
        </aside>
    </div>
</main>
`)
