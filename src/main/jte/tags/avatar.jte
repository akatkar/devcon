@import com.katkar.devconf.speaker.Speaker
@param Speaker speaker
<span class="avatar ${speaker.id() % 2 == 0 ? "alt" : null}" aria-hidden="true">
    @if(speaker.avatarUrl() != null)<img src="${speaker.avatarUrl()}" alt="">@else${speaker.initials()}@endif
</span>
