package ru.university.goncharov;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.university.goncharov.controller.EventController;
import ru.university.goncharov.controller.GlobalExceptionHandler;
import ru.university.goncharov.exception.EventDescriptionException;
import ru.university.goncharov.exception.EventNotFoundException;
import ru.university.goncharov.model.Birthday;
import ru.university.goncharov.model.Event;
import ru.university.goncharov.model.Meeting;
import ru.university.goncharov.repository.TodoRepositoryInMemoryImpl;
import ru.university.goncharov.service.OrganizerService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class Repositorytest {

    private TodoRepositoryInMemoryImpl repository;
    private Birthday birthday;
    private Meeting meeting;

    @BeforeEach
    void setUp() {
        repository = new TodoRepositoryInMemoryImpl();
        birthday = new Birthday(LocalDate.of(2026, 11, 5), "ДР друга", "Иван", LocalTime.of(10, 30), "Книга");
        meeting = new Meeting(LocalDate.of(2026, 11, 10), "Обсуждение проекта", "Петр", LocalTime.of(12, 00));
    }


    @Test
    void getAll_emptyRepository_returnsEmptyList() {
        assertTrue(repository.getAll().isEmpty());
    }

    @Test
    void getAll_returnsAllAddedEventsInOrder() {
        repository.addBirthday(birthday);
        repository.addMeeting(meeting);

        assertEquals(2, repository.getAll().size());
        assertSame(birthday, repository.getAll().get(0));
        assertSame(meeting, repository.getAll().get(1));
    }

    @Test
    void addBirthday_returnsSameObjectAndStoresIt() {
        Birthday result = repository.addBirthday(birthday);

        assertSame(birthday, result);
        assertEquals(1, repository.getAll().size());
        assertTrue(repository.getAll().contains(birthday));
    }

    @Test
    void addMeeting_returnsSameObjectAndStoresIt() {
        Meeting result = repository.addMeeting(meeting);

        assertSame(meeting, result);
        assertEquals(1, repository.getAll().size());
        assertTrue(repository.getAll().contains(meeting));
    }

    @Test
    void addEvent_returnsSameObjectAndStoresIt() {
        Event result = repository.addEvent(meeting);

        assertSame(meeting, result);
        assertEquals(1, repository.getAll().size());
    }



    @Test
    void getById_existingId_returnsEvent() {
        repository.addBirthday(birthday);
        repository.addMeeting(meeting);

        Optional<Event> found = repository.getById(meeting.getId());

        assertTrue(found.isPresent());
        assertSame(meeting, found.get());
    }

    @Test
    void getById_unknownId_returnsEmpty() {
        repository.addBirthday(birthday);

        assertTrue(repository.getById("no-such-id").isEmpty());
    }

    @Test
    void getById_emptyRepository_returnsEmpty() {
        assertTrue(repository.getById(birthday.getId()).isEmpty());
    }


    @Test
    void update_existingId_replacesEventAndReturnsNewOne() {
        repository.addBirthday(birthday);
        Meeting replacement = new Meeting(LocalDate.of(2027, 1, 1), "Новая встреча", "Анна", LocalTime.of(9, 0));

        Event result = repository.update(birthday.getId(), replacement);

        assertSame(replacement, result);
        assertEquals(1, repository.getAll().size());
        assertSame(replacement, repository.getAll().get(0));
        assertFalse(repository.getAll().contains(birthday));
    }

    @Test
    void update_doesNotTouchOtherEvents() {
        repository.addBirthday(birthday);
        repository.addMeeting(meeting);
        Birthday replacement = new Birthday(LocalDate.of(2027, 2, 2), "Другой ДР", "Олег", LocalTime.of(8, 0), "Шарф");

        repository.update(birthday.getId(), replacement);

        assertEquals(2, repository.getAll().size());
        assertSame(replacement, repository.getAll().get(0));
        assertSame(meeting, repository.getAll().get(1));
    }

    @Test
    void update_unknownId_throwsIllegalArgumentException() {
        repository.addBirthday(birthday);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> repository.update("no-such-id", meeting));

        assertEquals("Событие с ID no-such-id не найдено", ex.getMessage());

        assertEquals(1, repository.getAll().size());
        assertSame(birthday, repository.getAll().get(0));
    }


    @Test
    void deleteById_existingId_returnsTrueAndRemovesEvent() {
        repository.addBirthday(birthday);

        boolean removed = repository.deleteById(birthday.getId());

        assertTrue(removed);
        assertTrue(repository.getAll().isEmpty());
    }

    @Test
    void deleteById_unknownId_returnsFalseAndKeepsEvents() {
        repository.addBirthday(birthday);

        boolean removed = repository.deleteById("no-such-id");

        assertFalse(removed);
        assertEquals(1, repository.getAll().size());
    }

    @Test
    void deleteById_removesOnlyTargetEvent() {
        repository.addBirthday(birthday);
        repository.addMeeting(meeting);

        repository.deleteById(birthday.getId());

        assertEquals(1, repository.getAll().size());
        assertSame(meeting, repository.getAll().get(0));
    }

    @Test
    void deleteById_calledTwice_secondCallReturnsFalse() {
        repository.addMeeting(meeting);

        assertTrue(repository.deleteById(meeting.getId()));
        assertFalse(repository.deleteById(meeting.getId()));
    }

    @Nested
    class ServiceTests {
        private OrganizerService service;

        @BeforeEach
        void createService() {
            service = new OrganizerService(repository);
        }

        @Test
        void add_nullEvent_rejectsAllThreeWaysToAdd() {
            assertThrows(EventDescriptionException.class, () -> service.addEvent(null));
            assertThrows(EventDescriptionException.class, () -> service.addBirthday(null));
            assertThrows(EventDescriptionException.class, () -> service.addMeeting(null));
            assertTrue(repository.getAll().isEmpty());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = "   ")
        void invalidId_searchReturnsEmptyAndUpdateIsRejected(String id) {
            repository.addBirthday(birthday);

            assertTrue(service.getById(id).isEmpty());
            assertThrows(IllegalArgumentException.class, () -> service.updateEvent(id, meeting));
            assertEquals(List.of(birthday), repository.getAll());
        }

        @Test
        void update_nullEvent_keepsOriginal() {
            repository.addMeeting(meeting);

            assertThrows(EventDescriptionException.class, () -> service.updateEvent(meeting.getId(), null));
            assertSame(meeting, repository.getById(meeting.getId()).orElseThrow());
        }

        @Test
        void update_unknownId_doesNotCreateEvent() {
            assertThrows(EventNotFoundException.class, () -> service.updateEvent("missing", birthday));
            assertTrue(repository.getAll().isEmpty());
        }
    }

    @Nested
    class ControllerTests {
        private MockMvc mvc;

        @BeforeEach
        void createController() {
            OrganizerService service = new OrganizerService(repository);
            mvc = MockMvcBuilders.standaloneSetup(new EventController(service))
                    .setControllerAdvice(new GlobalExceptionHandler())
                    .build();
        }

        @Test
        void getAll_passesBothTypesToIndex() throws Exception {
            repository.addBirthday(birthday);
            repository.addMeeting(meeting);

            mvc.perform(get("/events/all"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("index"))
                    .andExpect(model().attribute("events", List.of(birthday, meeting)));
        }

        @ParameterizedTest
        @CsvSource({"/events/birthdays/new,birthday-form", "/events/meeting/new,meeting-form"})
        void newEvent_opensCorrectForm(String url, String template) throws Exception {
            mvc.perform(get(url))
                    .andExpect(status().isOk())
                    .andExpect(view().name(template));
        }

        @Test
        void addBirthday_savesFormFieldsAndRedirects() throws Exception {
            mvc.perform(post("/events/birthdays")
                            .param("date", "2026-11-05").param("description", "ДР друга")
                            .param("name", "Иван").param("timeBirth", "10:30").param("gift", "Книга"))
                    .andExpect(redirectedUrl("/events/all"));

            assertEquals(1, repository.getAll().size());
            Birthday saved = assertInstanceOf(Birthday.class, repository.getAll().get(0));
            assertEquals(LocalDate.of(2026, 11, 5), saved.getDate());
            assertEquals("ДР друга", saved.getDescription());
            assertEquals("Иван", saved.getName());
            assertEquals(LocalTime.of(10, 30), saved.getTime());
            assertEquals("Книга", saved.getGift());
        }

        @Test
        void addMeeting_savesFormFieldsAndRedirects() throws Exception {
            mvc.perform(post("/events/meeting")
                            .param("date", "2026-11-10").param("description", "Обсуждение проекта")
                            .param("interlocutor", "Петр").param("startTime", "12:00"))
                    .andExpect(redirectedUrl("/events/all"));

            assertEquals(1, repository.getAll().size());
            Meeting saved = assertInstanceOf(Meeting.class, repository.getAll().get(0));
            assertEquals(LocalDate.of(2026, 11, 10), saved.getDate());
            assertEquals("Обсуждение проекта", saved.getDescription());
            assertEquals("Петр", saved.getInterlocutor());
            assertEquals(LocalTime.NOON, saved.getStartTime());
        }

        @Test
        void search_returnsOnlyRequestedEvent() throws Exception {
            repository.addBirthday(birthday);
            repository.addMeeting(meeting);

            mvc.perform(get("/events/search").param("id", meeting.getId()))
                    .andExpect(status().isOk())
                    .andExpect(view().name("event-get"))
                    .andExpect(model().attribute("event", meeting));
        }

        @Test
        void search_unknownId_showsDetailsWithoutEvent() throws Exception {
            mvc.perform(get("/events/search").param("id", "missing"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("event-get"))
                    .andExpect(model().attributeDoesNotExist("event"));
        }

        @Test
        void editForm_loadsExistingEvent() throws Exception {
            repository.addBirthday(birthday);

            mvc.perform(get("/events/{id}/edit", birthday.getId()))
                    .andExpect(status().isOk())
                    .andExpect(view().name("event-edit"))
                    .andExpect(model().attribute("event", birthday));
        }

        @Test
        void editBirthday_updatesFieldsUnderOriginalId() throws Exception {
            repository.addBirthday(birthday);
            String id = birthday.getId();

            mvc.perform(post("/events/birthdays/{id}/edit", id)
                            .param("date", "2027-01-02").param("description", "Семейный праздник")
                            .param("name", "Олег").param("timeBirth", "08:15").param("gift", "Шарф"))
                    .andExpect(redirectedUrl("/events/all"));

            assertEquals(1, repository.getAll().size());
            Birthday updated = assertInstanceOf(Birthday.class, repository.getById(id).orElseThrow());
            assertEquals(LocalDate.of(2027, 1, 2), updated.getDate());
            assertEquals("Семейный праздник", updated.getDescription());
            assertEquals("Олег", updated.getName());
            assertEquals(LocalTime.of(8, 15), updated.getTime());
            assertEquals("Шарф", updated.getGift());
        }

        @Test
        void editMeeting_updatesFieldsUnderOriginalId() throws Exception {
            repository.addMeeting(meeting);
            String id = meeting.getId();

            mvc.perform(post("/events/meeting/{id}/edit", id)
                            .param("date", "2027-02-01").param("description", "Презентация")
                            .param("interlocutor", "Анна").param("startTime", "15:45"))
                    .andExpect(redirectedUrl("/events/all"));

            assertEquals(1, repository.getAll().size());
            Meeting updated = assertInstanceOf(Meeting.class, repository.getById(id).orElseThrow());
            assertEquals(LocalDate.of(2027, 2, 1), updated.getDate());
            assertEquals("Презентация", updated.getDescription());
            assertEquals("Анна", updated.getInterlocutor());
            assertEquals(LocalTime.of(15, 45), updated.getStartTime());
        }

        @Test
        void editMeeting_unknownId_returnsBadRequest() throws Exception {
            mvc.perform(post("/events/meeting/{id}/edit", "missing")
                            .param("date", "2027-02-01").param("description", "Презентация")
                            .param("interlocutor", "Анна").param("startTime", "15:45"))
                    .andExpect(status().isBadRequest())
                    .andExpect(result -> assertInstanceOf(EventNotFoundException.class, result.getResolvedException()));
            assertTrue(repository.getAll().isEmpty());
        }

        @Test
        void delete_removesOnlySelectedEventAndRedirects() throws Exception {
            repository.addBirthday(birthday);
            repository.addMeeting(meeting);

            mvc.perform(post("/events/{id}/delete", birthday.getId()))
                    .andExpect(redirectedUrl("/events/all"));

            assertEquals(List.of(meeting), repository.getAll());
        }
    }
}
