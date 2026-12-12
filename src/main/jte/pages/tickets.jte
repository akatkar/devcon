@param String username = null
@template.layout.page(title = "Tickets · VegaCon", content = @`
<main class="wrap form-page">
    <div class="form-main">
        <div class="form-intro">
            <span class="pill pill-upcoming">Demo conference</span>
            <h1>There's no ticket to buy</h1>
            <p class="lede">
                @if(username != null)Thanks for stopping by, ${username}. @endif
                VegaCon 2027 isn't a real event. It's the demo app for the Spring Boot 4 Crash Course,
                built one feature at a time on camera. The speakers, talks, sponsors, and prices are all made up.
            </p>
        </div>

        <div class="next-steps">
            <a class="next-step" href="https://www.youtube.com/@danvega">
                <strong>Watch the course</strong>
                <span>See VegaCon built from start.spring.io to a secured app, one Spring Boot 4 feature at a time.</span>
            </a>
            <a class="next-step" href="https://github.com/danvega/vegacon">
                <strong>Get the code</strong>
                <span>Everything on this site is in the repo: the JTE templates, the security setup, and the tests.</span>
            </a>
        </div>

        <section aria-labelledby="learn">
            <h2 id="learn" class="learn-title">Keep learning</h2>
            <ul class="resources">
                <li><a href="https://docs.spring.io/spring-boot/">Spring Boot reference</a><span>Everything Boot does for you, and how to change it</span></li>
                <li><a href="https://docs.spring.io/spring-framework/reference/">Spring Framework reference</a><span>The web layer, validation, and more</span></li>
                <li><a href="https://docs.spring.io/spring-framework/reference/web/webmvc-versioning.html">API versioning</a><span>New in Spring Framework 7</span></li>
                <li><a href="https://docs.spring.io/spring-security/reference/">Spring Security reference</a><span>Login, roles, and CSRF</span></li>
                <li><a href="https://docs.spring.io/spring-data/relational/reference/jdbc.html">Spring Data JDBC</a><span>Records, aggregates, and SQL you can read</span></li>
                <li><a href="https://www.danvega.dev/blog/jackson-3-spring-boot-4">Jackson 3 in Spring Boot 4</a><span>The new JsonMapper, on danvega.dev</span></li>
                <li><a href="https://jspecify.dev">JSpecify</a> and <a href="https://github.com/uber/NullAway">NullAway</a><span>Null safety, checked when you compile</span></li>
                <li><a href="https://jte.gg">JTE</a><span>The Java Template Engine behind these pages</span></li>
                <li><a href="https://java.testcontainers.org">Testcontainers</a><span>A real Postgres in every test</span></li>
                <li><a href="https://spring.io/guides">Spring guides</a> and <a href="https://start.spring.io">start.spring.io</a><span>Start your own project</span></li>
            </ul>
        </section>
    </div>

    <aside class="aside">
        <div class="rules">
            <h2>About VegaCon</h2>
            <p>VegaCon 2027 is a fictional Spring and Java conference in Cleveland, OH.</p>
            <p>It's built by <a href="https://www.danvega.dev">Dan Vega</a> for the Spring Boot 4 Crash Course.</p>
            <p><a href="/">Back to the conference</a></p>
        </div>
    </aside>
</main>
`)
