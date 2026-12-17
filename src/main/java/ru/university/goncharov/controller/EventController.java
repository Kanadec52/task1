package ru.university.goncharov.controller;
import org.springframework.stereotype.Controller;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.university.goncharov.api.BirthdayRequest;
import ru.university.goncharov.api.MeetingRequest;
import ru.university.goncharov.model.Birthday;
import ru.university.goncharov.model.Event;
import ru.university.goncharov.model.Meeting;
import ru.university.goncharov.service.OrganizerService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;


@Controller
@RequestMapping("/events")
public class EventController {
    private OrganizerService organizerService;
    public EventController(OrganizerService organizerService) {
        this.organizerService = organizerService;
    }

    @GetMapping("/all")
    public String getAllEvents(Model model) {
        List<Event> events = organizerService.getAllEvents();
        model.addAttribute("events", events);
        return "index";
    }
    @GetMapping("/birthdays/new")
    public String showBirthdayForm(){
        return "birthday-form";
    }
    @PostMapping("/birthdays")
    public String addBirthday(@ModelAttribute BirthdayRequest request){
        Birthday birthday = new Birthday(
                request.date(),
                request.description(),
                request.name(),
                request.timeBirth(),
                request.gift()
        );
        organizerService.addBirthday(birthday);
        return "redirect:/events/all";

    }

    @GetMapping("/meeting/new")
    public  String showMeetingForm(){
        return "meeting-form";
    }
    @PostMapping("/meeting")
    public String addMeeting(@ModelAttribute MeetingRequest request){
        Meeting meeting = new Meeting(
                request.date(),
                request.description(),
                request.interlocutor(),
                request.startTime()

        );
        organizerService.addMeeting(meeting);
        return "redirect:/events/all";

    }

    @PostMapping("/{id}/delete")
    public String deleteEvent(@PathVariable String  id){
        organizerService.delete(id);
        return "redirect:/events/all";
    }



    @GetMapping("/search")
    public String searchEventsById(@RequestParam String id, Model model){
        var event = organizerService.getById(id).orElse(null);
        model.addAttribute("event", event);
        return "event-get";
    }

    @GetMapping("/{id}/edit")
    public String editEvent(@PathVariable String id, Model model){
        var event = organizerService.getById(id).orElse(null);
        model.addAttribute("event", event);
        return "event-edit";
    }

    @PostMapping("/birthdays/{id}/edit")
    public String editBirthday(@PathVariable String id, @ModelAttribute BirthdayRequest request){
        Birthday birthday = new Birthday(
                request.date(),
                request.description(),
                request.name(),
                request.timeBirth(),
                request.gift()
        );
        organizerService.updateEvent(id, birthday);
        return "redirect:/events/all";
    }

    @PostMapping("/meeting/{id}/edit")
    public String editMeeting(@PathVariable String id, @ModelAttribute MeetingRequest request){
        Meeting meeting = new Meeting(
                request.date(),
                request.description(),
                request.interlocutor(),
                request.startTime()

        );
        organizerService.updateEvent(id, meeting);
        return "redirect:/events/all";
    }


}