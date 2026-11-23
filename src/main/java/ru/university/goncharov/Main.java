package ru.university.goncharov;

import ru.university.goncharov.controller.Controller;
import ru.university.goncharov.repository.TodoRepository;
import ru.university.goncharov.repository.TodoRepositoryH2Impl;
import ru.university.goncharov.service.OrganizerService;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        TodoRepository todorepository = new TodoRepositoryH2Impl();
        OrganizerService organizerservice = new OrganizerService(todorepository);
        Scanner scan = new Scanner(System.in);
        Controller controller = new Controller(organizerservice, scan);
        controller.run();
    }
}



