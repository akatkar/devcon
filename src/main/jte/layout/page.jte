@import com.katkar.devconf.security.CurrentRequest
@import gg.jte.Content
@param String title
@param String active = ""
@param Content content
<%-- Worked out once per request by CurrentUserInterceptor, so the nav is the same on every page --%>
!{var user = CurrentRequest.user();}
!{var account = @`
    @if(user == null)
        <a href="/login" aria-current="${active.equals("login") ? "page" : null}">Log in</a>
    @else
        <form class="logout" method="post" action="/logout">
            @template.tags.csrf()
            <button class="btn btn-small" type="submit">Log out</button>
        </form>
    @endif
`;}
!{var links = @`
    <a href="/schedule" aria-current="${active.equals("schedule") ? "page" : null}">Schedule</a>
    <a href="/speakers" aria-current="${active.equals("speakers") ? "page" : null}">Speakers</a>
    <a href="/cfp" aria-current="${active.equals("cfp") ? "page" : null}">Call for papers</a>
    @if(CurrentRequest.hasRole("ORGANIZER"))
        <a href="/organizer" aria-current="${active.equals("organizer") ? "page" : null}">Dashboard</a>
    @endif
    @if(user != null && user.speaker())
        <a href="/my/submissions" aria-current="${active.equals("mine") ? "page" : null}">My submissions</a>
    @endif
`;}
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title}</title>
    <link rel="icon" type="image/svg+xml" href="/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Atkinson+Hyperlegible+Next:wght@400;700;800&family=JetBrains+Mono:wght@400;500;700&display=swap">
    <link rel="stylesheet" href="/css/vegacon.css">
    !{var csrf = CurrentRequest.csrf();}
    @if(csrf != null)
    <%-- For JavaScript that posts, like the Ask VegaCon chat --%>
        <meta name="_csrf" content="${csrf.getToken()}">
        <meta name="_csrf_header" content="${csrf.getHeaderName()}">
    @endif
</head>
<body>
<header class="nav">
    <div class="wrap">
        <a class="brand" href="/" aria-label="VegaCon home">
            <img class="brand-mark" src="/images/brand/vegacon-mark.svg" width="36" height="36" alt="">
            <span>VegaCon</span>
        </a>
        <nav class="nav-links" aria-label="Main">
            ${links}
            @if(user != null)
                <span class="me">
                    <span class="avatar" aria-hidden="true">@if(user.avatarUrl() != null)<img src="${user.avatarUrl()}" alt="">@else${user.initials()}@endif</span>
                    ${user.name()}
                </span>
            @endif
            ${account}
            @if(user == null)
                <a class="btn btn-dark btn-small" href="/tickets">Get a ticket</a>
            @endif
        </nav>
        <details class="menu">
            <summary>Menu</summary>
            <nav aria-label="Main">${links}${account}</nav>
        </details>
    </div>
</header>

${content}

<footer class="footer">
    <div class="wrap">
        <span>VegaCon 2027 · Lakeside Hall, Cleveland, OH</span>
    </div>
</footer>
@template.tags.ask()
<script src="/js/ask-vegacon.js" defer></script>
</body>
</html>
