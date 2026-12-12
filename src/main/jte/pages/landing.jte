@import com.katkar.devconf.conference.Conference
@import com.katkar.devconf.home.TrackSummary
@import java.util.List
@param Conference conference
@param List<TrackSummary> tracks
@template.layout.page(title = conference.name(), content = @`
<main class="wrap">
    <section class="hero">
        <div class="hero-copy">
            <h1 class="display">${conference.name()}</h1>
            <p>The conference for Spring and Java developers.<br>${conference.venue()}, ${conference.city()}.</p>
            <div class="hero-actions">
                <a class="btn btn-primary" href="/schedule">See the schedule</a>
                <a class="btn" href="/speakers">Meet the speakers</a>
            </div>
        </div>
    </section>

    <section class="section" aria-labelledby="tracks">
        <div class="section-head"><h2 id="tracks">${tracks.size()} tracks</h2></div>
        <div class="tracks">
            @for(var summary : tracks)
                <div class="track-card track-${summary.track().css()}">
                    <h3><span class="dot"></span>${summary.track().label()}</h3>
                    <p>${summary.track().blurb()}</p>
                    <a href="/schedule?track=${summary.track().name()}">${summary.sessions()} ${summary.sessions() == 1 ? "session" : "sessions"} →</a>
                </div>
            @endfor
        </div>
    </section>
</main>
`)
