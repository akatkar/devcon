@param Integer status = 500
@param String error = "Something went wrong"
!{var title = switch (status) {
    case 400 -> "That request didn't look right";
    case 404 -> "Page not found";
    default -> error;
};}
@template.layout.page(title = title + " · VegaCon", content = @`
<main class="wrap">
    <div class="page-head single">
        <div>
            <h1>${title}</h1>
            <p class="lede">
                @if(status == 400)
                    Check the address and try again.
                @elseif(status == 404)
                    There's nothing at this address.
                @else
                    The server hit a problem (${status}).
                @endif
                <a href="/">Back to VegaCon</a>
            </p>
        </div>
    </div>
    <div class="section"></div>
</main>
`)
