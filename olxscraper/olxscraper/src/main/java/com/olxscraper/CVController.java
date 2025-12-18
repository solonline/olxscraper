package com.olxscraper;

import com.olxscraper.model.CV;
import io.opencensus.resource.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;

import com.olxscraper.model.CV;
import io.opencensus.resource.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.File;
import java.util.List;

@Controller
public class CVController {
    private final CVService cvService;

    @Autowired
    public CVController(CVService cvService) {
        this.cvService = cvService;
    }

    @GetMapping("/cvs")
    public String getCVs(Model model) {
        try {
            List<CV> cvs = cvService.getAllCVs();
            model.addAttribute("cvs", cvs);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "cvs";
    }
}
