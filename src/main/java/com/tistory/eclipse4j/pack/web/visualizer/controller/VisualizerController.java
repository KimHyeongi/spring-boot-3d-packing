package com.tistory.eclipse4j.pack.web.visualizer.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/visualizer")
public class VisualizerController {

    @GetMapping({"", "/"})
    public String visualizer() {
        return "visualizer";
    }

    @GetMapping("/{sphoky}")
    public String visualizerWithSphoky() {
        return "visualizer";
    }
}
