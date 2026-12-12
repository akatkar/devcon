@import com.katkar.devconf.schedule.ScheduleView.Card
@param Card card
<a class="cell track-${card.track().css()}" href="/talks/${card.talkId()}">
    <div class="cell-meta">
        <span class="where"><span class="dot"></span>${card.track().label()}<span class="room-name"> · ${card.room()}</span></span>
        <span class="format-tag">${card.format().label()}</span>
    </div>
    <h3 class="cell-title">${card.title()}</h3>
    <div class="cell-foot"><span>${card.speaker()}</span><span class="level">${card.level().label()}</span></div>
</a>
