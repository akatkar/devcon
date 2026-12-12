@import com.katkar.devconf.schedule.ScheduleView
@import com.katkar.devconf.schedule.ScheduleView.Pause
@import com.katkar.devconf.schedule.ScheduleView.Plenary
@import com.katkar.devconf.schedule.ScheduleView.Slot
@import com.katkar.devconf.submission.Track
@param ScheduleView schedule
@template.layout.page(title = "Schedule · DevCon", active = "schedule", content = @`
<main class="wrap">
    <div class="page-head">
        <div>
            <h1>Schedule</h1>
            <p class="lede">Three rooms, two conference days and a workshop day. All times are ${schedule.zoneName()}.</p>
        </div>
        <pre class="code"><span class="v">GET</span> ${schedule.link(schedule.day(), schedule.track(), schedule.format())}
<span class="ok">200 OK</span> · text/html
${schedule.sessionCount()} sessions on this day · ${schedule.rooms().size()} rooms</pre>
    </div>

    <nav class="days" aria-label="Days">
        @for(var d : schedule.days())
            <a class="day" href="${schedule.link(d.date(), schedule.track(), null)}" aria-current="${d.date().equals(schedule.day()) ? "page" : null}">
                <strong>${d.label()}</strong><span>${d.caption()}</span><span class="short">${d.shortLabel()}</span>
            </a>
        @endfor
    </nav>

    <div class="filters">
        <nav class="filter" aria-label="Track">
            <span>Track</span>
            <a class="chip" href="${schedule.link(schedule.day(), null, schedule.format())}" aria-current="${schedule.track() == null ? "page" : null}">All</a>
            @for(var t : Track.values())
                <a class="chip track-${t.css()}" href="${schedule.link(schedule.day(), t, schedule.format())}" aria-current="${t == schedule.track() ? "page" : null}"><span class="dot"></span>${t.label()}</a>
            @endfor
        </nav>
        @if(schedule.formats().size() > 1)
            <nav class="filter formats" aria-label="Format">
                <span>Format</span>
                <a class="chip" href="${schedule.link(schedule.day(), schedule.track(), null)}" aria-current="${schedule.format() == null ? "page" : null}">All</a>
                @for(var f : schedule.formats())
                    <a class="chip" href="${schedule.link(schedule.day(), schedule.track(), f)}" aria-current="${f == schedule.format() ? "page" : null}">${f.label()}</a>
                @endfor
            </nav>
        @endif
    </div>

    @if(!schedule.hasSessions())
        <p class="no-results">No sessions match these filters on this day. <a href="${schedule.link(schedule.day(), null, null)}">Show everything</a></p>
    @else
        <div class="grid" style="--rooms: ${schedule.rooms().size()}">
            <div class="grid-row rooms">
                <span></span>
                @for(var room : schedule.rooms())
                    <div class="room"><strong>${room.name()}</strong></div>
                @endfor
            </div>
            @for(var row : schedule.rows())
                <div class="grid-row">
                    <div class="time"><strong>${row.startsAt()}</strong><span><span class="until">until </span>${row.endsAt()}</span></div>
                    @if(row instanceof Plenary plenary)
                        <div class="plenary">
                            <span class="kicker">${plenary.card().format().label()} · ${plenary.card().room()} · ${plenary.card().track().label()}</span>
                            <span></span>
                            <h3 class="title"><a href="/talks/${plenary.card().talkId()}">${plenary.card().title()}</a></h3>
                            <span class="who">${plenary.card().speaker()}</span>
                        </div>
                    @elseif(row instanceof Pause pause)
                        <div class="pause">${pause.label()}</div>
                    @elseif(row instanceof Slot slot)
                        @for(var card : slot.cells())
                            @if(card == null)
                                <div class="empty"></div>
                            @else
                                @template.tags.sessionCell(card = card)
                            @endif
                        @endfor
                    @endif
                </div>
            @endfor
        </div>
    @endif
</main>
`)
