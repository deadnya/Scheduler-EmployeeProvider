package com.example.service.service.impl;

import checkpoint3.common.api.UserDTO;
import com.example.service.common.exception.custom.NotFoundException;
import com.example.service.service.HTMLGenerationService;
import freemarker.template.Template;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;

import java.util.Map;

/**
 * Service implementation for generating HTML content using FreeMarker templates.
 * <p>
 * This service provides functionality to transform data objects into HTML representations
 * by processing FreeMarker templates. It handles template loading, variable binding,
 * and template processing.
 * </p>
 *
 * <p>Key features:
 * <ul>
 *   <li>Integration with Spring's FreeMarker configuration</li>
 *   <li>Template processing with data binding</li>
 *   <li>Exception handling for template processing errors</li>
 *   <li>Support for custom template selection</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class HTMLGenerationServiceImpl implements HTMLGenerationService {

    private final FreeMarkerConfigurer freemarkerConfigurer;

    @Override
    public String getUserDataPage(UserDTO userDTO) {
        try {
            Template template = freemarkerConfigurer.getConfiguration().getTemplate("employee-details.ftl");
            return FreeMarkerTemplateUtils.processTemplateIntoString(
                    template,
                    Map.of("user", userDTO)
            );
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error generating HTML view", e);
        }
    }
}
