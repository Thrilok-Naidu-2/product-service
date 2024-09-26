package com.marksandspencer.product.controller;

import com.marksandspencer.product.domain.response.MessageResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

import static org.springframework.boot.web.error.ErrorAttributeOptions.Include.STACK_TRACE;

/**
/ * Created by b8605521 on 27/02/2017.
 */
@Controller
@ControllerAdvice
@RequestMapping("${server.error.path:${error.path:/error}}")
public class LoggingErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    Logger logger = LoggerFactory.getLogger(LoggingErrorController.class);

    public LoggingErrorController(final ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    public @ResponseBody MessageResponse handleException(final HttpServletRequest request) {
        final WebRequest webRequest = new ServletWebRequest(request);
        ErrorAttributeOptions customErrorAttributeOptions = ErrorAttributeOptions.defaults().excluding(STACK_TRACE);
        final Map<String, Object> props = this.errorAttributes.getErrorAttributes(webRequest, customErrorAttributeOptions);
        props.forEach((k, v) -> logger.info("key->" + k + ";value ->" + v.toString())
        );
        return new MessageResponse(((String) props.get("error")));
    }
}
