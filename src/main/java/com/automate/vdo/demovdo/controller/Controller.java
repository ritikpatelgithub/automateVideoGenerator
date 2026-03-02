package com.automate.vdo.demovdo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.automate.vdo.demovdo.service.ScriptService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/script")
@RequiredArgsConstructor
public class Controller {
	 private final ScriptService scriptService;

	    @PostMapping("/generate")
	    public String generate(@RequestParam String topic) throws Exception {
System.out.println("hitS");
	        return scriptService.generateConversation(topic);

	    }

}
