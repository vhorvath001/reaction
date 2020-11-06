package org.reaction.engine.service;

import org.reaction.common.domain.InputSourceType;

import javax.servlet.http.HttpServletRequest;

public interface SecurityService {

    void check(InputSourceType inputSourceType, HttpServletRequest req);

}
