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
