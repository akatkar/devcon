package com.katkar.devconf;

import com.katkar.devconf.conference.Conference;
import com.katkar.devconf.conference.ConferenceRepository;
import com.katkar.devconf.speaker.Speaker;
import com.katkar.devconf.speaker.SpeakerRepository;
import com.katkar.devconf.submission.SubmissionRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, DevConWebTests.CfpIsOpen.class})
@Transactional
public class DevConWebTests {

    /** 1 October 2026: the CFP for DevConf 2027 is open. */
    @TestConfiguration(proxyBeanMethods = false)
    static class CfpIsOpen {

        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(Instant.parse("2026-10-01T10:00:00Z"), ZoneOffset.UTC);
        }

    }

    private static final String LONG_ENOUGH = "We replaced 60 JPA entities with records and sealed interfaces. "
            + "This talk shows what got simpler, what didn't, and how we kept the database schema stable while the "
            + "domain model changed underneath it. You will see the before and after code, the tests that caught our "
            + "mistakes, and the three places where a plain class was still the better choice.";

    @Autowired
    MockMvcTester mvc;

    @Autowired
    ConferenceRepository conferences;

    @Autowired
    SpeakerRepository speakers;

    @Autowired
    SubmissionRepository submissions;

    @Autowired
    MeterRegistry meters;

    Long conferenceId;

    Long nate;

    /** The demo speaker login, lenak. */
    Long lena;

    @BeforeEach
    void setUp() {
        conferenceId = conferences.findFirstByOrderByStartsOnDesc().orElseThrow().id();
        nate = speakers.findByGithubUsername("ntschutta").orElseThrow().id();
        lena = speakers.findByGithubUsername("lena-kowalski").orElseThrow().id();
    }

    @Test
    void landingShowsTheConferenceAndItsTracks() {
        assertThat(mvc.get().uri("/")).hasStatusOk()
                .bodyText()
                .contains("DevCon 2027", "Lakeside Hall, Berlin", "3 tracks", "Spring", "Java", "AI",
                        "/schedule?track=JAVA");
    }

    @Test
    void scheduleOpensOnTheFirstConferenceDay() {
        assertThat(mvc.get().uri("/schedule")).hasStatusOk()
                .bodyText()
                .contains("Fundamentals of Software Engineering in the age of AI", "Coffee break · Foyer",
                        "17 sessions on this day · 3 rooms", "9:00 AM", "All times are CEST", "Wed, June 9");
    }

    @Test
    void conferenceDaysRunFromNineToFive() {
        for (String day : new String[] { "2027-06-09", "2027-06-10" }) {
            var page = assertThat(mvc.get().uri("/schedule?day=" + day)).hasStatusOk().bodyText();
            page.contains("9:00 AM", "5:00 PM");
            page.doesNotContain("8:", "5:15 PM", "6:00 PM");
        }
        assertThat(mvc.get().uri("/schedule?day=2027-06-10")).bodyText()
                .contains("Closing keynote: the next ten years of Java at work", "4:15 PM");
    }

    @Test
    void scheduleFiltersByTrack() {
        assertThat(mvc.get().uri("/schedule?day=2027-06-09&track=JAVA")).hasStatusOk()
                .bodyText()
                .contains("Virtual threads, two years later")
                .doesNotContain("Observability in Spring Boot 4 with Micrometer", "Fundamentals of Software Engineering in the age of AI");
    }

    @Test
    void workshopDayShowsTheWorkshops() {
        assertThat(mvc.get().uri("/schedule?day=2027-06-08")).hasStatusOk()
                .bodyText()
                .contains("Build your first agent with Spring AI", "Workshops");
    }

    @Test
    void fullSpeakerLineupIsAlphabeticalAndExcludesUnscheduledSpeakers() {
        speakers.save(new Speaker(null, "Aardvark Unscheduled", "unscheduled@example.com", null, null, null, null, null));
        assertThat(mvc.get().uri("/speakers")).hasStatusOk().bodyText()
                .contains("href=\"/speakers/" + nate + "\"")
                .containsSubsequence("Aiko Tanaka", "Alina Yurenko", "Chris DeMars", "Chris Judd", "Cora Iberkleid", "Craig Walls",
                        "Daniel Garnier-Moiroux", "James Ward", "Nate Schutta", "Paul Bakker", "Spencer Gibb", "Venkat Subramaniam", "Yuki Sato")
                .doesNotContain("Aardvark Unscheduled");
    }

    @Test
    void keynoteListsBothPresentersAndAppearsOnBothProfiles() {
        Long keynote = talk("Fundamentals of Software Engineering in the age of AI");
        Long dan = speakers.findByGithubUsername("danvega").orElseThrow().id();
        assertThat(mvc.get().uri("/talks/{id}", keynote)).hasStatusOk().bodyText()
                .contains("Nate Schutta", "Dan Vega", "href=\"/speakers/" + nate + "\"", "href=\"/speakers/" + dan + "\"");
        assertThat(mvc.get().uri("/speakers/{id}", dan)).hasStatusOk().bodyText()
                .contains("Dan Vega", "@danvega", "href=\"/talks/" + keynote + "\"");
        assertThat(mvc.get().uri("/schedule")).hasStatusOk().bodyText()
                .contains("Nate Schutta &amp; Dan Vega");
        String byTitle = "$.sessions[?(@.title == 'Fundamentals of Software Engineering in the age of AI')]";
        assertThat(mvc.get().uri("/api/v2/schedule")).hasStatusOk().bodyJson()
                .extractingPath(byTitle + ".speakers[*].name")
                .asArray().containsExactly("Nate Schutta", "Dan Vega");
        assertThat(mvc.get().uri("/api/v1/schedule")).hasStatusOk().bodyJson()
                .extractingPath(byTitle + ".speaker")
                .asArray().containsExactly("Nate Schutta");
    }

    @Test
    void speakerPageShowsBioAndScheduledTalks() {
        assertThat(mvc.get().uri("/speakers/{id}", nate)).hasStatusOk()
                .bodyText()
                .contains("Nate Schutta", "Software Architect &amp; Author", "Nate Schutta is a software architect",
                        "Fundamentals of Software Engineering in the age of AI", "Wed, June 9 · 9:00 AM to 9:45 AM · Main Hall",
                        "@ntschutta")
                // Talks still in review stay private.
                .doesNotContain("Testing Spring Boot 4 apps with Testcontainers");
    }

    @Test
    void speakerWithNothingScheduledHasNoPage() {
        // Everyone in the seed data is on the schedule, so add someone who isn't. The test rolls it back.
        Long unscheduled = speakers.save(new Speaker(null, "Sam Example", "sam@example.com", null, null, null, "sam-example", null)).id();
        assertThat(mvc.get().uri("/speakers/{id}", unscheduled)).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(mvc.get().uri("/speakers/{id}", 999_999)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void talkPageShowsWhenWhereAndWho() {
        Long talk = talk("Virtual threads, two years later");
        assertThat(mvc.get().uri("/talks/{id}", talk)).hasStatusOk()
                .bodyText()
                .contains("Virtual threads, two years later", "What changed after moving 40 endpoints",
                        "Wed, June 9", "10:00 AM to 10:45 AM", "Cuyahoga", "Tomás Ferreira",
                        "href=\"/speakers/", "Also at this time", "Retrieval-augmented generation without the hype");
    }

    @Test
    void scheduleAndSpeakerPagesLinkToTalks() {
        Long keynote = talk("Fundamentals of Software Engineering in the age of AI");
        Long virtualThreads = talk("Virtual threads, two years later");
        assertThat(mvc.get().uri("/schedule?day=2027-06-09")).hasStatusOk()
                .bodyText()
                .contains("href=\"/talks/" + keynote + "\"", "href=\"/talks/" + virtualThreads + "\"");
        assertThat(mvc.get().uri("/speakers/{id}", nate)).hasStatusOk()
                .bodyText()
                .contains("href=\"/talks/" + keynote + "\"");
    }

    @Test
    void talkStillInReviewHasNoPage() {
        assertThat(mvc.get().uri("/talks/{id}", talk("Testing Spring Boot 4 apps with Testcontainers")))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void validTalkIsSaved() {
        long before = mine();
        assertThat(submit("Records all the way down", LONG_ENOUGH, "JAVA", "TALK")).hasStatus3xxRedirection()
                .hasRedirectedUrl("/my/submissions");
        assertThat(mine()).isEqualTo(before + 1);
    }

    @Test
    void newTalksShowUpInTheMetrics() {
        double counted = submissionsCounted("java", "talk");
        double pending = meters.get("vegacon.submissions.pending").gauge().value();
        assertThat(submit("Records all the way down", LONG_ENOUGH, "JAVA", "TALK")).hasStatus3xxRedirection();
        assertThat(submissionsCounted("java", "talk")).isEqualTo(counted + 1);
        assertThat(meters.get("vegacon.submissions.pending").gauge().value()).isEqualTo(pending + 1);
    }

    @Test
    void shortDescriptionIsRejected() {
        long before = mine();
        double counted = submissionsCounted("java", "talk");
        String description = "We replaced 60 JPA entities with records and sealed interfaces. This talk shows what got simpler and what didn't.";
        assertThat(submit("Records all the way down", description, "JAVA", "TALK")).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyText()
                .contains("Fix 1 problem before you submit", "Description is too short (" + description.length() + " of 280 characters)");
        assertThat(mine()).isEqualTo(before);
        assertThat(submissionsCounted("java", "talk")).isEqualTo(counted);
    }

    @Test
    void paddingCannotMakeAShortDescriptionPassValidation() {
        long before = mine();
        assertThat(submit("Padded abstract", "x" + " ".repeat(279), "JAVA", "TALK"))
                .hasStatus(HttpStatus.BAD_REQUEST).bodyText()
                .contains("Description is too short (1 of 280 characters)");
        assertThat(mine()).isEqualTo(before);
    }

    @Test
    void validationAndPersistenceUseTheSameTrimmedText() {
        String title = "T".repeat(90);
        String description = "D".repeat(280);
        assertThat(submit("  " + title + "  ", "\n" + description + "\n", "JAVA", "TALK"))
                .hasStatus3xxRedirection().hasRedirectedUrl("/my/submissions");
        assertThat(submissions.findByConferenceIdAndSpeakerIdOrderBySubmittedAtDesc(conferenceId, lena))
                .filteredOn(s -> s.title().equals(title)).singleElement()
                .satisfies(s -> assertThat(s.description()).isEqualTo(description));
    }

    @Test
    void speakersCannotPickKeynote() {
        assertThat(submit("A keynote, please", LONG_ENOUGH, "SPRING", "KEYNOTE")).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyText()
                .contains("Pick a format");
    }

    @Test
    void thirdSubmissionIsTheLimit() {
        // Lena already has talks in the seed data. Fill up to the limit, then one more.
        long before = mine();
        for (long n = before; n < 3; n++) {
            assertThat(submit("Talk " + (n + 1), LONG_ENOUGH, "SPRING", "TALK")).hasStatus3xxRedirection();
        }
        assertThat(submit("Talk four", LONG_ENOUGH, "SPRING", "TALK")).hasStatus(HttpStatus.BAD_REQUEST)
                .bodyText()
                .contains("You already have 3 submissions for DevCon 2027");
        assertThat(mine()).isEqualTo(3);
    }

    @Test
    void talkSentAfterTheCfpClosesIsRejected() {
        closeCfp();
        long before = mine();
        assertThat(mvc.get().uri("/cfp").with(lena())).hasStatusOk().bodyText().contains("CFP closed", "Submissions are closed");
        assertThat(submit("Too late", LONG_ENOUGH, "JAVA", "TALK")).hasStatus(HttpStatus.CONFLICT)
                .bodyText()
                .contains("CFP closed", "Submissions are closed");
        assertThat(mine()).isEqualTo(before);
    }

    private MvcTestResult submit(String title, String description, String track, String format) {
        return mvc.post()
                .uri("/cfp")
                .with(lena())
                .with(csrf())
                .param("title", title)
                .param("description", description)
                .param("track", track)
                .param("format", format)
                .param("level", "INTERMEDIATE")
                .exchange();
    }

    private Long talk(String title) {
        return submissions.findAll().stream().filter(s -> s.title().equals(title)).findFirst().orElseThrow().id();
    }

    /** Lena, the demo speaker. Her login, lenak, links to her speaker profile. */
    private static RequestPostProcessor lena() {
        return user("lenak").roles("SPEAKER");
    }

    /** The vegacon.submissions counter for one track and format. It doesn't exist until the first one. */
    private double submissionsCounted(String track, String format) {
        Counter counter = meters.find("vegacon.submissions").tag("track", track).tag("format", format).counter();
        return counter == null ? 0 : counter.count();
    }

    private long mine() {
        return submissions.findByConferenceIdAndSpeakerIdOrderBySubmittedAtDesc(conferenceId, lena).size();
    }

    private void closeCfp() {
        Conference c = conferences.findById(conferenceId).orElseThrow();
        conferences.save(new Conference(c.id(), c.name(), c.city(), c.venue(), c.timeZone(), c.startsOn(), c.endsOn(),
                c.cfpOpensAt(), Instant.parse("2026-09-30T00:00:00Z")));
    }
}
