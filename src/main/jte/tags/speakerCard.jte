@import com.katkar.devconf.schedule.Lineup.SpeakerCard
@param SpeakerCard card
<a class="speaker" href="/speakers/${card.speaker().id()}">
    @template.tags.avatar(speaker = card.speaker())
    <span class="speaker-name">${card.speaker().name()}</span>
    <span class="speaker-headline">${card.speaker().headline()}</span>
    <span class="track-label track-${card.track().css()}"><span class="dot"></span>${card.track().label()}</span>
</a>
