package org.reaction.engine.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class WebController {

	@RequestMapping(value = "/status", method = RequestMethod.GET)
	public String redirect() {
		return "redirect:/pages/status.html";
	}

}