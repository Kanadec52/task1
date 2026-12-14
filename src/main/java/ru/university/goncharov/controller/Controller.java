package ru.university.goncharov.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.university.goncharov.api.BirthdayRequest;
import ru.university.goncharov.api.MeetingRequest;
import ru.university.goncharov.exception.EventNotFoundException;
import ru.university.goncharov.model.Birthday;
import ru.university.goncharov.model.Event;
import ru.university.goncharov.model.Meeting;
import ru.university.goncharov.service.OrganizerService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/events")
public class Controller {
    private OrganizerService organizerService;
    public Controller(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }

    @GetMapping("/all")
    public List<Event> getAll(){
        return organizerService.getAllEvents();
    }

    @GetMapping("/{id}")
    public Optional<Event> getById(String id){
        return organizerService.getById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        boolean isRemoved = organizerService.delete(id);
        if (!isRemoved) {
            throw new EventNotFoundException("События с ID " + id + " не найдено");
        }
    }

    @PutMapping("/birthdays/{id}")
    public void updateBirthday(@PathVariable String id, @RequestBody BirthdayRequest req) {
        Birthday updatedB = new Birthday(req.date(), req.description(), req.name(), req.timeBirth(), req.gift());
        organizerService.updateEvent(id, updatedB);
    }

    @PutMapping("/meetings/{id}")
    public void updateMeeting(@PathVariable String id, @RequestBody MeetingRequest req) {
        Meeting updatedM = new Meeting(req.date(), req.description(), req.interlocutor(), req.startTime());
        organizerService.updateEvent(id, updatedM);
    }

    @PostMapping("/birthdays")
    @ResponseStatus(HttpStatus.CREATED)
    public void addBirthday(@RequestBody BirthdayRequest req) {
        Birthday b = new Birthday(req.date(), req.description(), req.name(), req.timeBirth(), req.gift());
        organizerService.addBirthday(b);
    }

    @PostMapping("/meetings")
    @ResponseStatus(HttpStatus.CREATED)
    public void addMeeting(@RequestBody MeetingRequest req) {
        Meeting m = new Meeting(req.date(), req.description(), req.interlocutor(), req.startTime());
        organizerService.addMeeting(m);
    }





}