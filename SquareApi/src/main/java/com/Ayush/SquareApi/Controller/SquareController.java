package com.Ayush.SquareApi.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/math")
public class SquareController {

    @GetMapping("/square")
    public int getSquare(@RequestParam int value){
        System.out.println("Working bro");
        return value*value;
    }


    @GetMapping("/")
    public String hello() {
        return "Welcome to the Math API!";
    }
}
