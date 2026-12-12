@param boolean failed
@template.layout.page(title = "Log in · VegaCon", active = "login", content = @`
<main class="wrap form-page">
    <div class="form-main">
        <div class="form-intro">
            <h1>Log in</h1>
            <p class="lede">Speakers log in to submit talks. Attendees log in to get a ticket.</p>
        </div>

        @if(failed)
            <div class="alert" role="alert">
                <span class="bang" aria-hidden="true">!</span>
                <span class="alert-title">That username and password don't match</span>
                <ul><li>Check both and try again. The demo logins are on the right.</li></ul>
            </div>
        @endif

        <form class="form-main login-form" method="post" action="/login">
            @template.tags.csrf()
            <div class="field">
                <label for="username">Username</label>
                <input class="input ${failed ? "invalid" : null}" id="username" name="username" autocomplete="username" required autofocus>
                <span class="hint">Speakers use their GitHub username.</span>
            </div>
            <div class="field">
                <label for="password">Password</label>
                <input class="input ${failed ? "invalid" : null}" id="password" name="password" type="password" autocomplete="current-password" required>
            </div>
            <div class="form-actions">
                <button class="btn btn-dark" type="submit">Log in</button>
            </div>
        </form>
    </div>

    <aside class="aside">
        <div class="rules demo-logins">
            <h2>Demo logins</h2>
            <p>VegaCon is a demo, so these accounts are open to everyone.</p>
            <dl>
                <div><dt>Speaker</dt><dd><code>lenak</code> / <code>lenak</code></dd><dd class="what">Submit talks to the call for papers</dd></div>
                <div><dt>Attendee</dt><dd><code>jordan</code> / <code>jordan</code></dd><dd class="what">Get a ticket</dd></div>
                <div><dt>Organizer</dt><dd><code>dvega</code> / <code>dvega</code></dd><dd class="what">Run the conference, plus everything speakers and attendees can do</dd></div>
            </dl>
        </div>
    </aside>
</main>
`)
