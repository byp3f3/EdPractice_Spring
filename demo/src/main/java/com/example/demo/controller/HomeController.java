package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller()
public class HomeController {

    @GetMapping("/home")
    String home() {
        return "home";
    }

    @GetMapping("/calc")
    String calc() {
        return "calc";
    }

    @PostMapping("/calculate")
    public String calculate(
            @RequestParam("a") double a,
            @RequestParam("b") double b,
            @RequestParam("op") String op,
            Model model) {

        double result;
        switch (op) {
            case "+":
                result = a + b;
                break;
            case "-":
                result = a - b;
                break;
            case "*":
            case "×":
                result = a * b;
                break;
            case "/":
            case "÷":
                result = b == 0 ? Double.NaN : a / b;
                break;
            case "%":
                result = b == 0 ? Double.NaN : a % b;
                break;
            default:
                result = Double.NaN;
        }

        model.addAttribute("result", result);
        return "result";
    }

    @GetMapping("/converter")
    public String converter(Model model) {
        model.addAttribute("fromCurrency", "RUB");
        model.addAttribute("toCurrency", "SHP");
        model.addAttribute("amount", 0.0);
        model.addAttribute("result", null);
        return "converter";
    }


    @PostMapping("/convert")
    public String convert(@RequestParam String from, @RequestParam String to, @RequestParam double amount,
            Model model) {

        // Курсы валют относительно RUB на 02.09.25
        double rubToShp = 0.0092;
        double rubToMxn = 0.23;
        double result;

        if (from.equals(to)) {
            result = amount;
        } else {
            double amountInRub;
            if (from.equals("RUB")) {
                amountInRub = amount;
            } else if (from.equals("SHP")) {
                amountInRub = amount / rubToShp;
            } else {
                amountInRub = amount / rubToMxn;
            }

            if (to.equals("RUB")) {
                result = amountInRub;
            } else if (to.equals("SHP")) {
                result = amountInRub * rubToShp;
            } else {
                result = amountInRub * rubToMxn;
            }
        }

        model.addAttribute("fromCurrency", from);
        model.addAttribute("toCurrency", to);
        model.addAttribute("amount", amount);
        model.addAttribute("result", result);

        return "converter";
    }

}
