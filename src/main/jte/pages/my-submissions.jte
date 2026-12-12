@import com.katkar.devconf.conference.Conference
@import com.katkar.devconf.speaker.Speaker
@import com.katkar.devconf.submission.Submission
@import java.util.List
@param Conference conference
@param Speaker me
@param List<Submission> submissions
@param String submitted = null
@template.layout.page(title = "My submissions · " + conference.name(), active = "mine", content = @`
<main class="wrap form-page">
    <div class="form-main">
        <div class="form-intro">
            <h1>My submissions</h1>
            <p class="lede">Your talks for ${conference.name()}.</p>
        </div>
        @if(submitted != null)
            <div class="success" role="status">Talk submitted: ${submitted}</div>
        @endif
        @if(submissions.isEmpty())
            <p>You haven't submitted a talk yet. <a href="/cfp">Submit one</a>.</p>
        @else
            <div class="talks">
                @for(var talk : submissions)
                    <article class="talk track-${talk.track().css()}">
                        <div class="talk-meta">
                            <span class="dot"></span>${talk.track().label()}
                            <span class="format-tag">${talk.format().label()}</span>
                            <span>${talk.level().label()}</span>
                            <span class="status status-${talk.status().css()}">${talk.status().label()}</span>
                        </div>
                        <h2>${talk.title()}</h2>
                        <p>${talk.description()}</p>
                    </article>
                @endfor
            </div>
        @endif
    </div>
    <aside class="aside">
        <a class="btn btn-dark" href="/cfp">Submit a talk</a>
    </aside>
</main>
`)
