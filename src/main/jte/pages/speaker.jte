@import com.katkar.devconf.schedule.Lineup.SpeakerProfile
@param SpeakerProfile profile
!{var speaker = profile.speaker();}
@template.layout.page(title = speaker.name() + " · DevCon", active = "speakers", content = @`
<main class="wrap profile">
    <a class="back" href="/speakers">← All speakers</a>

    <section class="profile-head">
        @template.tags.avatar(speaker = speaker)
        <div class="profile-copy">
            <h1>${speaker.name()}</h1>
            <p class="profile-headline">${speaker.headline()}</p>
            <div class="profile-tracks">
                @for(var track : profile.tracks())
                    <span class="track-label track-${track.css()}"><span class="dot"></span>${track.label()}</span>
                @endfor
            </div>
            @if(speaker.bio() != null)
                <p class="profile-bio">${speaker.bio()}</p>
            @endif
            @if(speaker.githubUsername() != null)
                <p class="profile-github"><span>GitHub</span> @${speaker.githubUsername()}</p>
            @endif
        </div>
    </section>

    <section class="section" aria-labelledby="talks">
        <div class="section-head">
            <h2 id="talks">${profile.talks().size() == 1 ? "Talk" : "Talks"} at ${profile.conferenceName()}</h2>
        </div>
        <div class="talks">
            @for(var talk : profile.talks())
                !{var s = talk.submission();}
                <article class="talk track-${s.track().css()}">
                    <div class="talk-meta">
                        <span class="dot"></span>${s.track().label()}
                        <span class="format-tag">${s.format().label()}</span>
                        <span>${s.level().label()}</span>
                    </div>
                    <h3><a href="/talks/${s.id()}">${s.title()}</a></h3>
                    <p>${s.description()}</p>
                    <a class="talk-when" href="/schedule?day=${talk.date()}">${talk.day()} · ${talk.time()} · ${talk.room()}</a>
                </article>
            @endfor
        </div>
    </section>
</main>
`)
