package com.hermes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.HashMap;


@Controller
public class UserController {

	private final Logger logger = LoggerFactory.getLogger(UserController.class);

	@RequestMapping(value = "/", method = RequestMethod.GET)
	public String index(Model model) {
		logger.info("index()");
		return "redirect:/users";
	}
   
	// list page
	@RequestMapping(value = "/users", method = RequestMethod.GET)
	public String showAllUsers(Model model) {
		logger.info("showAllUsers()");
		return "users/list";
	}

	@RequestMapping(value = "/users", method = RequestMethod.POST)
   public String saveOrUpdateUser(@ModelAttribute("userForm") Object user, BindingResult result, Model model) {

		logger.info("saveOrUpdateUser() ");
      Map<Object,Object> map = new HashMap<>();
      for(long l = 0; l<100000000000l; l++) {
         map.put(new Long(l), new String[1000]);
      }

      return "users/list";
	}


}