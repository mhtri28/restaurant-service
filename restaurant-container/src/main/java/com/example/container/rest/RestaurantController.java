package com.example.container.rest;


import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
@RequestMapping(value = "/restaurants")
public class RestaurantController {
    @GetMapping("/test")
    public String testRestaurant() {
        log.info("Restaurant test endpoint called");
        return "Restaurant service is up and running!";
    }
}
