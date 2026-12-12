@import com.katkar.devconf.submission.CfpPage
@import com.katkar.devconf.submission.Level
@import com.katkar.devconf.submission.TalkForm
@import com.katkar.devconf.submission.Track
@param CfpPage page
!{var form = page.form();}
!{var titleProblem = page.problem("title");}
!{var descriptionProblem = page.problem("description");}
@template.layout.page(title = "Submit a talk · " + page.conference().name(), active = "cfp", content = @`
<main class="wrap form-page">
    <div class="form-main">
        <div class="form-intro">
            <span class="pill pill-${page.badge().style()}">${page.badge().text()}</span>
            <h1>Submit a talk</h1>
            @if(page.open())
                <p class="lede">Send your proposal for the organizer to review.</p>
            @endif
        </div>

        @if(page.open())
            @if(!page.problems().isEmpty())
                <div class="alert" role="alert">
                    <span class="bang" aria-hidden="true">!</span>
                    <span class="alert-title">Fix ${page.problems().size()} ${page.problems().size() == 1 ? "problem" : "problems"} before you submit</span>
                    <ul>
                        @for(var problem : page.problems())
                            <li>
                                @if(problem.field() != null)
                                    <a href="#${problem.field()}">${problem.summary()}</a>
                                @else
                                    <strong>${problem.summary()}.</strong> ${problem.detail()}
                                @endif
                            </li>
                        @endfor
                    </ul>
                </div>
            @endif

            <form class="form-main" method="post" action="/cfp" novalidate>
                @template.tags.csrf()
                <div class="field">
                    <label for="title">Title</label>
                    <input class="input ${titleProblem != null ? "invalid" : null}" id="title" name="title" value="${form.title()}"
                           aria-invalid="${titleProblem != null ? "true" : null}" aria-describedby="title-hint">
                    @if(titleProblem != null)
                        <div class="field-error" id="title-hint"><span class="msg"><span class="bang small" aria-hidden="true">!</span>${titleProblem.detail()}</span></div>
                    @else
                        <span class="hint" id="title-hint">@if(form.titleLength() > 0)${form.titleLength()} of ${TalkForm.TITLE_MAX} characters@elseUp to ${TalkForm.TITLE_MAX} characters@endif</span>
                    @endif
                </div>

                <div class="field">
                    <label for="description">Description</label>
                    <textarea class="input ${descriptionProblem != null ? "invalid" : null}" id="description" name="description" rows="6"
                              aria-invalid="${descriptionProblem != null ? "true" : null}" aria-describedby="description-hint">${form.description()}</textarea>
                    @if(descriptionProblem != null)
                        <div class="field-error" id="description-hint">
                            <span class="msg"><span class="bang small" aria-hidden="true">!</span>${descriptionProblem.detail()}</span>
                            <span class="count">${form.descriptionLength()} / ${descriptionProblem.code().equals("TOO_LONG") ? TalkForm.DESCRIPTION_MAX : TalkForm.DESCRIPTION_MIN}</span>
                        </div>
                    @else
                        <span class="hint" id="description-hint">${TalkForm.DESCRIPTION_MIN} to 2,000 characters, so reviewers can judge it.</span>
                    @endif
                </div>

                <fieldset class="field group" id="track">
                    <legend class="label">Track</legend>
                    <div class="choices">
                        @for(var track : Track.values())
                            <label class="choice track-${track.css()}">
                                <input class="visually-hidden" type="radio" name="track" value="${track.name()}" checked="${form.track() == track}">
                                <span class="dot"></span>${track.label()}
                            </label>
                        @endfor
                    </div>
                    @if(page.problem("track") != null)
                        <div class="field-error"><span class="msg"><span class="bang small" aria-hidden="true">!</span>${page.problem("track").detail()}</span></div>
                    @endif
                </fieldset>

                <fieldset class="field group" id="format">
                    <legend class="label">Format</legend>
                    <div class="card-choices">
                        @for(var option : page.formats())
                            <label class="card-choice">
                                <input class="visually-hidden" type="radio" name="format" value="${option.format().name()}" checked="${form.format() == option.format()}">
                                <strong>${option.format().label()}</strong>
                                <span>${option.blurb()}</span>
                            </label>
                        @endfor
                    </div>
                    @if(page.problem("format") != null)
                        <div class="field-error"><span class="msg"><span class="bang small" aria-hidden="true">!</span>${page.problem("format").detail()}</span></div>
                    @endif
                </fieldset>

                <fieldset class="field group" id="level">
                    <legend class="label">Level</legend>
                    <div class="segment">
                        @for(var level : Level.values())
                            <label>
                                <input class="visually-hidden" type="radio" name="level" value="${level.name()}" checked="${form.level() == level}">
                                ${level.label()}
                            </label>
                        @endfor
                    </div>
                    @if(page.problem("level") != null)
                        <div class="field-error"><span class="msg"><span class="bang small" aria-hidden="true">!</span>${page.problem("level").detail()}</span></div>
                    @endif
                </fieldset>

                <div class="form-actions">
                    <button class="btn btn-dark" type="submit">Submit talk</button>
                </div>
            </form>
        @else
            <div class="notice">
                @if(page.badge().cfp() == com.katkar.devconf.conference.Cfp.CLOSED)
                    <h2>The call for papers closed on ${page.closedAt()}</h2>
                    <p>New talks can't be submitted. You have ${page.mySubmissions()} ${page.mySubmissions() == 1 ? "submission" : "submissions"}, and you'll hear back by ${page.replyBy()}.</p>
                @else
                    <h2>The call for papers isn't open yet</h2>
                    <p>Come back when it opens. You can read the schedule from last year in the meantime.</p>
                @endif
                <div class="actions">
                    <a class="btn btn-dark btn-small" href="/my/submissions">View my submissions</a>
                    <a class="btn btn-small" href="/schedule">See the schedule</a>
                </div>
            </div>
            <div class="field">
                <label for="title">Title</label>
                <input class="input" id="title" value="Submissions are closed" disabled>
            </div>
        @endif
    </div>

    <aside class="aside">
        <pre class="code"><span class="v">POST</span> /cfp
<span class="c">// Form submission, with login and CSRF token</span>
<span class="c">// Success: 302 Found</span>
<span class="c">// Location: /my/submissions</span>
<span class="c">// Invalid form or limit reached: 400 Bad Request</span>
<span class="c">// CFP not open: 409 Conflict</span></pre>
        @if(page.open())
            <div class="rules">
                <h2>Rules</h2>
                <p>Description: ${TalkForm.DESCRIPTION_MIN} to 2,000 characters.</p>
                <p>Up to ${page.maxSubmissions()} submissions per speaker. You have ${page.mySubmissions()}.</p>
                <p>The organizer reviews your proposal with your name attached.</p>
                <p>We reply to everyone by ${page.replyBy()}.</p>
            </div>
        @endif
    </aside>
</main>
`)
