package ru.university.goncharov.repository;

import ru.university.goncharov.model.Birthday;
import ru.university.goncharov.model.Event;
import ru.university.goncharov.model.Meeting;

import java.util.List;
import java.util.Optional;


public interface TodoRepository {

    List<Event> getAll();//1

    Event addEvent(Event event);

    Birthday addBirthday(Birthday birthday);

    Meeting addMeeting(Meeting meeting);

    Event update(String id, Event event);

    boolean deleteById(String id);//3

    Optional<Event> getById(String id);//2
}